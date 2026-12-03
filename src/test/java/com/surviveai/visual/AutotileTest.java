package com.surviveai.visual;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class AutotileTest {

    @Test
    void autotileRule() {
        assertEquals(1, Autotile.col(true, true));
        assertEquals(0, Autotile.col(false, true));
        assertEquals(2, Autotile.col(true, false));
        assertEquals(3, Autotile.col(false, false));
        assertEquals(1, Autotile.row(true, true));
        assertEquals(0, Autotile.row(false, true));
        assertEquals(2, Autotile.row(true, false));
        assertEquals(3, Autotile.row(false, false));
    }
}
