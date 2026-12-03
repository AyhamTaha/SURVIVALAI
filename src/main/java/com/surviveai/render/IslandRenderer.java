package com.surviveai.render;

import com.surviveai.character.CharacterSpec;
import com.surviveai.model.Direction;
import com.surviveai.model.GameMap;
import com.surviveai.model.Position;
import com.surviveai.playback.PlaybackSnapshot;
import com.surviveai.visual.Camera;
import com.surviveai.visual.CharacterPainter;
import com.surviveai.visual.Footprint;
import com.surviveai.visual.Ground;
import com.surviveai.visual.GroundLayer;
import com.surviveai.visual.Mood;
import com.surviveai.visual.Noise;
import com.surviveai.visual.Obj;
import com.surviveai.visual.PackGround;
import com.surviveai.visual.PackObjects;
import com.surviveai.visual.Sprite;
import com.surviveai.visual.TerrainMap;
import com.surviveai.visual.Weather;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.BlendMode;
import javafx.scene.image.Image;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

/**
 * Draws one level in its island look. Rendering only: it reads the map, the terrain and the current state and never
 * changes any of them. The ground is painted once per water frame from the pack tiles, and all sprites are
 * built lazily once and cached.
 */
public final class IslandRenderer {

    private static final int T = GroundLayer.TILE;

    /** Everything that changes from frame to frame. */
    public record FrameState(double time, Mood mood, double heroX, double heroY, Direction facing, boolean walking,
                             int frame, boolean blink, CharacterSpec spec, int outfit,
                             PlaybackSnapshot<Position> overlay, Set<Position> consumed, List<Footprint> footprints,
                             Actor actor, String speech, Position hint, int algorithm, Foe foe) {

        /** A plain frame: a hero, nothing said, no hint, no particular algorithm, no monster. */
        public FrameState(double time, Mood mood, double heroX, double heroY, Direction facing, boolean walking,
                          int frame, boolean blink, CharacterSpec spec, int outfit,
                          PlaybackSnapshot<Position> overlay, Set<Position> consumed, List<Footprint> footprints) {
            this(time, mood, heroX, heroY, facing, walking, frame, blink, spec, outfit, overlay, consumed, footprints,
                    Actor.HERO, null, null, -1, null);
        }
    }

    /**
     * The monster this frame.
     *
     * @param zone   the cells the agent tries to avoid
     * @param hitAge seconds since it last hit the walker; large when it has not
     */
    public record Foe(double x, double y, Set<Position> zone, boolean walking, int frame, boolean stunned,
                      double hitAge) {}

    private static final double SHAKE = .35;
    private static final double FLASH = .45;

    /** Who is walking on the island. */
    public enum Actor { HERO, ROBOT }

    private record Img(Image image, int ax, int ay) {}

    private record Placed(double x, double y, Obj obj, int variant, boolean food, Position cell, boolean low) {}

    private record Entry(double y, Runnable draw) {}

    private final TerrainMap terrain;
    private final GameMap map;
    private final int worldW;
    private final int worldH;
    /** The whole ground, painted once for each of the four water animation frames. */
    private final WritableImage[] ground = new WritableImage[4];
    private final List<Position> flowers = new ArrayList<>();
    private final Map<String, Img> cache = new HashMap<>();
    private final List<Placed> placed = new ArrayList<>();

    private Weather weather = Weather.CLEAR;
    private Position eatenCell;
    private double eatenAt;

    public void setWeather(Weather weather) {
        this.weather = weather;
    }

    /** Remembers that food was just eaten, so a flash of stars can be drawn there for a moment. */
    public void foodEaten(Position cell, double time) {
        eatenCell = cell;
        eatenAt = time;
    }

