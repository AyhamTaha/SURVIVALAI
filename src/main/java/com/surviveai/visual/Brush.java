package com.surviveai.visual;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;

/** Small layered-painting kit for the code-drawn heroes: shapes, cel shading, outlines and pixel texture. */
final class Brush {
    static final Color INK = new Color(34, 22, 28);

    private Brush() {}

    static BufferedImage image(int w, int h) {
        return new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
    }

    static Graphics2D graphics(BufferedImage i) {
        Graphics2D g = i.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g;
    }

    /** Composites a layer onto the picture with a one pixel dark outline around it. */
    static void put(BufferedImage dst, BufferedImage layer) {
        int w = layer.getWidth(), h = layer.getHeight();
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if ((layer.getRGB(x, y) >>> 24) > 0) {
                    dst.setRGB(x, y, Argb.over(dst.getRGB(x, y), layer.getRGB(x, y)));
                } else if (opaque(layer, x + 1, y) || opaque(layer, x - 1, y) || opaque(layer, x, y + 1) || opaque(layer, x, y - 1)) {
                    dst.setRGB(x, y, INK.getRGB());
                }
            }
        }
    }

    private static boolean opaque(BufferedImage i, int x, int y) {
        return x >= 0 && y >= 0 && x < i.getWidth() && y < i.getHeight() && (i.getRGB(x, y) >>> 24) > 0;
    }

    static Sprite sprite(BufferedImage i, int anchorX, int anchorY) {
        int w = i.getWidth(), h = i.getHeight();
        return new Sprite(w, h, anchorX, anchorY, i.getRGB(0, 0, w, h, null, 0, w));
    }

    /** Straight-edged polygon from x,y pairs. */
    static Path2D poly(double... p) {
        Path2D q = new Path2D.Double();
        q.moveTo(p[0], p[1]);
        for (int i = 2; i < p.length; i += 2) {
            q.lineTo(p[i], p[i + 1]);
        }
        q.closePath();
        return q;
    }

    /** Smooth closed curve through the points; a point given twice in a row stays a sharp corner. */
    static Path2D smooth(double... p) {
        int n = p.length / 2;
        Path2D q = new Path2D.Double();
        for (int i = 0; i < n; i++) {
            double x0 = p[(i - 1 + n) % n * 2], y0 = p[(i - 1 + n) % n * 2 + 1], x1 = p[i * 2], y1 = p[i * 2 + 1];
            double x2 = p[(i + 1) % n * 2], y2 = p[(i + 1) % n * 2 + 1], x3 = p[(i + 2) % n * 2], y3 = p[(i + 2) % n * 2 + 1];
            if (i == 0) {
                q.moveTo(x1, y1);
            }
            q.curveTo(x1 + (x2 - x0) / 6, y1 + (y2 - y0) / 6, x2 - (x3 - x1) / 6, y2 - (y3 - y1) / 6, x2, y2);
        }
        q.closePath();
        return q;
    }

    static void fill(Graphics2D g, Shape s, Color c) {
        g.setColor(c);
        g.fill(s);
    }

    /** Cel shading: base colour, a shadow band toward the lower right and an optional light band toward the top left. */
    static void cel(Graphics2D g, Shape s, Color base, Color shadow, Color light, double sx, double sy) {
        fill(g, s, base);
        if (shadow != null) {
            Area a = new Area(s);
            a.subtract(new Area(AffineTransform.getTranslateInstance(-sx, -sy).createTransformedShape(s)));
            fill(g, a, shadow);
        }
        if (light != null) {
            Area a = new Area(s);
            a.subtract(new Area(AffineTransform.getTranslateInstance(sx * .5, sy * .7).createTransformedShape(s)));
            fill(g, a, light);
        }
    }

    static void px(Graphics2D g, Color c, double x, double y, int w, int h) {
        g.setColor(c);
        g.fillRect((int) x, (int) y, w, h);
    }

    /** A stroke through the points; exactly three points make a curve with the middle one as control. */
    static void line(Graphics2D g, Color c, double width, double... p) {
        g.setColor(c);
        g.setStroke(new BasicStroke((float) width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D q = new Path2D.Double();
        q.moveTo(p[0], p[1]);
        if (p.length == 6) {
            q.quadTo(p[2], p[3], p[4], p[5]);
        } else {
            for (int i = 2; i < p.length; i += 2) {
                q.lineTo(p[i], p[i + 1]);
            }
        }
        g.draw(q);
    }

    /** Scattered pixels inside a shape: stubble and cloth texture. */
    static void speckle(Graphics2D g, Shape s, Color c, int every, int seed) {
        g.setColor(c);
        Rectangle r = s.getBounds();
        for (int y = r.y; y < r.y + r.height; y++) {
            for (int x = r.x; x < r.x + r.width; x++) {
                if (s.contains(x + .5, y + .5) && Math.floorMod(x * 7 + y * 13 + seed + (x * y) % 5, every) == 0) {
                    g.fillRect(x, y, 1, 1);
                }
            }
        }
    }

    static Color mix(Color a, Color b, double t) {
        return new Color((int) (a.getRed() + (b.getRed() - a.getRed()) * t), (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    static Color rgb(int hex) {
        return new Color(hex);
    }

    static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), a);
    }
}
