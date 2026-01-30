package superbracketsmanager.model;

public class Round {
    private int id;
    private int stageId;
    private int groupId;
    private int number;

    public Round() {
    }

    public Round(int id, int stageId, int groupId, int number) {
        this.id = id;
        this.stageId = stageId;
        this.groupId = groupId;
        this.number = number;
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

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }
}