    public IslandRenderer(GameMap map, TerrainMap terrain) {
        this.map = map;
        this.terrain = terrain;
        this.worldW = terrain.width() * T;
        this.worldH = terrain.height() * T;
        for (int f = 0; f < ground.length; f++) {
            ground[f] = new WritableImage(worldW, worldH);
            ground[f].getPixelWriter().setPixels(0, 0, worldW, worldH, PixelFormat.getIntArgbInstance(), PackGround.paint(terrain, f), 0, worldW);
        }
        for (int y = 0; y < terrain.height(); y++) {
            for (int x = 0; x < terrain.width(); x++) {
                Obj o = terrain.object(x, y);
                int s = (int) Math.floor(Noise.hash(x, y, 63) * 8);
                boolean tall = o == Obj.OAK || o == Obj.PINE || o == Obj.PALM || o == Obj.BOULDER;
                // a tall sprite below a walkable cell would hide it, and the search drawn on it
                boolean low = tall && y > 0 && terrain.object(x, y - 1) == Obj.NONE && terrain.ground(x, y - 1) != Ground.WATER;
                boolean fixed = low || o == Obj.TENT || o == Obj.FIRE || o == Obj.CRATE || o == Obj.BOG;
                double jx = fixed ? 0 : Math.floor((Noise.hash(x, y, 61) - .5) * 9);
                double jy = fixed ? 0 : Math.floor((Noise.hash(x, y, 62) - .5) * 5);
                if (o != Obj.NONE) {
                    placed.add(new Placed(x * T + 16 + jx, y * T + 28 + jy, o, s, false, new Position(x, y), low));
                } else if (terrain.hasFood(x, y)) {
                    placed.add(new Placed(x * T + 16, y * T + 28, Obj.BUSH, 0, true, new Position(x, y), false));
                } else if (terrain.ground(x, y) == Ground.MEADOW && Noise.hash(x, y, 64) < .14) {
                    flowers.add(new Position(x, y));
                }
            }
        }
    }

    public int worldWidth() {
        return worldW;
    }

    public int worldHeight() {
        return worldH;
    }

    // ---------------------------------------------------------------- image cache
    private Img img(String key, Supplier<Sprite> make) {
        Img cached = cache.get(key);
        if (cached == null) {
            Sprite s = make.get();
            WritableImage w = new WritableImage(s.width(), s.height());
            w.getPixelWriter().setPixels(0, 0, s.width(), s.height(), PixelFormat.getIntArgbInstance(), s.argb(), 0, s.width());
            cached = new Img(w, s.anchorX(), s.anchorY());
            cache.put(key, cached);
        }
        return cached;
    }

    private void draw(GraphicsContext g, Img i, double wx, double wy, int cx, int cy) {
        g.drawImage(i.image(), Math.round(wx - i.ax() - cx), Math.round(wy - i.ay() - cy));
    }

