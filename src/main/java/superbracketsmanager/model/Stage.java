package superbracketsmanager.model;

import java.util.Map;

public class Stage {
    private String id;
    private String tournamentId;
    private String name;
    private Type type;
    private Map<String, Object> settings;
    private int number;

    public Stage() {
    }

    public Stage(String id, String tournamentId, String name, Type type, Map<String, Object> settings, int number) {
        this.id = id;
        this.tournamentId = tournamentId;
        this.name = name;
        this.type = type;
        this.settings = settings;
        this.number = number;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTournamentId() {
        return tournamentId;
    }

    public void setTournamentId(String tournamentId) {
        this.tournamentId = tournamentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public Map<String, Object> getSettings() {
        return settings;
    }

    public void setSettings(Map<String, Object> settings) {
        this.settings = settings;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }
}
