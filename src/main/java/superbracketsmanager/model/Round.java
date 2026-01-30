package superbracketsmanager.model;

public class Round {
    private String id;
    private String stageId;
    private String groupId;
    private int number;

    public Round() {
    }

    public Round(String id, String stageId, String groupId, int number) {
        this.id = id;
        this.stageId = stageId;
        this.groupId = groupId;
        this.number = number;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getStageId() {
        return stageId;
    }

    public void setStageId(String stageId) {
        this.stageId = stageId;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }
}
