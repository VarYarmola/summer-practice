package dev.vorstu.dto;

public class Student {

    private Long id;
    private String fio;
    private Long groupId;
    private String phoneNumber;
    private String email;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Student(Long id, String fio, Long groupId, String phoneNumber, String email) {
        this(fio, groupId, phoneNumber, email);
        this.id = id;
    }
    public Student(String fio, Long groupId, String phoneNumber, String email) {
        this.fio = fio;
        this.groupId = groupId;
        this.phoneNumber = phoneNumber;
        this.email = email;
    }
    public Student() {
        this.fio = "Не заполнено";
        this.groupId = 0L;
        this.phoneNumber = "Не заполнено";
        this.email = "Не заполнено";
    }
    public String getFio(){
        return fio;
    }
    public void setFio(String fio){
        this.fio = fio;
    }
    public Long getGroupId(){
        return groupId;
    }
    public void setGroupId(Long groupId){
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
