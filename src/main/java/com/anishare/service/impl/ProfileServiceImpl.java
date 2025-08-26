package com.anishare.service.impl;

import com.anishare.entity.User;
import com.anishare.exception.BusinessException;
import com.anishare.service.ProfileService;
import com.anishare.service.UserService;
import com.anishare.util.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
public class ProfileServiceImpl implements ProfileService {
    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public User findByUsername(String username) {
        return userService.findByUsername(username);

    }

    @Override
    public String updateProfile(String username, User user) {
        User existingUser = userService.findByUsername(username);
        if (existingUser != null) {
            user.setId(existingUser.getId());
            user.setPassword(existingUser.getPassword());
            userService.updateUser(user);
            return JwtUtils.generateJwt(user);

        } else {
            throw new BusinessException(-1, "用户不存在");
        }

    }

    @Override
    public User updatePassword(String username, String newPassword) {
        User existingUser = userService.findByUsername(username);
        if (existingUser != null) {
            existingUser.setPassword(passwordEncoder.encode(newPassword));
            userService.updateUser(existingUser);
            return existingUser;
        } else {
            throw new BusinessException(-1, "用户不存在");
        }
    }
}
