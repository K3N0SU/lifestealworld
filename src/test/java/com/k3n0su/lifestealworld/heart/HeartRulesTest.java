package com.k3n0su.lifestealworld.heart;

import org.junit.jupiter.api.Test;

import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HeartRulesTest {

    private final HeartRules rules = new HeartRules(10, 5, 20);

    @Test
    void clampKeepsHeartsInsideBounds() {
        assertEquals(5, rules.clamp(-3));
        assertEquals(5, rules.clamp(4));
        assertEquals(12, rules.clamp(12));
        assertEquals(20, rules.clamp(21));
        assertEquals(20, rules.clamp(Integer.MAX_VALUE));
    }

    @Test
    void addClampsAndDoesNotOverflow() {
        assertEquals(13, rules.add(10, 3));
        assertEquals(20, rules.add(18, 5));
        assertEquals(5, rules.add(6, -4));
        assertEquals(20, rules.add(Integer.MAX_VALUE, Integer.MAX_VALUE));
        assertEquals(5, rules.add(Integer.MIN_VALUE, Integer.MIN_VALUE));
    }

    @Test
    void maxHealthIsTwoPointsPerHeart() {
        assertEquals(20.0, rules.maxHealth(10));
        assertEquals(10.0, rules.maxHealth(1));
        assertEquals(40.0, rules.maxHealth(99));
    }

    @Test
    void withdrawCannotGoBelowMinimum() {
        assertEquals(5, rules.withdrawable(10));
        assertTrue(rules.canWithdraw(10, 5));
        assertFalse(rules.canWithdraw(10, 6));
        assertFalse(rules.canWithdraw(5, 1));
        assertFalse(rules.canWithdraw(10, 0));
        assertFalse(rules.canWithdraw(10, -2));
        assertEquals(0, rules.withdrawable(3));
    }

    @Test
    void redeemStopsAtMaximum() {
        assertTrue(rules.canRedeem(19));
        assertFalse(rules.canRedeem(20));
        assertFalse(rules.canRedeem(25));
    }

    @Test
    void killTransfersOneHeart() {
        DeathOutcome outcome = rules.resolveDeath(10, OptionalInt.of(12), true, true);
        assertTrue(outcome.victimLostHeart());
        assertEquals(9, outcome.victimHearts());
        assertTrue(outcome.killerGainedHeart());
        assertEquals(13, outcome.killerHearts());
        assertFalse(outcome.dropHeartItem());
    }

    @Test
    void killerAtMaximumDropsItemWhenEnabled() {
        DeathOutcome dropped = rules.resolveDeath(10, OptionalInt.of(20), true, true);
        assertTrue(dropped.victimLostHeart());
        assertFalse(dropped.killerGainedHeart());
        assertEquals(20, dropped.killerHearts());
        assertTrue(dropped.dropHeartItem());

        DeathOutcome kept = rules.resolveDeath(10, OptionalInt.of(20), true, false);
        assertTrue(kept.victimLostHeart());
        assertFalse(kept.dropHeartItem());
    }

    @Test
    void victimAtMinimumLosesNothingAndKillerGainsNothing() {
        DeathOutcome outcome = rules.resolveDeath(5, OptionalInt.of(10), true, true);
        assertFalse(outcome.victimLostHeart());
        assertEquals(5, outcome.victimHearts());
        assertFalse(outcome.killerGainedHeart());
        assertEquals(10, outcome.killerHearts());
        assertFalse(outcome.dropHeartItem());
    }

    @Test
    void naturalDeathOnlyCostsHeartWhenConfigured() {
        DeathOutcome costs = rules.resolveDeath(10, OptionalInt.empty(), true, true);
        assertTrue(costs.victimLostHeart());
        assertEquals(9, costs.victimHearts());
        assertFalse(costs.killerGainedHeart());

        DeathOutcome free = rules.resolveDeath(10, OptionalInt.empty(), false, true);
        assertFalse(free.victimLostHeart());
        assertEquals(10, free.victimHearts());
    }

    @Test
    void rejectsInvalidBounds() {
        assertThrows(IllegalArgumentException.class, () -> new HeartRules(10, 0, 20));
        assertThrows(IllegalArgumentException.class, () -> new HeartRules(10, 15, 12));
        assertThrows(IllegalArgumentException.class, () -> new HeartRules(25, 5, 20));
        assertThrows(IllegalArgumentException.class, () -> new HeartRules(10, 5, HeartRules.ABSOLUTE_MAXIMUM + 1));
    }
}
