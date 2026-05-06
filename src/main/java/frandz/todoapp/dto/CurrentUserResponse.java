package frandz.todoapp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.List;


public class CurrentUserResponse {
    private Long id;
    private String email;
    private String username;
    private String avatar;
    private List<String> authorities;
    private Date createAt;
    private Date updateAt;
    private Boolean enabled;

    public CurrentUserResponse() {
    }

    public CurrentUserResponse(Long id, String email, String username,  List<String> roles, String avatar, Date createAt, Date updateAt, boolean enabled) {
        this.id = id;
        this.email = email;
        this.username = username;
        this.authorities = Collections.singletonList(roles.toString());
        this.avatar = avatar;
        this.createAt = createAt;
        this.updateAt = updateAt;
        this.enabled = enabled;
    }



    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getUsername() {
        return username;
    }

    public String getAvatar() {
        return avatar;
    }

    public List<String> getAuthorities() {
        return authorities;
    }

    public Date getCreateAt() {
        return createAt;
    }

    public Date getUpdateAt() {
        return updateAt;
    }

    public Boolean getEnabled() {
        return enabled;
    }
}
