package org.example.gmall.service;

import org.example.gmall.entity.User;

public interface UserService {

    String login(String username, String password);

    void register(String username, String password, String nickname);

    User getByUsername(String username);
}
