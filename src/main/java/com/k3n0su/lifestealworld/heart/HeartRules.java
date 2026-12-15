package com.k3n0su.lifestealworld.heart;

import java.util.OptionalInt;

public record HeartRules(int starting, int minimum, int maximum) {

    public static final double HEALTH_PER_HEART = 2.0;
    public static final int ABSOLUTE_MAXIMUM = 512;

    public HeartRules {
        if (minimum < 1) {
            throw new IllegalArgumentException("minimum must be at least 1");
        }
        if (maximum < minimum || maximum > ABSOLUTE_MAXIMUM) {
            throw new IllegalArgumentException("maximum must be between minimum and " + ABSOLUTE_MAXIMUM);
        }
        if (starting < minimum || starting > maximum) {
            throw new IllegalArgumentException("starting must be between minimum and maximum");
        }
    }

    public int clamp(int hearts) {
        return Math.max(minimum, Math.min(maximum, hearts));
    }

    public int add(int current, int delta) {
        long result = (long) current + delta;
        if (result > Integer.MAX_VALUE) {
            return maximum;
        }
        if (result < Integer.MIN_VALUE) {
            return minimum;
        }
        return clamp((int) result);
    }

    public double maxHealth(int hearts) {
        return clamp(hearts) * HEALTH_PER_HEART;
    }

    public int withdrawable(int current) {
        return clamp(current) - minimum;
    }

    public boolean canWithdraw(int current, int amount) {
        return amount > 0 && amount <= withdrawable(current);
    }

    public boolean canRedeem(int current) {
        return clamp(current) < maximum;
    }

    public DeathOutcome resolveDeath(int victimHearts, OptionalInt killerHearts, boolean costsHeart,
                                     boolean dropHeartAtMax) {
        int victim = clamp(victimHearts);
        int killer = killerHearts.isPresent() ? clamp(killerHearts.getAsInt()) : -1;
        if (!costsHeart || victim <= minimum) {
            return new DeathOutcome(victim, false, killer, false, false);
        }
        int victimAfter = victim - 1;
        if (killerHearts.isEmpty()) {
            return new DeathOutcome(victimAfter, true, killer, false, false);
        }
        if (killer < maximum) {
            return new DeathOutcome(victimAfter, true, killer + 1, true, false);
        }
        return new DeathOutcome(victimAfter, true, killer, false, dropHeartAtMax);
    }
}
