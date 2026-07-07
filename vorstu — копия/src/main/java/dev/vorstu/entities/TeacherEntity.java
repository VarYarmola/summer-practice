package dev.vorstu.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "teachers")
public class TeacherEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fio", nullable = false, length = 100)
    private String fio;

    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    @Column(name = "email", nullable = false, length = 100)
    private String email;

    public TeacherEntity(){
        this.fio = "Не заполнено";
        this.phoneNumber = "Не заполнено";
    }
    public TeacherEntity(String fio, String phoneNumber, String email) {
        this.fio = fio;
        this.phoneNumber = phoneNumber;
        this.email = email;
    }
    public TeacherEntity(Long id, String fio, String phoneNumber, String email) {
        this(fio, phoneNumber, email);
        this.id = id;
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public String getFio() {
        return fio;
    }
    public void setFio(String fio) {
        this.fio = fio;
    }
    public String getPhoneNumber() {
        return phoneNumber;
    }
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
}
