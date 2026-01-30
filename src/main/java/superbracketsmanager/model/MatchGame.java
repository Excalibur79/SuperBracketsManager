package superbracketsmanager.model;

public class MatchGame {
    private int id;
    private int matchId;
    private int number;
    private MatchParticipant opponent1;
    private MatchParticipant opponent2;
    private Status status;

    public MatchGame() {
    }

    public MatchGame(int id, int matchId, int number, MatchParticipant opponent1, MatchParticipant opponent2,
            Status status) {
        this.id = id;
        this.matchId = matchId;
        this.number = number;
        this.opponent1 = opponent1;
        this.opponent2 = opponent2;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getMatchId() {
        return matchId;
    }

    public void setMatchId(int matchId) {
        this.matchId = matchId;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public MatchParticipant getOpponent1() {
        return opponent1;
    }

    public void setOpponent1(MatchParticipant opponent1) {
        this.opponent1 = opponent1;
    }

    public MatchParticipant getOpponent2() {
        return opponent2;
    }

    public void setOpponent2(MatchParticipant opponent2) {
        this.opponent2 = opponent2;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }
}