    // ---------------------------------------------------------------- rendering
    /** Draws the visible part of the level into the canvas; {@code zoom} is the integer pixel scale. */
    public void render(GraphicsContext g, Camera cam, int zoom, FrameState st) {
        int vw = cam.viewWidth(), vh = cam.viewHeight(), cx = cam.x(), cy = cam.y();
        double t = st.time();
        g.save();
        g.scale(zoom, zoom);
        g.setImageSmoothing(false);
        g.setFill(Color.rgb(16, 36, 26));
        g.fillRect(0, 0, vw, vh);
        Foe foe = st.foe();
        if (foe != null && foe.hitAge() < SHAKE) {
            double power = 4 * (1 - foe.hitAge() / SHAKE);
            g.translate(Math.round(Math.sin(t * 91) * power), Math.round(Math.cos(t * 73) * power));
        }

        // ground (the water ripples advance about four times per second), then swaying flowers
        blit(g, ground[(int) Math.floor(t * 4) & 3], cx, cy, vw, vh);
        for (Position f : flowers) {
            double x = f.x() * T + 8 + Noise.hash(f.x(), f.y(), 65) * 16, y = f.y() * T + 14 + Noise.hash(f.x(), f.y(), 66) * 16;
            if (x < cx - 12 || x > cx + vw + 12 || y < cy - 12 || y > cy + vh + 14) {
                continue;
            }
            int frame = (int) Math.floor(t * 2.2 + f.x() * .7 + f.y()) & 3;
            draw(g, img("flower:" + frame, () -> PackObjects.flower(frame)), x, y, cx, cy);
        }
        // footprints
        for (Footprint f : st.footprints()) {
            double age = t - f.born();
            if (age < 0 || age > Footprint.LIFETIME) {
                continue;
            }
            g.setGlobalAlpha(.35 * (1 - age / Footprint.LIFETIME));
            g.setFill(Color.rgb(60, 40, 24));
            g.fillRect(Math.round(f.x() - cx), Math.round(f.y() - cy), 2, 3);
            g.setGlobalAlpha(1);
        }

        if (weather != Weather.RAIN) {
            Effects.dust(g, t, st.footprints(), cx, cy);
        }

        // AI underlay: explored cells and frontier
        PlaybackSnapshot<Position> ov = st.overlay();
        Color wave = ColorTheme.wave(st.algorithm());
        if (ov != null) {
            g.setLineWidth(1);
            g.setLineDashes(2, 2);
            for (Position p : ov.explored()) {
                double x = p.x() * T - cx, y = p.y() * T - cy;
                if (x < -T || y < -T || x > vw || y > vh) continue;
                g.setFill(wave.deriveColor(0, 1, .62, .46));
                g.fillRect(x + 1, y + 1, T - 2, T - 2);
                g.setStroke(wave);
                g.strokeRect(x + 1.5, y + 1.5, T - 3, T - 3);
            }
            g.setLineDashes();
        }

        // y-sorted objects, dock, boat, flag, hero
        List<Entry> list = new ArrayList<>();
        int frame3 = (int) Math.floor(t * 6) % 3;
        int flagFrame = (int) Math.floor(t * 6) % 4;
        for (Placed p : placed) {
            if (p.x() < cx - 70 || p.x() > cx + vw + 70 || p.y() < cy - 10 || p.y() > cy + vh + 100) continue;
            if (p.food()) {
                if (st.consumed().contains(p.cell())) continue;
                list.add(new Entry(p.y(), () -> {
                    shadow(g, p.x() - cx, p.y() - cy, 26);
                    draw(g, img("food", PackObjects::food), p.x(), p.y() + Math.sin(t * 2.5 + p.x()) * 1.2, cx, cy);
                    Effects.twinkle(g, t, p.x() - cx, p.y() - cy, p.cell().x() * 7 + p.cell().y());
                }));
                continue;
            }
            int fr = switch (p.obj()) {
                case OAK, PINE, PALM -> (int) Math.floor(t * 1.1 + p.x() * .05 + p.y() * .03) % 3;
                case FIRE -> frame3;
                case BOG -> (int) Math.floor(t * 1.2 + p.x()) & 1;
                default -> 0;
            };
            boolean tree = p.obj() == Obj.OAK || p.obj() == Obj.PINE || p.obj() == Obj.PALM;
            list.add(new Entry(p.y(), () -> {
                Img im = img("obj:" + p.obj() + ":" + p.variant() + ":" + fr + ":" + p.low(),
                        () -> p.low() ? PackObjects.low(p.obj(), p.variant(), fr) : PackObjects.of(p.obj(), p.variant(), fr));
                shadow(g, p.x() - cx, p.y() - cy, p.low() ? 26 : shadowWidth(p.obj()));
                // A tree standing in front of the hero fades so he stays visible (look only, no game effect).
                boolean covers = tree && p.y() > st.heroY()
                        && p.x() - im.ax() < st.heroX() + 10 && p.x() - im.ax() + im.image().getWidth() > st.heroX() - 10
                        && p.y() - im.ay() < st.heroY() && p.y() - im.ay() + im.image().getHeight() > st.heroY() - 58;
                if (covers) g.setGlobalAlpha(.42);
                draw(g, im, p.x(), p.y(), cx, cy);
                if (covers) g.setGlobalAlpha(1);
            }));
        }
        double ex = map.exit().x() * T + 16, ey = map.exit().y() * T + 16;
        if (terrain.hasDock()) {
            int dx = terrain.exitDx(), dy = terrain.exitDy();
            draw(g, img("dock:" + dx + ":" + dy, () -> PackObjects.dock(dx, dy)), ex, ey, cx, cy);
            double bx = ex + dx * PackObjects.BOAT_OFFSET, by = ey + dy * PackObjects.BOAT_OFFSET + Math.sin(t * 1.8) * 1.2;
            list.add(new Entry(by + 8, () -> draw(g, img("boat:" + frame3, () -> PackObjects.boat(frame3)), bx, by + 8, cx, cy)));
        } else {
            list.add(new Entry(ey + 12, () -> draw(g, img("flag:" + flagFrame, () -> PackObjects.flag(flagFrame)), ex - 4, ey + 12, cx, cy)));
        }
        boolean robot = st.actor() == Actor.ROBOT;
        String heroKey = robot ? "robot:" + st.facing() + ":" + st.walking() + ":" + st.frame()
                : "hero:" + st.spec().id() + ":" + st.outfit() + ":" + st.facing() + ":" + st.walking() + ":" + st.frame() + ":" + st.blink();
        list.add(new Entry(st.heroY(), () -> {
            Img actor = img(heroKey, () -> robot ? RobotSprites.frame(st.facing(), st.walking(), st.frame())
                    : CharacterPainter.frame(st.spec(), st.outfit(), st.facing(), st.walking(), st.frame(), st.blink()));
            g.setFill(Color.rgb(14, 26, 14, .28));
            g.fillOval(Math.round(st.heroX() - cx - 10), Math.round(st.heroY() - cy - 3), 20, 6);
            double hover = robot && !st.walking() ? Math.round(Math.sin(t * 3)) : 0;
            draw(g, actor, st.heroX(), st.heroY() + hover, cx, cy);
        }));
        if (foe != null) {
            list.add(new Entry(foe.y(), () -> monster(g, t, foe, cx, cy)));
        }
        list.sort((a, b) -> Double.compare(a.y(), b.y()));
        for (Entry e : list) {
            e.draw().run();
        }

        ambient(g, t, cx, cy, vw, vh, st.mood());

        lighting(g, t, vw, vh, st.mood(), cx, cy);
        if (weather == Weather.RAIN) {
            Effects.rain(g, t, vw, vh);
        } else if (weather == Weather.FOG) {
            Effects.fog(g, t, vw, vh, cx, cy, worldW, worldH);
        }
        for (Placed p : placed) {
            if (p.obj() == Obj.FIRE) {
                Effects.campfire(g, t, p.x() - cx, p.y() - 8 - cy, st.mood() == Mood.NIGHT);
            }
        }
        if (eatenCell != null) {
            Effects.burst(g, t - eatenAt, eatenCell.x() * T + 16 - cx, eatenCell.y() * T + 28 - cy);
        }

        // the search on top of light and weather, so it stays readable at night, in rain and in fog
        if (ov != null) {
            if (st.mood() == Mood.NIGHT || weather != Weather.CLEAR) {
                g.setLineWidth(1);
                g.setStroke(wave.deriveColor(0, 1, 1, .65));
                for (Position p : ov.explored()) {
                    g.strokeRect(p.x() * T - cx + 1.5, p.y() * T - cy + 1.5, T - 3, T - 3);
                }
            }
            for (Position p : ov.frontier()) {
                double x = p.x() * T + 16 - cx, y = p.y() * T + 16 - cy;
                if (x < -8 || y < -8 || x > vw + 8 || y > vh + 8) continue;
                double r = 3 + (Math.sin(t * 4 + p.x() * 3 + p.y()) > .3 ? 1 : 0);
                g.setFill(wave.darker().darker());
                g.fillOval(x - r - 2, y - r - 2, 2 * r + 4, 2 * r + 4);
                g.setFill(wave);
                g.fillOval(x - r - 1, y - r - 1, 2 * r + 2, 2 * r + 2);
                g.setFill(Color.WHITE);
                g.fillOval(x - r + 1, y - r + 1, 2 * r - 2, 2 * r - 2);
            }
            List<Position> path = ov.path();
            if (path.size() > 1) {
                double[] xs = new double[path.size()], ys = new double[path.size()];
                for (int i = 0; i < path.size(); i++) {
                    xs[i] = path.get(i).x() * T + 16 - cx;
                    ys[i] = path.get(i).y() * T + 16 - cy;
                }
                g.setLineCap(StrokeLineCap.ROUND);
                g.setLineJoin(StrokeLineJoin.ROUND);
                Effects.path(g, t, xs, ys, wave);
            }
            if (ov.current() != null) {
                double x = ov.current().x() * T + 16 - cx, y = ov.current().y() * T + 16 - cy, r = 11 + Math.sin(t * 5);
                g.setStroke(Color.rgb(255, 79, 216));
                g.setLineWidth(2.5);
                g.strokeOval(x - r, y - r, 2 * r, 2 * r);
            }
        }
        if (foe != null) {
            if (st.mood() == Mood.NIGHT) {
                Effects.menace(g, t, foe.x() - cx, foe.y() - 14 - cy);
            }
            danger(g, t, foe.zone(), cx, cy);
            if (foe.hitAge() < FLASH) {
                g.setFill(Color.rgb(230, 30, 50, .45 * (1 - foe.hitAge() / FLASH)));
                g.fillRect(-8, -8, vw + 16, vh + 16);
            }
        }
        if (st.hint() != null) {
            hint(g, t, st.hint().x() * T - cx, st.hint().y() * T - cy);
        }
        g.restore();
        if (st.speech() != null && !st.speech().isEmpty()) {
            double head = st.actor() == Actor.ROBOT ? 36 : 54;
            bubble(g, st.speech(), (st.heroX() - cx) * zoom, (st.heroY() - cy - head) * zoom, (st.heroY() - cy) * zoom,
                    vw * zoom, vh * zoom, wave);
        }
    }

