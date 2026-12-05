package com.surviveai.playback;

import com.surviveai.rules.EnemyController;

/** What the walker says when its route is planned again while the monster is around. */
public final class WalkRemark {
    private WalkRemark() {}

    /**
     * @param avoidedEnemy false when the only route goes through the danger zone
     * @param monsterMoved true when the monster's step caused the new plan, false at the start of a walk
     * @param hit          true when that step touched the walker
     */
    public static String of(boolean avoidedEnemy, boolean monsterMoved, boolean hit) {
        String plan = !avoidedEnemy ? "No safe route. Taking the risk."
                : hit ? "Replanning."
                : monsterMoved ? "The enemy moved. Replanning." : "Planning around the monster.";
        return hit ? "The monster hit me! -" + EnemyController.DAMAGE + " energy. " + plan : plan;
    }
}
