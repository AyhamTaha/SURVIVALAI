package com.surviveai.map;

/** Thrown when a text map is malformed. */
public class MapFormatException extends RuntimeException {
    public MapFormatException(String message) {
        super(message);
    }
}
