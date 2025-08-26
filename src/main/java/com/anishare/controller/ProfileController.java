package com.anishare.controller;


import com.anishare.dto.auth.LoginResponse;
import com.anishare.dto.auth.UpdatePasswordReq;
import com.anishare.dto.Result;
import com.anishare.entity.User;
import com.anishare.exception.BusinessException;
import com.anishare.service.ProfileService;
import com.anishare.util.JwtUtils;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;


@Slf4j
@RestController
public class ProfileController {


    @Autowired
    private ProfileService profileService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Operation(summary = "获取用户个人资料")
    @GetMapping("/profile")
    public Result<User> getProfile() {
        Authentication authentication= SecurityContextHolder.getContext().getAuthentication();
        Object principal = authentication.getPrincipal();
        User vistor = new User();
        if (principal instanceof org.springframework.security.core.userdetails.User userDetails) {
            vistor= profileService.findByUsername(userDetails.getUsername());
        }
        log.info("用户 {} 访问个人资料", vistor.getUsername());
        return Result.success(vistor);

    }


    @Operation(summary = "更新用户个人资料")
    @PutMapping("/profile")
    public Result<LoginResponse> updateProfile(@RequestBody User user) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Object principal = authentication.getPrincipal();
        if (principal instanceof org.springframework.security.core.userdetails.User userDetails) {
            String username = userDetails.getUsername();
            String token=profileService.updateProfile(username, user);
            LoginResponse loginResponse=new LoginResponse(user.getId(),user.getUsername(),token);
            log.info("用户 {} 更新个人资料", username);
            return Result.success(loginResponse);
        }
        else {
            log.error("更新个人资料失败，未找到用户信息");
            throw  new BusinessException(-1,"更新个人资料失败，未找到用户信息");
        }


    }

    @Operation(summary = "修改密码")
    @PutMapping("/profile/password")
    public Result<LoginResponse> updatePassword(@RequestBody UpdatePasswordReq req) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Object principal = authentication.getPrincipal();
        if (principal instanceof org.springframework.security.core.userdetails.User userDetails) {
            String username = userDetails.getUsername();
            // 核对原密码是否正确
            if (!passwordEncoder.matches(req.getOriginalPassword(),userDetails.getPassword())) {
                throw new BusinessException(-1, "原密码错误");
            }
            User visitor=profileService.updatePassword(username,req.getNewPassword());
            log.info("用户 {} 修改密码成功", username);
            String newToken = JwtUtils.generateJwt(visitor);
            LoginResponse rep=new LoginResponse(visitor.getId(),visitor.getUsername(),newToken);
            return Result.success(rep);
        } else {
            log.error("修改密码失败，未找到用户信息");
            throw new BusinessException(-1, "修改密码失败，未找到用户信息");
        }
    }

}
