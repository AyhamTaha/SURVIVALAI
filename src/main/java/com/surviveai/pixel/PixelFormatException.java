package com.surviveai.pixel;

/** Thrown when a pixel-art sheet is malformed. */
public class PixelFormatException extends RuntimeException {
    public PixelFormatException(String message) {
        super(message);
    }
}
