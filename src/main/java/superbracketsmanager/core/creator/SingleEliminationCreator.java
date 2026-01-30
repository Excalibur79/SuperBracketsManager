package superbracketsmanager.core.creator;

import superbracketsmanager.model.*;
import superbracketsmanager.storage.Storage;

import java.util.List;

public class SingleEliminationCreator extends StageCreator {

    public SingleEliminationCreator(Storage storage) {
        super(storage);
    }

    @Override
    public void create(Stage stage) {
        int participantCount = (int) stage.getSettings().get("size"); // Assuming size is passed
        int powerOfTwo = nextPowerOfTwo(participantCount);

        // Create Group
        Group group = new Group();
        group.setStageId(stage.getId());
        group.setNumber(1);
        String groupId = storage.insert("group", group);

        // Calculate Rounds
        int totalRounds = (int) (Math.log(powerOfTwo) / Math.log(2));

        // Create Matches for Round 1 (WB Round 1)
        // Seeding logic here to determine matchups

        List<Integer> seeds = getSeeds(powerOfTwo);

        // Create rounds
        for (int r = 0; r < totalRounds; r++) {
            Round round = new Round();
            round.setStageId(stage.getId());
            round.setGroupId(groupId);
            round.setNumber(r + 1);
            String roundId = storage.insert("round", round);

            int matchCount = powerOfTwo / (int) Math.pow(2, r + 1);
            for (int m = 0; m < matchCount; m++) {
                MatchParticipant p1 = new MatchParticipant();
                MatchParticipant p2 = new MatchParticipant();

                if (r == 0) {
                    // Initial round, map seeds
                    // Matches are ordered. Match 1 gets seeds[0] vs seeds[1], etc.
                    // IMPORTANT: The standard seeding list [1, 16, 8, 9...] gives pairings (1,16),
                    // (8,9) naturally if we take pairs.
                    int seed1 = seeds.get(m * 2);
                    int seed2 = seeds.get(m * 2 + 1);

                    p1.setPosition(seed1);
                    p1.setId(String.valueOf(seed1)); // Default behavior: ID = Seed

                    p2.setPosition(seed2);
                    p2.setId(String.valueOf(seed2)); // Default behavior: ID = Seed
                } else {
                    // Propagate from previous matches (TBD)
                }

                createMatch(stage.getId(), groupId, roundId, m + 1, p1, p2);
            }
        }
    }
}
