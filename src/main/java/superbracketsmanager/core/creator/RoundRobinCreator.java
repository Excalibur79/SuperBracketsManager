package superbracketsmanager.core.creator;

import superbracketsmanager.model.*;
import superbracketsmanager.storage.Storage;

import java.util.ArrayList;
import java.util.List;

public class RoundRobinCreator extends StageCreator {

    public RoundRobinCreator(Storage storage) {
        super(storage);
    }

    @Override
    public void create(Stage stage) {
        // Simple Round Robin: 1 Group
        int participantCount = (int) stage.getSettings().get("size");

        Group group = new Group();
        group.setStageId(stage.getId());
        group.setNumber(1);
        String groupId = storage.insert("group", group);

        // Berger Table algorithm
        List<Integer> participants = new ArrayList<>();
        for (int i = 1; i <= participantCount; i++)
            participants.add(i);

        if (participantCount % 2 != 0) {
            participants.add(null); // Bye
            participantCount++;
        }

        int rounds = participantCount - 1;
        int matchesPerRound = participantCount / 2;

        for (int r = 0; r < rounds; r++) {
            Round round = new Round();
            round.setStageId(stage.getId());
            round.setGroupId(groupId);
            round.setNumber(r + 1);
            String roundId = storage.insert("round", round);

            for (int m = 0; m < matchesPerRound; m++) {
                Integer p1 = participants.get(m);
                Integer p2 = participants.get(participantCount - 1 - m);

                if (p1 == null || p2 == null)
                    continue; // Bye match (or create as needed)

                MatchParticipant mp1 = new MatchParticipant(String.valueOf(p1), p1); // ID and Seed/Position
                MatchParticipant mp2 = new MatchParticipant(String.valueOf(p2), p2);

                createMatch(stage.getId(), groupId, roundId, m + 1, mp1, mp2);
            }

            // Rotate participants (keep first fixed)
            participants.add(1, participants.remove(participants.size() - 1));
        }
    }
}
