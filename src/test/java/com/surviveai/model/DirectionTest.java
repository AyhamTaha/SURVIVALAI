package com.surviveai.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class DirectionTest {

    @Test
    void betweenAdjacentCells() {
        Position c = new Position(3, 3);
        assertEquals(Direction.UP, Direction.between(c, new Position(3, 2)));
        assertEquals(Direction.RIGHT, Direction.between(c, new Position(4, 3)));
        assertEquals(Direction.DOWN, Direction.between(c, new Position(3, 4)));
        assertEquals(Direction.LEFT, Direction.between(c, new Position(2, 3)));
    }

    @Test
    void betweenNonAdjacentIsNull() {
        Position c = new Position(3, 3);
        assertNull(Direction.between(c, c));
        assertNull(Direction.between(c, new Position(4, 4)));
        assertNull(Direction.between(c, new Position(3, 5)));
    }
}
