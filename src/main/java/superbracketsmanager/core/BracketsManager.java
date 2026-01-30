package superbracketsmanager.core;

import superbracketsmanager.core.creator.*;
import superbracketsmanager.model.*;
import superbracketsmanager.storage.Storage;

import java.util.Map;

public class BracketsManager {

    private final Storage storage;

    public BracketsManager(Storage storage) {
        this.storage = storage;
    }

    public void create(Stage stage) {
        // Insert the stage first
        storage.insert("stage", stage);

        StageCreator creator = null;
        if (stage.getType() == Type.SINGLE_ELIMINATION) {
            creator = new SingleEliminationCreator(storage);
        } else if (stage.getType() == Type.DOUBLE_ELIMINATION) {
            creator = new DoubleEliminationCreator(storage);
        } else if (stage.getType() == Type.ROUND_ROBIN) {
            creator = new RoundRobinCreator(storage);
        }

        if (creator != null) {
            creator.create(stage);
        }
    }

    public void update(Match match, Map<String, Object> updateData) {
        storage.update("match", match.getId(), updateData);
        // Dispatch to StageUpdater
        // new StageUpdater(storage).update(match);
    }

    public Storage getStorage() {
        return storage;
    }
}
