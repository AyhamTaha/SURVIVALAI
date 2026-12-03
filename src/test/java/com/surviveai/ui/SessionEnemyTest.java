package com.surviveai.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SessionEnemyTest {

    private static Session at(int level) {
        Session s = new Session();
        s.level = level;
        return s;
    }

    @Test
    void onByDefaultOnlyOnLevelFour() {
        assertFalse(at(1).enemyOn());
        assertFalse(at(2).enemyOn());
        assertTrue(at(3).enemyOn());
    }

    @Test
    void neverOnLevelOne() {
        Session s = at(0);
        assertFalse(s.enemyAvailable());
        s.toggleEnemy();
        assertFalse(s.enemyOn());
    }

    @Test
    void theChoiceIsRememberedPerLevel() {
        Session s = at(1);
        s.toggleEnemy();
        assertTrue(s.enemyOn());
        s.level = 3;
        s.toggleEnemy();
        assertFalse(s.enemyOn());
        s.level = 1;
        assertEquals(true, s.enemyOn());
    }
}
