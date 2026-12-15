package com.k3n0su.lifestealworld.data;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerDataStoreTest {

    @TempDir
    Path dir;

    @Test
    void roundTripKeepsEveryField() throws IOException {
        PlayerDataStore store = new PlayerDataStore(dir.resolve("data").resolve("players.yml"));
        Map<UUID, PlayerRecord> records = new HashMap<>();
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        records.put(first, new PlayerRecord("Alex", 17, 1_700_000_000_000L));
        records.put(second, new PlayerRecord("Steve", 5, 42L));

        store.write(records);
        Map<UUID, PlayerRecord> loaded = store.load(10);

        assertEquals(records, loaded);
        assertFalse(Files.exists(store.file().resolveSibling("players.yml.tmp")));
    }

    @Test
    void overwriteReplacesPreviousContent() throws IOException {
        PlayerDataStore store = new PlayerDataStore(dir.resolve("players.yml"));
        UUID uuid = UUID.randomUUID();
        store.write(Map.of(uuid, new PlayerRecord("Alex", 12, 1L)));
        store.write(Map.of(uuid, new PlayerRecord("Alex", 8, 2L)));
        assertEquals(new PlayerRecord("Alex", 8, 2L), store.load(10).get(uuid));
    }

    @Test
    void missingFileLoadsEmpty() throws IOException {
        assertTrue(new PlayerDataStore(dir.resolve("absent.yml")).load(10).isEmpty());
    }

    @Test
    void invalidEntriesAreSkippedAndMissingHeartsUseDefault() throws IOException {
        UUID uuid = UUID.randomUUID();
        Path file = dir.resolve("players.yml");
        Files.writeString(file, """
                players:
                  not-a-uuid:
                    hearts: 3
                  %s:
                    name: Alex
                """.formatted(uuid), StandardCharsets.UTF_8);
        Map<UUID, PlayerRecord> loaded = new PlayerDataStore(file).load(10);
        assertEquals(1, loaded.size());
        assertEquals(new PlayerRecord("Alex", 10, 0L), loaded.get(uuid));
    }

    @Test
    void corruptFileThrowsInsteadOfLoadingEmpty() throws IOException {
        Path file = dir.resolve("players.yml");
        Files.writeString(file, "players: [unclosed", StandardCharsets.UTF_8);
        assertThrows(IOException.class, () -> new PlayerDataStore(file).load(10));
    }
}
