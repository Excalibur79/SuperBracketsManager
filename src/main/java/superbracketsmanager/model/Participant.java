package superbracketsmanager.model;

public class Participant {
    private int id;
    private int tournamentId;
    private String name;

    public Participant() {
    }

    public Participant(int id, int tournamentId, String name) {
        this.id = id;
        this.tournamentId = tournamentId;
        this.name = name;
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
}
