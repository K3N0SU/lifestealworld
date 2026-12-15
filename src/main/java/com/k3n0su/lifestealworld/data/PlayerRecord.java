package com.k3n0su.lifestealworld.data;

public record PlayerRecord(String name, int hearts, long lastSeen) {

    public PlayerRecord withName(String newName) {
        return new PlayerRecord(newName, hearts, lastSeen);
    }

    public PlayerRecord withHearts(int newHearts) {
        return new PlayerRecord(name, newHearts, lastSeen);
    }

    public PlayerRecord withLastSeen(long time) {
        return new PlayerRecord(name, hearts, time);
    }
}
