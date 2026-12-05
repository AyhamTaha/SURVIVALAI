package com.surviveai.metrics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BarScaleTest {

    @Test
    void similarValuesAreShownAsTheyAre() {
        BarScale s = BarScale.of(325, 129, 55, 235);
        assertFalse(s.isCut(325));
        assertEquals(325, s.height(325));
    }

    @Test
    void oneHugeValueIsCutJustAboveTheNextLargest() {
        BarScale s = BarScale.of(325, 129, 55, 235, 36258);
        assertTrue(s.isCut(36258));
        assertEquals(455, s.height(36258));
        assertFalse(s.isCut(325));
        assertEquals(325, s.height(325));
    }

    @Test
    void nothingIsCutWhenThereIsNothingToCompareWith() {
        assertEquals(6, BarScale.of(6).height(6));
        assertEquals(40, BarScale.of(0, 0, 40).height(40));
    }
}
