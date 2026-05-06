package frandz.todoapp.dto;

import lombok.Data;

import java.util.Date;


@Data
public class UserResponse {
    private Long id;
    private String username;
    private String email;
    private String avatar;
    private boolean enabled;
    private Date createdAt;
    private Date updatedAt;

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getAvatar() {
        return avatar;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }
}
