package com.surviveai.visual;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CameraAndAnimatorTest {

    @Test
    void cameraStaysInsideTheWorld() {
        Camera cam = new Camera();
        cam.setWorld(960, 576);
        cam.setView(400, 300);
        cam.centerOn(0, 0);
        assertEquals(0, cam.x());
        assertEquals(0, cam.y());
        cam.centerOn(5000, 5000);
        assertEquals(960 - 400, cam.x());
        assertEquals(576 - 300, cam.y());
        cam.centerOn(480, 288);
        assertEquals(280, cam.x());
        assertEquals(138, cam.y());
    }

    @Test
    void marginLetsTheViewOverscrollAndCenterEdgeTargets() {
        Camera cam = new Camera();
        cam.setWorld(960, 576);
        cam.setView(400, 300);
        cam.setMargin(72);
        cam.centerOn(0, 0);
        assertEquals(-72, cam.x());
        assertEquals(-72, cam.y());
        cam.centerOn(5000, 5000);
        assertEquals(960 - 400 + 72, cam.x());
    }

    @Test
    void cameraCentersAWorldSmallerThanTheView() {
        Camera cam = new Camera();
        cam.setWorld(300, 200);
        cam.setView(500, 400);
        cam.centerOn(0, 0);
        assertEquals(-100, cam.x());
        assertEquals(-100, cam.y());
    }

    @Test
    void followMovesTowardTheTargetAndPanIsClamped() {
        Camera cam = new Camera();
        cam.setWorld(1000, 1000);
        cam.setView(200, 200);
        cam.centerOn(100, 100);
        double before = cam.x();
        cam.follow(600, 100, .5);
        assertTrue(cam.x() > before);
        for (int i = 0; i < 100; i++) {
            cam.follow(600, 600, .3);
        }
        assertEquals(500, cam.x());
        cam.pan(-9999, -9999);
        assertEquals(0, cam.x());
        assertEquals(0, cam.y());
    }

    @Test
    void animatorInterpolatesBetweenCells() {
        MoveAnimator a = new MoveAnimator(32, 64);
        assertFalse(a.moving(0));
        a.moveTo(64, 64, 1.0);
        assertTrue(a.moving(1.0));
        assertEquals(32, a.x(1.0), 1e-9);
        assertEquals(48, a.x(1.0 + MoveAnimator.DURATION / 2), 1e-9);
        assertEquals(64, a.x(1.0 + MoveAnimator.DURATION), 1e-9);
        assertFalse(a.moving(1.0 + MoveAnimator.DURATION + .01));
        assertEquals(64, a.y(5.0), 1e-9);
    }

    @Test
    void animatorAcceptsTheNextStepBeforeTheGlideEnds() {
        MoveAnimator a = new MoveAnimator(0, 0);
        a.moveTo(32, 0, 0);
        assertFalse(a.readyForNext(0.01));
        assertTrue(a.readyForNext(MoveAnimator.DURATION * .7));
        a.moveTo(64, 0, MoveAnimator.DURATION * .7);
        assertTrue(a.x(MoveAnimator.DURATION * .7) > 20, "continues from where it was, no jump back");
    }

    @Test
    void walkFramesCycleThroughAllFourAndAlternateFeet() {
        MoveAnimator a = new MoveAnimator(0, 0);
        a.moveTo(32, 0, 0);
        int f1 = a.walkFrame(0.01), f2 = a.walkFrame(MoveAnimator.DURATION * .9);
        a.moveTo(64, 0, 1);
        int f3 = a.walkFrame(1.01), f4 = a.walkFrame(1 + MoveAnimator.DURATION * .9);
        assertEquals(java.util.Set.of(0, 1, 2, 3), java.util.Set.of(f1, f2, f3, f4));
    }
}
