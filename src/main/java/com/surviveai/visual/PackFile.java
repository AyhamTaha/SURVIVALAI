package com.surviveai.visual;

/** Every image the game takes from the CC0 Ninja Adventure pack (see /pack/LICENSE.txt). */
public enum PackFile {
    FLOOR("tiles/TilesetFloor.png"),
    WATER("tiles/TilesetWater.png"),
    NATURE("tiles/TilesetNature.png"),
    DESERT("tiles/TilesetDesert.png"),
    CAMP("tiles/tileset_camp.png"),
    NUT("items/Nut.png"),
    RIPPLES("anim/Ripples.png"),
    FLOWERS("anim/Flowers.png"),
    FLAG_RED("anim/FlagRed.png"),
    ROBOT_WALK("actors/RobotWalk.png"),
    ROBOT_IDLE("actors/RobotIdle.png"),
    ENEMY_IDLE("actors/EnemyIdle.png"),
    ENEMY_WALK("actors/EnemyWalk.png"),
    ENEMY_HIT("actors/EnemyHit.png");

    private final String path;

    PackFile(String path) {
        this.path = "/pack/" + path;
    }

    public String path() {
        return path;
    }
}
