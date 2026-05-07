package frandz.todoapp.requests;

import frandz.todoapp.model.RoleType;
import lombok.Data;

@Data
public class ChangeRoleRequest {
    private RoleType role;
    private String email;
}
