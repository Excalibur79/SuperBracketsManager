package superbracketsmanager.core.updater;

import superbracketsmanager.model.*;
import superbracketsmanager.storage.Storage;

public class StageUpdater {

    private final Storage storage;

    public StageUpdater(Storage storage) {
        this.storage = storage;
    }

    public void update(Match match) {
        // 1. Check if match is completed (has a winner).
        MatchParticipant p1 = match.getOpponent1();
        MatchParticipant p2 = match.getOpponent2();

        if (p1 == null || p2 == null)
            return;
        if (p1.getId() == null && p2.getId() == null)
            return;

        // Simple scoring update logic
        if (p1.getResult() == Result.WIN || p2.getResult() == Result.WIN) {
            match.setStatus(Status.COMPLETED);
            storage.update("match", match.getId(), java.util.Map.of("status", Status.COMPLETED));

            MatchParticipant winner = (p1.getResult() == Result.WIN) ? p1 : p2;

            propagateWinner(match, winner);
            // propagateLoser(match, loser); // For DE
        }
    }

    private void propagateWinner(Match match, MatchParticipant winner) {
        // 1. Get Current Round
        java.util.List<Round> rounds = storage.select("round", Round.class, java.util.Map.of("id", match.getRoundId()));
        if (rounds.isEmpty())
            return;
        Round currentRound = rounds.get(0);

        // 2. Determine Next Round (Current number + 1)
        java.util.Map<String, Object> nextRoundFilter = new java.util.HashMap<>();
        nextRoundFilter.put("stageId", match.getStageId());
        nextRoundFilter.put("groupId", match.getGroupId());
        nextRoundFilter.put("number", currentRound.getNumber() + 1);

        java.util.List<Round> nextRounds = storage.select("round", Round.class, nextRoundFilter);
        if (nextRounds.isEmpty()) {
            // Stage completed
            return;
        }
        Round nextRound = nextRounds.get(0);

        // 3. Determine Next Match Number & Slot
        int nextMatchNumber = (match.getNumber() + 1) / 2;
        int slot = (match.getNumber() % 2 != 0) ? 1 : 2;

        // 4. Find Next Match
        java.util.Map<String, Object> matchFilter = new java.util.HashMap<>();
        matchFilter.put("roundId", nextRound.getId());
        matchFilter.put("number", nextMatchNumber);

        java.util.List<Match> nextMatches = storage.select("match", Match.class, matchFilter);
        if (nextMatches.isEmpty())
            return;

        Match nextMatch = nextMatches.get(0);

        // 5. Update Next Match
        if (slot == 1) {
            nextMatch.getOpponent1().setId(winner.getId());
        } else {
            nextMatch.getOpponent2().setId(winner.getId());
        }

        // If both opponents are now present, set status to READY
        if (nextMatch.getOpponent1().getId() != null && nextMatch.getOpponent2().getId() != null) {
            nextMatch.setStatus(Status.READY);
        }

        // Persist update
        java.util.Map<String, Object> updates = new java.util.HashMap<>();
        updates.put("status", nextMatch.getStatus());
        updates.put("opponent1", nextMatch.getOpponent1());
        updates.put("opponent2", nextMatch.getOpponent2());

        storage.update("match", nextMatch.getId(), updates);
    }
}
