package dev.vorstu.dto;

public class Teacher {
    private Long id;
    private String fio;
    private String phoneNumber;
    private String email;

    public Teacher(){
        this.fio = "Не заполнено";
        this.phoneNumber = "Не заполнено";
        this.email = "Не заполнено";
    }
    public Teacher(String fio, String phoneNumber, String email) {
        this.fio = fio;
        this.phoneNumber = phoneNumber;
        this.email = email;
    }
    public Teacher(Long id, String fio, String phoneNumber, String email) {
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