    private void monster(GraphicsContext g, double t, Foe foe, int cx, int cy) {
        boolean hurt = foe.hitAge() < FLASH;
        EnemySprites.Pose pose = hurt ? EnemySprites.Pose.HURT : foe.walking() ? EnemySprites.Pose.WALK : EnemySprites.Pose.IDLE;
        int frame = Math.floorMod(foe.walking() || hurt ? foe.frame() : (int) Math.floor(t * 4), EnemySprites.frames(pose));
        shadow(g, foe.x() - cx, foe.y() - cy, 30);
        draw(g, img("enemy:" + pose + ":" + frame, () -> EnemySprites.frame(pose, frame)), foe.x(), foe.y(), cx, cy);
        if (foe.stunned()) {
            for (int i = 0; i < 3; i++) {     // dizzy stars circling its head
                double angle = t * 5 + i * 2.1;
                double x = Math.round(foe.x() - cx + Math.cos(angle) * 12), y = Math.round(foe.y() - cy - 36 + Math.sin(angle) * 4);
                g.setFill(Color.rgb(70, 44, 0));
                g.fillRect(x - 2, y - 2, 5, 5);
                g.setFill(Color.rgb(255, 230, 90));
                g.fillRect(x - 1, y - 1, 3, 3);
            }
        }
    }

