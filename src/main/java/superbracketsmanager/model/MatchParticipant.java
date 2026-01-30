package superbracketsmanager.model;

public class MatchParticipant {
    private String id; // Can be null if TBD
    private Integer position;
    private Result result;
    private Integer score;
    private boolean forfeit;

    public MatchParticipant() {
    }

    public MatchParticipant(String id, Integer position) {
        this.id = id;
        this.position = position;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Integer getPosition() {
        return position;
    }

    public void setPosition(Integer position) {
        this.position = position;
    }

    public Result getResult() {
        return result;
    }

    public void setResult(Result result) {
        this.result = result;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public boolean isForfeit() {
        return forfeit;
    }

    public void setForfeit(boolean forfeit) {
        this.forfeit = forfeit;
    }
}
