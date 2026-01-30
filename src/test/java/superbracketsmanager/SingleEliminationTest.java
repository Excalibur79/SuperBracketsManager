package superbracketsmanager;

import superbracketsmanager.core.BracketsManager;
import superbracketsmanager.core.updater.StageUpdater;
import superbracketsmanager.model.*;
import superbracketsmanager.storage.InMemoryStorage;
import superbracketsmanager.storage.Storage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

class SingleEliminationTest {

    private Storage storage;
    private BracketsManager manager;

    @BeforeEach
    void setUp() {
        storage = new InMemoryStorage();
        manager = new BracketsManager(storage);
    }

    @Test
    void testCreateSingleElimination() {
        Stage stage = new Stage();
        stage.setName("SE Test");
        stage.setType(Type.SINGLE_ELIMINATION);
        Map<String, Object> settings = new HashMap<>();
        settings.put("size", 8);
        stage.setSettings(settings);

        manager.create(stage);

        List<Match> matches = storage.select("match", Match.class);
        Assertions.assertEquals(7, matches.size(), "Should have 7 matches for 8 participants");

        List<Round> rounds = storage.select("round", Round.class);
        Assertions.assertEquals(3, rounds.size(), "Should have 3 rounds (8->4->2->1)");
    }

    @Test
    void testProgression() {
        Stage stage = new Stage();
        stage.setName("Progression Test");
        stage.setType(Type.SINGLE_ELIMINATION);
        Map<String, Object> settings = new HashMap<>();
        settings.put("size", 4);
        stage.setSettings(settings); // 4 participants: 2 semis, 1 final

        manager.create(stage);

        // Fetch Semi-Finals (Round 1)
        List<Match> matches = storage.select("match", Match.class);

        // p1 (Pos 1) vs p4 (Pos 4) -> Match 1
        // p2 (Pos 2) vs p3 (Pos 3) -> Match 2

        // Find Match 1
        Match match1 = matches.stream().filter(m -> m.getNumber() == 1 && m.getRoundId() == 1).findFirst()
                .orElseThrow();

        // Simulate Win for P1
        match1.getOpponent1().setResult(Result.WIN);
        match1.getOpponent2().setResult(Result.LOSS);

        StageUpdater updater = new StageUpdater(storage);
        updater.update(match1);

        // Check Final (Match in Round 2)
        // We need to find Round 2 ID first or just check the only match in Round 2
        Match finalMatch = matches.stream()
                .filter(m -> {
                    List<Round> r = storage.select("round", Round.class, Map.of("id", m.getRoundId()));
                    return r.get(0).getNumber() == 2;
                })
                .findFirst().orElseThrow();

        // Refresh final match from storage
        finalMatch = storage.select("match", Match.class, Map.of("id", finalMatch.getId())).get(0);

        Assertions.assertNotNull(finalMatch.getOpponent1().getId(), "Winner should be propagated to Final");
        Assertions.assertEquals(match1.getOpponent1().getId(), finalMatch.getOpponent1().getId());
    }
}
