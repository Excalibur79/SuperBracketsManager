package superbracketsmanager.model;

public class Group {
    private String id;
    private String stageId;
    private int number;

    public Group() {
    }

    public Group(String id, String stageId, int number) {
        this.id = id;
        this.stageId = stageId;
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

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }
}
