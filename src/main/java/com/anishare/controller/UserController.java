package com.anishare.controller;



import com.anishare.config.NoAuth;
import com.anishare.entity.Result;
import com.anishare.entity.User;
import com.anishare.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {




    private final UserService userService;
    public UserController(UserService userService) { this.userService = userService; }


/**
 * NoAuth注解测试


    @Operation(summary = "使用id查询用户")
    @GetMapping("/{id}")
    @NoAuth
    public Result<User> getById(Long id) {
        User user = new User();

        return Result.success(user);
    }
    */

    @Operation(summary = "查询所有用户")
    @GetMapping
    public Result<List<User>> list() {
        return Result.success(userService.listAll());
    }







}
