package com.anishare.controller;



import com.anishare.dto.Result;
import com.anishare.entity.User;
import com.anishare.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import java.util.List;


@Slf4j
@RestController
@RequestMapping("/users")
public class UserController {




    private final UserService userService;
    public UserController(UserService userService) { this.userService = userService; }


/**
 * NoAutoApi注解测试


    @Operation(summary = "使用id查询用户")
    @GetMapping("/{id}")
    @NoAutoApi
    public Result<User> getById(Long id) {
        User user = new User();

        return Result.success(user);
    }
    */

    @Operation(summary = "查询所有用户")
    //@Tag(name="这是一个注解",description = "描述")

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public Result<List<User>> list() {
        log.info("查询所有用户");
        return Result.success(userService.listAll());
    }







}
