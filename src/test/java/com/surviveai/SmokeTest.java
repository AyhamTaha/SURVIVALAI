package com.surviveai;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.surviveai.ui.App;
import org.junit.jupiter.api.Test;

/** Build-pipeline smoke test only; real algorithm tests arrive in milestones 4-5. */
class SmokeTest {
    @Test
    void appTitleIsConfigured() {
        assertEquals("SURVIVE: AI", App.TITLE);
    }
}
