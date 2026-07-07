package dev.vorstu.dto;

import dev.vorstu.entities.Role;

public class RegisterRequest {
    private String password;
    private Role role;
    private String fio;
    private String phoneNumber;
    private Long groupId;
    private String email;

    public RegisterRequest() {}

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public String getFio() { return fio; }
    public void setFio(String fio) { this.fio = fio; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public Long getGroupId() { return groupId; }
    public void setGroupId(Long groupId) { this.groupId = groupId; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}