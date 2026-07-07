package dev.vorstu.dto;

import dev.vorstu.entities.Role;

public class UserDto {
    private Long id;
    private String email;
    private Role role;
    private Long entityId;

    public UserDto() {}

    public UserDto(Long id, String email, Role role, Long entityId) {
        this.id = id;
        this.email = email;
        this.role = role;
        this.entityId = entityId;
    }

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public Long getEntityId() { return entityId; }
    public void setEntityId(Long entityId) { this.entityId = entityId; }
}