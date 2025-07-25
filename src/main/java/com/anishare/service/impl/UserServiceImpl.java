package com.anishare.service.impl;

import com.anishare.entity.User;
import com.anishare.repository.UserRepository;
import com.anishare.service.UserService;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class UserServiceImpl implements UserService {


    private final UserRepository repo;
    public UserServiceImpl(UserRepository repo) { this.repo = repo; }


    @Override
    public List<User> listAll() {
     return repo.findAll();
    }
}
