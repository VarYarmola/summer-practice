package dev.vorstu.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "students")
public class StudentEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fio", nullable = false, length = 100)
    private String fio;

    @ManyToOne
    @JoinColumn(name = "group_id", nullable = false)
    private GroupEntity group;

    @Column(name = "group_id", insertable = false, updatable = false)
    private Long groupId;

    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    @Column(name = "email", nullable = false, length = 100)
    private String email;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public StudentEntity(Long id, String fio, GroupEntity group, String phoneNumber, String email) {
        this(fio, group, phoneNumber, email);
        this.id = id;
    }
    public StudentEntity(String fio, GroupEntity group, String phoneNumber, String email) {
        this.fio = fio;
        this.group = group;
        this.phoneNumber = phoneNumber;
        this.email = email;
    }
    public StudentEntity() {
        this.fio = "Не заполнено";
        this.group = null;
        this.phoneNumber = "Не заполнено";
        this.email = "Не заполнено";
    }

    public String getFio(){
        return fio;
    }
    public void setFio(String fio){
        this.fio = fio;
    }
    public GroupEntity getGroup(){
        return group;
    }
    public void setGroup(GroupEntity group) {
        this.group = group;
    }
    public Long getGroupId() {
        return groupId;
    }

    public void setGroupId(Long groupId) {
        this.groupId = groupId;
    }
    public String getPhoneNumber(){
        return phoneNumber;
    }
    public void setPhoneNumber(String phoneNumber){
        this.phoneNumber = phoneNumber;
    }
    public String getEmail(){
        return email;
    }
    public void setEmail(String email){
        this.email = email;
    }
}
