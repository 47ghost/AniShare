package com.anishare.service;

import com.anishare.entity.User;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public interface UserService {
    List<User> listAll();

    User findByUsername(String username);

    void updateUser(User user);
}
