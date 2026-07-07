package dev.vorstu.dto;

import com.opencsv.bean.CsvBindByName;

public class RegistrationCsvRow {

    @CsvBindByName(column = "fio")
    private String fio;

    @CsvBindByName(column = "role")
    private String role;

    @CsvBindByName(column = "email")
    private String email;

    @CsvBindByName(column = "groupName")
    private String groupName;

    @CsvBindByName(column = "phoneNumber")
    private String phoneNumber;  // ← НОВОЕ ПОЛЕ

    // ------------------- Конструкторы -------------------
    public RegistrationCsvRow() {}

    public RegistrationCsvRow(String fio, String role, String email, String groupName, String phoneNumber) {
        this.fio = fio;
        this.role = role;
        this.email = email;
        this.groupName = groupName;
        this.phoneNumber = phoneNumber;
    }

    // ------------------- Геттеры и сеттеры -------------------
    public String getFio() { return fio; }
    public void setFio(String fio) { this.fio = fio; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
}