package dev.vorstu.dto;

public class Assignation {
    private Long id;
    private Long groupId;
    private Long teacherId;

    public Assignation(Long groupId, Long teacherId) {
        this.groupId = groupId;
        this.teacherId = teacherId;
    }
    public Assignation(Long id, Long groupId, Long teacherId) {
        this(groupId, teacherId);
        this.id = id;
    }
    public Assignation() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getGroupId() {
        return groupId;
    }

    public void setGroupId(Long groupId) {
        this.groupId = groupId;
    }

    public Long getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
    }
}
