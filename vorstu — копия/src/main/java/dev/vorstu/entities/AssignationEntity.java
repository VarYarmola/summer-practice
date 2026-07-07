package dev.vorstu.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "assignations")
public class AssignationEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "group_id")
    private GroupEntity group;

    @Column(name = "group_id", insertable = false, updatable = false)
    private Long groupId;

    @ManyToOne
    @JoinColumn(name = "teacher_id")
    private TeacherEntity teacher;

    @Column(name = "teacher_id", insertable = false, updatable = false)
    private Long teacherId;

    public AssignationEntity(GroupEntity group, TeacherEntity teacher) {
        this.group = group;
        this.teacher = teacher;
    }
    public AssignationEntity(Long id, GroupEntity group, TeacherEntity teacher) {
        this(group, teacher);
        this.id = id;
    }
    public AssignationEntity() {}
}
