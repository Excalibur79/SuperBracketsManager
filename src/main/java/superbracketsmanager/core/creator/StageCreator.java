package superbracketsmanager.core.creator;

import superbracketsmanager.model.*;
import superbracketsmanager.storage.Storage;

import java.util.ArrayList;
import java.util.List;

public abstract class StageCreator {

    protected final Storage storage;

    public StageCreator(Storage storage) {
        this.storage = storage;
    }

    public abstract void create(Stage stage);

    protected void createMatch(String stageId, String groupId, String roundId, int number, MatchParticipant opponent1,
            MatchParticipant opponent2) {
        Match match = new Match();
        match.setStageId(stageId);
        match.setGroupId(groupId);
        match.setRoundId(roundId);
        match.setNumber(number);
        match.setOpponent1(opponent1);
        match.setOpponent2(opponent2);
        match.setStatus(Status.LOCKED);
        storage.insert("match", match);
    }

    protected int nextPowerOfTwo(int n) {
        if (n <= 0)
            return 0;
        int count = 0;
        if ((n & (n - 1)) == 0)
            return n;

        while (n != 0) {
            n >>= 1;
            count += 1;
        }

        return 1 << count;
    }

    // Standard competitive bracket seeding
    protected List<Integer> getSeeds(int participantCount) {
        int rounds = (int) (Math.log(participantCount) / Math.log(2));
        List<Integer> seeds = new ArrayList<>();
        seeds.add(1);
        seeds.add(2);

        for (int i = 0; i < rounds - 1; i++) {
            List<Integer> currentSeeds = new ArrayList<>(seeds);
            seeds.clear();
            int mapSize = (int) Math.pow(2, i + 2) + 1;
            for (Integer seed : currentSeeds) {
                seeds.add(seed);
                seeds.add(mapSize - seed);
            }
        }
        return seeds;
    }
}
