package com.surviveai.visual;

/** Weather over a level (purely visual: it changes no rule and no search). */
public enum Weather {
    CLEAR, FOG, RAIN;

    /** Fog lies on the second level and it rains on the third. */
    public static Weather forLevel(int index) {
        return index == 1 ? FOG : index == 2 ? RAIN : CLEAR;
    }
}
