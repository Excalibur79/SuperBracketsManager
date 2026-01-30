package superbracketsmanager.model;

import java.util.Map;

public class Stage {
    private int id;
    private int tournamentId;
    private String name;
    private Type type;
    private Map<String, Object> settings;
    private int number;

    public Stage() {
    }

    public Stage(int id, int tournamentId, String name, Type type, Map<String, Object> settings, int number) {
        this.id = id;
        this.tournamentId = tournamentId;
        this.name = name;
        this.type = type;
        this.settings = settings;
        this.number = number;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getTournamentId() {
        return tournamentId;
    }

    public void setTournamentId(int tournamentId) {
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
