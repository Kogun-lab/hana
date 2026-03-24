package org.example.hanacloud.user.service;

import org.example.hanacloud.user.entity.User;

public interface UserService {

    String login(String username, String password);

    void register(String username, String password, String nickname);

    User getByUsername(String username);
}
