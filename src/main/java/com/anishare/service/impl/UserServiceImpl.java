package com.anishare.service.impl;

import com.anishare.entity.User;
import com.anishare.exception.BusinessException;
import com.anishare.repository.UserRepository;
import com.anishare.service.UserService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


@Service
public class UserServiceImpl implements UserService {


    private final UserRepository repo;
    public UserServiceImpl(UserRepository repo) { this.repo = repo; }


    @Override
    public List<User> listAll() {
     return repo.findAll();
    }

    @Override
    public User findByUsername(String username) {
        Optional<User> optionalUser = repo.findByUsername(username);
        if (optionalUser.isPresent()) {
            return optionalUser.get();
        } else {
            throw new BusinessException(-1, "未找到用户" + username);
        }
    }


    @Override
    public void updateUser(User user) {
        if (user.getId() == null) {
            throw new BusinessException(-1, "用户ID不能为空");
        }
        try {
            repo.save(user);
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            throw new BusinessException(-1, "当前用户名已存在");
        }
    }
}
