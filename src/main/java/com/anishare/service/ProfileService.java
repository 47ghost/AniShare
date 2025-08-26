package com.anishare.service;

import com.anishare.entity.User;

public interface ProfileService {
    User findByUsername(String username);

    String updateProfile(String username, User user);

    User updatePassword(String username, String newPassword);
}