    /** The cells the agent tries to avoid: a dashed red outline around each. */
    private static void danger(GraphicsContext g, double t, Set<Position> zone, int cx, int cy) {
        g.setLineWidth(2);
        g.setLineDashes(5, 4);
        g.setLineDashOffset(t * 10);
        for (Position p : zone) {
            double x = p.x() * T - cx, y = p.y() * T - cy;
            g.setFill(Color.rgb(230, 40, 60, .14));
            g.fillRect(x + 1, y + 1, T - 2, T - 2);
            g.setStroke(Color.rgb(255, 82, 96, .9));
            g.strokeRect(x + 2, y + 2, T - 4, T - 4);
        }
        g.setLineDashes();
        g.setLineDashOffset(0);
    }

    /** A pulsing marker on the next cell worth stepping to. */
    private static void hint(GraphicsContext g, double t, double x, double y) {
        double grow = 2 + Math.sin(t * 8) * 2;
        g.setFill(Color.rgb(255, 236, 90, .45));
        g.fillRect(x + 2, y + 2, T - 4, T - 4);
        g.setStroke(Color.rgb(60, 40, 0));
        g.setLineWidth(4);
        g.strokeRect(x - grow + 2, y - grow + 2, T + 2 * grow - 4, T + 2 * grow - 4);
        g.setStroke(Color.rgb(255, 236, 90));
        g.setLineWidth(2);
        g.strokeRect(x - grow + 2, y - grow + 2, T + 2 * grow - 4, T + 2 * grow - 4);
    }

