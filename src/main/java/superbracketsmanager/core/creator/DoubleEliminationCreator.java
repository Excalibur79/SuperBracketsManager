package superbracketsmanager.core.creator;

import superbracketsmanager.model.*;
import superbracketsmanager.storage.Storage;

import java.util.List;

public class DoubleEliminationCreator extends StageCreator {

    public DoubleEliminationCreator(Storage storage) {
        super(storage);
    }

    @Override
    public void create(Stage stage) {
        int participantCount = (int) stage.getSettings().get("size");
        int powerOfTwo = nextPowerOfTwo(participantCount);
        int totalRounds = (int) (Math.log(powerOfTwo) / Math.log(2));

        // Group 1: Winner Bracket
        Group wb = new Group();
        wb.setStageId(stage.getId());
        wb.setNumber(1); // Convention: 1 = WB
        String wbId = storage.insert("group", wb);

        // Group 2: Loser Bracket
        Group lb = new Group();
        lb.setStageId(stage.getId());
        lb.setNumber(2); // Convention: 2 = LB
        String lbId = storage.insert("group", lb);

        // Group 3: Grand Final
        Group finalGroup = new Group();
        finalGroup.setStageId(stage.getId());
        finalGroup.setNumber(3);
        String finalGroupId = storage.insert("group", finalGroup);

        // --- Winner Bracket Creation ---
        List<Integer> seeds = getSeeds(powerOfTwo);

        for (int r = 0; r < totalRounds; r++) {
            Round round = new Round();
            round.setStageId(stage.getId());
            round.setGroupId(wbId);
            round.setNumber(r + 1);
            String roundId = storage.insert("round", round);

            int matchCount = powerOfTwo / (int) Math.pow(2, r + 1);
            for (int m = 0; m < matchCount; m++) {
                MatchParticipant p1 = new MatchParticipant();
                MatchParticipant p2 = new MatchParticipant();

                if (r == 0) {
                    int seed1 = seeds.get(m * 2);
                    int seed2 = seeds.get(m * 2 + 1);
                    p1.setPosition(seed1);
                    p1.setId(String.valueOf(seed1)); // Default ID = Seed
                    p2.setPosition(seed2);
                    p2.setId(String.valueOf(seed2));
                }

                createMatch(stage.getId(), wbId, roundId, m + 1, p1, p2);
            }
        }

        // --- Loser Bracket Creation ---
        // LB Rounds: (N-1) * 2 - 2? No, slightly complex.
        // It generally has 2 * (WBrounds - 1) rounds.
        // Round 1 LB matches losers of WB Round 1.
        // Round 2 LB matches winners of LB R1 vs losers of WB R2.

        int lbRounds = (totalRounds - 1) * 2;
        int lbMatchCount = powerOfTwo / 4; // Starts with half of WB R1 losers

        for (int r = 0; r < lbRounds; r++) {
            Round round = new Round();
            round.setStageId(stage.getId());
            round.setGroupId(lbId);
            round.setNumber(r + 1);
            String roundId = storage.insert("round", round);

            for (int m = 0; m < lbMatchCount; m++) {
                createMatch(stage.getId(), lbId, roundId, m + 1, new MatchParticipant(), new MatchParticipant());
            }

            // LB match count decreases every 2 rounds
            if (r % 2 != 0) {
                lbMatchCount /= 2;
            }
        }

        // --- Grand Final ---
        Round finalRound = new Round();
        finalRound.setStageId(stage.getId());
        finalRound.setGroupId(finalGroupId);
        finalRound.setNumber(1);
        String finalRoundId = storage.insert("round", finalRound);

        // Usually 1 potential match, optional reset match
        createMatch(stage.getId(), finalGroupId, finalRoundId, 1, new MatchParticipant(), new MatchParticipant());
        // Optional bracket reset match could be added here or handled dynamically
    }
}
