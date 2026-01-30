package superbracketsmanager;

import superbracketsmanager.core.BracketsManager;
import superbracketsmanager.model.Stage;
import superbracketsmanager.model.Type;
import superbracketsmanager.storage.InMemoryStorage;
import superbracketsmanager.storage.Storage;
import superbracketsmanager.model.Match;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Demo {
    public static void main(String[] args) {
        System.out.println("Initializing Brackets Manager...");
        Storage storage = new InMemoryStorage();
        BracketsManager manager = new BracketsManager(storage);

        System.out.println("Creating Single Elimination Stage (Size 8)...");
        Stage stage = new Stage();
        stage.setId("stage-1");
        stage.setName("My Tournament");
        stage.setType(Type.SINGLE_ELIMINATION);
        Map<String, Object> settings = new HashMap<>();
        settings.put("size", 8);
        stage.setSettings(settings);

        manager.create(stage);

        System.out.println("Checking created matches...");
        List<Match> matches = storage.select("match", Match.class);
        System.out.println("Total Matches: " + matches.size());

        // Size 8 SE = 7 matches (4 quarters, 2 semis, 1 final)
        if (matches.size() == 7) {
            System.out.println("SUCCESS: Correct number of matches created.");
        } else {
            System.err.println("FAILURE: Expected 7 matches, found " + matches.size());
        }

        matches.forEach(m -> {
            System.out.println("Match " + m.getId() + " [Embed: R" + m.getRoundId() + " M" + m.getNumber() + "]");
        });

        System.out.println("Done.");
    }
}
