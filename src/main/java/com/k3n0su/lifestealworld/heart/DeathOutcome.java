package com.k3n0su.lifestealworld.heart;

public record DeathOutcome(int victimHearts, boolean victimLostHeart, int killerHearts,
                           boolean killerGainedHeart, boolean dropHeartItem) {
}
