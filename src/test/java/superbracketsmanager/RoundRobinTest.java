package superbracketsmanager;

import superbracketsmanager.core.BracketsManager;
import superbracketsmanager.model.*;
import superbracketsmanager.storage.InMemoryStorage;
import superbracketsmanager.storage.Storage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

class RoundRobinTest {

    private Storage storage;
    private BracketsManager manager;

    @BeforeEach
    void setUp() {
        storage = new InMemoryStorage();
        manager = new BracketsManager(storage);
    }

    @Test
    void testCreateRoundRobin() {
        Stage stage = new Stage();
        stage.setName("RR Test");
        stage.setType(Type.ROUND_ROBIN);
        Map<String, Object> settings = new HashMap<>();
        settings.put("size", 4);
        stage.setSettings(settings);

        manager.create(stage);

        List<Match> matches = storage.select("match", Match.class);
        // 4 participants -> 3 rounds -> 2 matches per round -> 6 matches total
        Assertions.assertEquals(6, matches.size(), "Should have 6 matches for 4 participants");
    }
}
