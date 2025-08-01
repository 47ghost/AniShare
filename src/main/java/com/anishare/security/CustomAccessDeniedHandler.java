package com.anishare.security;

import com.anishare.entity.Result;
import com.anishare.exception.UnauthorizedException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;


@Slf4j
public class CustomAccessDeniedHandler implements AccessDeniedHandler {

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException) throws IOException {
 /*       response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        Result<Void> result = Result.error(401, "您的权限不足，无法查看此网页");
        log.warn("访问权限不足: {} - {}", request.getRequestURI(), accessDeniedException.getMessage());
        response.getWriter().write(new ObjectMapper().writeValueAsString(result));*/
        throw new UnauthorizedException("您的权限不足，无法查看此网页");
    }
}
