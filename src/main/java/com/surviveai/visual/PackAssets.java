package com.surviveai.visual;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Map;
import javax.imageio.ImageIO;

/** Loads pack images as plain pixel arrays (no JavaFX), once each. Callers must not change the pixels. */
public final class PackAssets {
    private PackAssets() {}

    private static final Map<PackFile, Sprite> CACHE = new EnumMap<>(PackFile.class);

    public static synchronized Sprite load(PackFile file) {
        return CACHE.computeIfAbsent(file, PackAssets::read);
    }

    private static Sprite read(PackFile file) {
        try (InputStream in = PackAssets.class.getResourceAsStream(file.path())) {
            if (in == null) {
                throw new IllegalStateException("Missing pack file " + file.path());
            }
            BufferedImage img = ImageIO.read(in);
            int w = img.getWidth(), h = img.getHeight();
            return new Sprite(w, h, 0, 0, img.getRGB(0, 0, w, h, null, 0, w));
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read pack file " + file.path(), e);
        }
    }
}
