package superbracketsmanager;

import superbracketsmanager.core.BracketsManager;
import superbracketsmanager.core.updater.StageUpdater;
import superbracketsmanager.model.*;
import superbracketsmanager.storage.InMemoryStorage;
import superbracketsmanager.storage.Storage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Comparator;

class TournamentSimulationTest {

    @Test
    void testFullSingleEliminationTournament() {
        // Setup
        Storage storage = new InMemoryStorage();
        BracketsManager manager = new BracketsManager(storage);
        StageUpdater updater = new StageUpdater(storage);

        // Create Tournament (8 Players)
        Stage stage = new Stage();
        stage.setName("Grand Championship");
        stage.setType(Type.SINGLE_ELIMINATION);
        Map<String, Object> settings = new HashMap<>();
        settings.put("size", 8);
        stage.setSettings(settings);
        manager.create(stage);

        // --- Round 1 (Quarter-Finals) ---
        List<Round> rounds = storage.select("round", Round.class);
        Round r1 = rounds.stream().filter(r -> r.getNumber() == 1).findFirst().orElseThrow();
        List<Match> r1Matches = storage.select("match", Match.class, Map.of("roundId", r1.getId()));
        r1Matches.sort(Comparator.comparingInt(Match::getNumber));

        Assertions.assertEquals(4, r1Matches.size());

        // Simulate Wins: Player 1, 3, 5, 7 advance (Seeds are 1vs8, 2vs7 etc, but
        // simplified logic here)
        // Match 1: Winner 1
        completeMatch(updater, r1Matches.get(0), Result.WIN);
        // Match 2: Winner 2 (let's say)
        completeMatch(updater, r1Matches.get(1), Result.WIN);
        // Match 3: Winner 3
        completeMatch(updater, r1Matches.get(2), Result.WIN);
        // Match 4: Winner 4
        completeMatch(updater, r1Matches.get(3), Result.WIN);

        // --- Round 2 (Semi-Finals) ---
        Round r2 = rounds.stream().filter(r -> r.getNumber() == 2).findFirst().orElseThrow();
        List<Match> r2Matches = storage.select("match", Match.class, Map.of("roundId", r2.getId()));
        r2Matches.sort(Comparator.comparingInt(Match::getNumber));
        Assertions.assertEquals(2, r2Matches.size());

        // Verify winners advanced
        Match m2_1 = r2Matches.get(0);
        Assertions.assertNotNull(m2_1.getOpponent1().getId());
        Assertions.assertNotNull(m2_1.getOpponent2().getId());

        // Simulate Semi-Final Wins
        completeMatch(updater, m2_1, Result.WIN);
        completeMatch(updater, r2Matches.get(1), Result.WIN);

        // --- Round 3 (Final) ---
        Round r3 = rounds.stream().filter(r -> r.getNumber() == 3).findFirst().orElseThrow();
        List<Match> r3Matches = storage.select("match", Match.class, Map.of("roundId", r3.getId()));
        Assertions.assertEquals(1, r3Matches.size());

        Match finalMatch = r3Matches.get(0);
        Assertions.assertEquals(Status.READY, finalMatch.getStatus());

        // Grand Final
        completeMatch(updater, finalMatch, Result.WIN);

        // Verify Tournament Completed
        finalMatch = storage.select("match", Match.class, Map.of("id", finalMatch.getId())).get(0);
        Assertions.assertEquals(Status.COMPLETED, finalMatch.getStatus());
        Assertions.assertEquals(Result.WIN, finalMatch.getOpponent1().getResult());
    }

    private void completeMatch(StageUpdater updater, Match match, Result p1Result) {
        match.getOpponent1().setResult(p1Result);
        match.getOpponent2().setResult(p1Result == Result.WIN ? Result.LOSS : Result.WIN);
        updater.update(match);
    }
}
