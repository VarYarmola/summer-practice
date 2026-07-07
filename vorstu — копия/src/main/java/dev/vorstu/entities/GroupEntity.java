package dev.vorstu.entities;

import jakarta.persistence.*;
import java.util.Optional;

@Entity
@Table(name = "groups")
public class GroupEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name")
    private String name;

    @ManyToOne
    @JoinColumn(name = "teacher_id")
    private TeacherEntity teacher;

    @Column(name = "teacher_id", insertable = false, updatable = false)
    private Long teacherId;

    public GroupEntity(String name, TeacherEntity teacher) {
        this.name = name;
        this.teacher = teacher;
    }
    public GroupEntity(Long id, String name, TeacherEntity teacher) {
        this(name, teacher);
        this.id = id;
    }
    public GroupEntity(){
        this.name = "Не заполнено";
        this.teacher = null;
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

    public TeacherEntity getTeacher() {
        return teacher;
    }

    public void setTeacher(TeacherEntity teacherId) {
        this.teacher = teacherId;
    }
}
