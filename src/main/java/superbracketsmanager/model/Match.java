package superbracketsmanager.model;

public class Match {
    private int id;
    private int stageId;
    private int groupId;
    private int roundId;
    private int number;
    private Status status;
    private MatchParticipant opponent1;
    private MatchParticipant opponent2;
    private int childCount;

    public Match() {
    }

    public Match(int id, int stageId, int groupId, int roundId, int number, Status status, MatchParticipant opponent1,
            MatchParticipant opponent2) {
        this.id = id;
        this.stageId = stageId;
        this.groupId = groupId;
        this.roundId = roundId;
        this.number = number;
        this.status = status;
        this.opponent1 = opponent1;
        this.opponent2 = opponent2;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getStageId() {
        return stageId;
    }

    public void setStageId(int stageId) {
        this.stageId = stageId;
    }

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public int getRoundId() {
        return roundId;
    }

    public void setRoundId(int roundId) {
        this.roundId = roundId;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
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

    public int getChildCount() {
        return childCount;
    }

    public void setChildCount(int childCount) {
        this.childCount = childCount;
    }
}
