package superbracketsmanager.model;

public class Group {
    private int id;
    private int stageId;
    private int number;

    public Group() {
    }

    public Group(int id, int stageId, int number) {
        this.id = id;
        this.stageId = stageId;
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

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }
}
