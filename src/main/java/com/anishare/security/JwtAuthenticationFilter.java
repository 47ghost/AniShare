package com.anishare.security;


import com.anishare.entity.Result;
import com.anishare.exception.UnauthorizedException;
import com.anishare.util.JwtUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;


@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private CustomUserDetailsService userDetailsService;


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String token = request.getHeader("Authorization");
        log.info("收到请求: {} {}", request.getMethod(), request.getRequestURI());

        if(token != null && !token.isEmpty()){
            try {
                Claims claims = JwtUtils.parseJWT(token);
                String username = claims.get("username", String.class);
                log.info("JWT解析成功，用户名: {}", username);

                if (SecurityContextHolder.getContext().getAuthentication() == null) {
                    UserDetails user = userDetailsService.loadUserByUsername(username);
                    log.info("加载用户信息: {}-{}", user.getAuthorities(),user.getUsername());
                    UsernamePasswordAuthenticationToken auth =
                            new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            } catch (JwtException e)
            {
                log.warn("JWT解析失败: {}", e.getMessage());
               // throw new UnauthorizedException();
                // 不抛异常，直接让 Security 处理
               response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
               response.setContentType("application/json;charset=UTF-8");
               Result<Void> result = Result.error(401, "令牌解析错误");
               response.getWriter().write(new ObjectMapper().writeValueAsString(result));
                return;
            }catch (UsernameNotFoundException e) {
                log.warn("用户未找到: {}", e.getMessage());
                // 不抛异常，直接让 Security 处理
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                Result<Void> result = Result.error(401, "用户未找到");
                response.getWriter().write(new ObjectMapper().writeValueAsString(result));
                return;
            }
        } else {
            log.info("请求{} 无Authorization头，直接放行", request.getRequestURI());
        }
        filterChain.doFilter(request, response);
    }



}