    /** Speech bubble in screen pixels (sharp text), kept inside the view and below the top HUD. */
    private static void bubble(GraphicsContext g, String speech, double ax, double ay, double feet, double width, double height,
                               Color accent) {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : speech.split(" ")) {
            if (line.length() > 0 && line.length() + word.length() + 1 > 38) {
                lines.add(line.toString());
                line.setLength(0);
            }
            line.append(line.length() > 0 ? " " : "").append(word);
        }
        lines.add(line.toString());
        double w = 38 * 7.2 + 24, h = lines.size() * 17 + 16;
        // above the head, unless the top HUD is there: then below the feet, so the walker is never covered
        double above = ay - h - 12, wanted = above >= 88 ? above : feet + 18;
        double x = Math.max(8, Math.min(width - w - 8, ax - w / 2)), y = Math.max(88, Math.min(height - h - 40, wanted));
        g.setFill(Color.rgb(14, 16, 24));
        g.fillRect(x - 3, y - 3, w + 6, h + 6);
        g.setFill(accent);
        g.fillRect(x - 1, y - 1, w + 2, h + 2);
        g.setFill(Color.rgb(250, 247, 236));
        g.fillRect(x + 2, y + 2, w - 4, h - 4);
        if (ay > y + h && ax > x + 16 && ax < x + w - 16) {
            g.setFill(Color.rgb(14, 16, 24));
            g.fillPolygon(new double[] {ax - 9, ax + 9, ax}, new double[] {y + h + 2, y + h + 2, y + h + 14}, 3);
        }
        g.setFill(Color.rgb(26, 28, 40));
        g.setFont(javafx.scene.text.Font.font("Consolas", javafx.scene.text.FontWeight.BOLD, 13));
        for (int i = 0; i < lines.size(); i++) {
            g.fillText(lines.get(i), x + 12, y + 21 + i * 17);
        }
    }

    private void blit(GraphicsContext g, Image img, int cx, int cy, int vw, int vh) {
        int sx = Math.max(0, cx), sy = Math.max(0, cy);
        int ex = Math.min((int) img.getWidth(), cx + vw), ey = Math.min((int) img.getHeight(), cy + vh);
        if (ex <= sx || ey <= sy) return;
        g.drawImage(img, sx, sy, ex - sx, ey - sy, sx - cx, sy - cy, ex - sx, ey - sy);
    }

    private static double shadowWidth(Obj o) {
        return switch (o) {
            case TENT -> 84;
            case OAK, PINE, BOULDER -> 48;
            case PALM -> 28;
            case ROCK, CRATE, STUMP, FIRE -> 30;
            case BUSH, BOG, NONE -> 0;
        };
    }

    private static void shadow(GraphicsContext g, double x, double y, double width) {
        if (width > 0) {
            g.setFill(Color.rgb(14, 30, 14, .25));
            g.fillOval(Math.round(x - width / 2), Math.round(y - 3), width, 8);
        }
    }

    private void ambient(GraphicsContext g, double t, int cx, int cy, int vw, int vh, Mood mood) {
        if (mood == Mood.NIGHT) return;
        for (int i = 0; i < 5; i++) {
            double bx = 300 + i * 150 + Math.sin(t * .7 + i * 2) * 60, by = 200 + (i % 3) * 90 + Math.cos(t * .9 + i) * 40;
            if (bx < cx - 10 || bx > cx + vw + 10 || by < cy - 10 || by > cy + vh + 10) continue;
            int f = Math.sin(t * 14 + i) > 0 ? 2 : 1;
            Color col = new Color[] {Color.rgb(255, 210, 74), Color.rgb(255, 158, 199), Color.rgb(142, 201, 255), Color.WHITE, Color.rgb(255, 179, 107)}[i];
            double x = Math.floor(bx - cx), y = Math.floor(by - cy);
            g.setFill(Color.rgb(42, 36, 32));
            g.fillRect(x, y, 1, 1);
            g.setFill(col);
            g.fillRect(x - f, y - 1, 1, 2);
            g.fillRect(x + f, y - 1, 1, 2);
        }
        for (int i = 0; i < 14; i++) {
            double lx = ((i * 97 + t * 9 + Math.sin(t + i) * 6) % (vw + 20)) - 10, ly = ((i * 53 + t * 12) % (vh + 20)) - 10;
            g.setFill(i % 2 == 0 ? Color.rgb(200, 148, 58) : Color.rgb(224, 176, 74));
            g.fillRect(Math.floor(lx), Math.floor(ly), 1, 1);
        }
    }

    private void lighting(GraphicsContext g, double t, int vw, int vh, Mood mood, int cx, int cy) {
        // soft cloud shadows drifting over the island
        g.setGlobalBlendMode(BlendMode.MULTIPLY);
        for (int i = 0; i < 3; i++) {
            double x = ((t * 7 + i * 340) % (worldW + 400)) - 200 - cx, y = 180 + i * 150 - cy;
            g.setFill(new RadialGradient(0, 0, x, y, 110, false, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.rgb(150, 158, 185)), new Stop(1, Color.WHITE)));
            g.fillOval(x - 110, y - 70, 220, 140);
        }
        g.setGlobalBlendMode(BlendMode.SRC_OVER);
        switch (mood) {
            case GOLDEN -> {
                g.setGlobalBlendMode(BlendMode.SOFT_LIGHT);
                g.setFill(Color.rgb(255, 170, 70, .3));
                g.fillRect(0, 0, vw, vh);
                g.setGlobalBlendMode(BlendMode.SRC_OVER);
                g.setFill(Color.rgb(255, 230, 160, .055));
                for (int i = 0; i < 4; i++) {
                    double bx = i * (vw / 3.0) - 20;
                    g.fillPolygon(new double[] {bx, bx + 40, bx + 150, bx + 100}, new double[] {0, 0, vh, vh}, 4);
                }
            }
            case NIGHT -> {
                g.setGlobalBlendMode(BlendMode.MULTIPLY);
                g.setFill(Color.rgb(66, 82, 148));
                g.fillRect(0, 0, vw, vh);
                g.setGlobalBlendMode(BlendMode.SRC_OVER);
                for (int i = 0; i < 22; i++) {
                    double fx = Noise.hash(i, 1, 5) * vw + Math.sin(t * .8 + i) * 6, fy = Noise.hash(i, 2, 5) * vh + Math.cos(t * .9 + i * 2) * 5;
                    if (Math.sin(t * 3 + i * 1.7) > -.2) {
                        g.setFill(Color.rgb(255, 246, 160));
                        g.fillRect(Math.floor(fx), Math.floor(fy), 1, 1);
                    }
                }
            }
            default -> {
                g.setGlobalBlendMode(BlendMode.SOFT_LIGHT);
                g.setFill(Color.rgb(255, 248, 220, .22));
                g.fillRect(0, 0, vw, vh);
                g.setGlobalBlendMode(BlendMode.SRC_OVER);
            }
        }
        g.setFill(new RadialGradient(0, 0, vw / 2.0, vh / 2.0, Math.max(vw, vh) * .75, false, CycleMethod.NO_CYCLE,
                new Stop(.45, Color.rgb(8, 14, 30, 0)), new Stop(1, Color.rgb(8, 14, 30, mood == Mood.NIGHT ? .5 : .34))));
        g.fillRect(0, 0, vw, vh);
    }
}
