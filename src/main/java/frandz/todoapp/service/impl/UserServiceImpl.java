package frandz.todoapp.service.impl;

import frandz.todoapp.model.User;

import java.util.Optional;

public interface UserServiceImpl {
    Optional<User> getByEmail(String email);
}
