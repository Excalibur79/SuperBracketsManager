package superbracketsmanager.model;

public class Participant {
    private String id;
    private String tournamentId;
    private String name;

    public Participant() {
    }

    public Participant(String id, String tournamentId, String name) {
        this.id = id;
        this.tournamentId = tournamentId;
        this.name = name;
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
}
