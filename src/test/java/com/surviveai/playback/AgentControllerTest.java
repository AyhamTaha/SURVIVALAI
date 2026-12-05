package com.surviveai.playback;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.surviveai.playback.AgentController.State;
import org.junit.jupiter.api.Test;

class AgentControllerTest {

    @Test
    void agentWalksAfterASuccessfulSearch() {
        AgentController a = new AgentController(true);
        assertEquals(-1, a.algorithm());
        assertTrue(a.choose(3, false));
        assertEquals(State.SEARCHING, a.state());
        assertEquals(3, a.algorithm());
        a.searchFinished(true);
        assertEquals(State.WALKING, a.state());
        a.arrived();
        assertEquals(State.IDLE, a.state());
    }

    @Test
    void onlyAPlayersHeroCanBeSteeredByHand() {
        assertTrue(new AgentController(false).acceptsMoveKeys());
        assertFalse(new AgentController(true).acceptsMoveKeys());
    }

    @Test
    void playerModeWaitsForEnter() {
        AgentController a = new AgentController(false);
        a.choose(0, false);
        a.searchFinished(true);
        assertEquals(State.READY, a.state());
        assertTrue(a.enter());
        assertEquals(State.WALKING, a.state());
    }

    @Test
    void failedSearchReturnsToIdle() {
        AgentController a = new AgentController(true);
        a.choose(1, false);
        a.searchFinished(false);
        assertEquals(State.IDLE, a.state());
        assertEquals(1, a.algorithm(), "the chosen algorithm is remembered for hints");
    }

    @Test
    void chooseIsIgnoredWhenGameIsOver() {
        AgentController a = new AgentController(true);
        assertFalse(a.choose(2, true));
        assertEquals(State.IDLE, a.state());
        assertEquals(-1, a.algorithm());
    }

    @Test
    void theFifthBrainCanBeChosen() {
        AgentController a = new AgentController(true);
        assertTrue(a.choose(4, false));
        assertEquals(4, a.algorithm());
    }

    @Test
    void chooseRejectsUnknownIndex() {
        AgentController a = new AgentController(true);
        assertFalse(a.choose(-1, false));
        assertFalse(a.choose(5, false));
        assertEquals(State.IDLE, a.state());
    }

    @Test
    void cancelFromAnyStateGoesIdle() {
        AgentController a = new AgentController(false);
        a.cancel();
        assertEquals(State.IDLE, a.state());
        a.choose(0, false);
        a.cancel();
        assertEquals(State.IDLE, a.state());
        a.searchFinished(true);
        assertEquals(State.IDLE, a.state(), "a late search result is ignored");
        a.choose(0, false);
        a.searchFinished(true);
        a.cancel();
        assertEquals(State.IDLE, a.state());
        a.choose(0, false);
        a.searchFinished(true);
        a.enter();
        a.cancel();
        assertEquals(State.IDLE, a.state());
    }

    @Test
    void enterOnlyWorksWhenReady() {
        AgentController a = new AgentController(false);
        assertFalse(a.enter());
        a.choose(0, false);
        assertFalse(a.enter());
        a.searchFinished(true);
        assertTrue(a.enter());
        assertFalse(a.enter());
    }

    @Test
    void pickingAnotherBrainStopsTheCurrentPlan() {
        AgentController a = new AgentController(true);
        a.choose(0, false);
        a.searchFinished(true);
        assertFalse(a.brainChanged(0), "the same brain keeps walking");
        assertEquals(State.WALKING, a.state());
        assertTrue(a.brainChanged(3));
        assertEquals(State.IDLE, a.state());
        assertEquals(3, a.algorithm(), "hints and buttons follow the new choice");
        assertFalse(a.brainChanged(1), "nothing to stop while idle");
        assertEquals(1, a.algorithm());
    }
}
