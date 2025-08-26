package com.anishare.controller;


import com.anishare.dto.auth.LoginRequest;
import com.anishare.dto.auth.LoginResponse;
import com.anishare.dto.auth.RegisterRequest;
import com.anishare.dto.Result;
import com.anishare.entity.User;
import com.anishare.exception.BusinessException;
import com.anishare.exception.UnauthorizedException;
import com.anishare.repository.UserRepository;
import com.anishare.util.JwtUtils;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static com.anishare.dto.Result.success;

@RestController
@Slf4j
public class AuthController {
    private static final String VALID_ACTIVATION_CODE = "47ghost";

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;


    @Operation(summary = "用户登录接口")
    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest loginRequest)  {
        // 这里可以添加实际的认证逻辑
        // 例如使用 authenticationManager.authenticate() 方法进行认证
        // 如果认证成功，生成 JWT 并返回
        try {
            User  loginUser = userRepository.findByUsername(loginRequest.getUsername())
                    .orElseThrow(() -> new UnauthorizedException("用户不存在"));
            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword());
            //内部包含UserDetailsService.loadUserByUsername(username)
            Authentication auth= authenticationManager.authenticate(authToken);


            String token= JwtUtils.generateJwt(loginUser);
            LoginResponse loginResponse = new LoginResponse(loginUser.getId(), loginUser.getUsername(), token);
            log.info("用户 {} 登录成功", loginRequest.getUsername());
            return Result.success(loginResponse);
        }catch (org.springframework.security.authentication.BadCredentialsException e){
            log.warn("登录失败: {}", e.getMessage());
            throw new UnauthorizedException("密码错误");
        } catch (UnauthorizedException e) {
            log.warn("登录失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("登录失败: {}", e.getMessage());
            throw e;
        }

    }

    @Operation(summary = "用户注册接口")
    @PostMapping("/register")
    public Result<Void> register(@RequestBody RegisterRequest registerRequest){
        // 检查用户名是否已存在
        if (userRepository.findByUsername(registerRequest.getUsername()).isPresent()) {
            throw new BusinessException(-1,"用户名已存在");
        }

        // 检查激活码是否正确
        if (!VALID_ACTIVATION_CODE.equals(registerRequest.getActivationCode())) {
            throw new BusinessException(-1,"激活码错误");
        }

        // 创建新用户
        User newUser = new User();
        newUser.setUsername(registerRequest.getUsername());
        newUser.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        newUser.setRole("ROLE_USER"); // 默认角色为普通用户

        userRepository.save(newUser);
        log.info("用户 {} 注册成功", registerRequest.getUsername());
        return Result.success();
    }
}
