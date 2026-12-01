package com.surviveai.visual;

/** A painted image with an anchor (the point that sits on the ground, e.g. the feet or the tree base). */
public record Sprite(int width, int height, int anchorX, int anchorY, int[] argb) {
}
