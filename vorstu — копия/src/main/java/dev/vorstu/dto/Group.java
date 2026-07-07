package dev.vorstu.dto;

public class Group {
    private Long id;
    private String name;
    private Long teacherId;

    public Group(String name, Long teacherId) {
        this.name = name;
        this.teacherId = teacherId;
    }
    public Group(Long id, String name, Long teacherId) {
        this(name, teacherId);
        this.id = id;
    }
    public Group(){
        this.name = "Не заполнено";
        this.teacherId = 0L;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
    }
}
