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

class DoubleEliminationTest {

    private Storage storage;
    private BracketsManager manager;

    @BeforeEach
    void setUp() {
        storage = new InMemoryStorage();
        manager = new BracketsManager(storage);
    }

    @Test
    void testCreateDoubleElimination() {
        Stage stage = new Stage();
        stage.setName("DE Test");
        stage.setType(Type.DOUBLE_ELIMINATION);
        Map<String, Object> settings = new HashMap<>();
        settings.put("size", 8);
        stage.setSettings(settings);

        manager.create(stage);

        List<Group> groups = storage.select("group", Group.class);
        Assertions.assertEquals(3, groups.size(), "Should have 3 groups (WB, LB, Final)");

        // Size 8 DE:
        // WB: 7 matches (1/4, Semis, Final)
        // LB: 6 matches?
        // LBR1 (2 matches), LBR2 (2), LBR3 (1), LBR4 (1) -> 6
        // Grand Final: 1 (optionally 2)
        // Total should be around 14

        List<Match> matches = storage.select("match", Match.class);
        System.out.println("DE Matches: " + matches.size());
        Assertions.assertTrue(matches.size() >= 13, "Should have matches covering both brackets");
    }
}
