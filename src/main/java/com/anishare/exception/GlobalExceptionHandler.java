package com.anishare.exception;

import com.anishare.entity.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;


@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {



    /**
     * 处理自定义业务异常，返回 200 但 code>0
     */
    @ExceptionHandler(BusinessException.class)
    @ResponseBody
    public ResponseEntity<Result<Void>> handleBusiness(BusinessException ex) {
        log.warn("业务异常: {} - {}", ex.getClass().getSimpleName(), ex.getMessage());
        return ResponseEntity
                .ok(Result.error(ex.getCode(), ex.getMessage()));
    }

    /**
     * 处理未认证/未授权异常，返回 401
     */
    @ExceptionHandler(UnauthorizedException.class)
    @ResponseBody
    public ResponseEntity<Result<Void>> handleUnauthorized(UnauthorizedException ex) {
        log.warn("认证异常: {} - {}", ex.getClass().getSimpleName(), ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Result.error(401, ex.getMessage()));
    }

    /**
     * 处理所有其他异常，返回 500
     */
    @ExceptionHandler(Exception.class)
    @ResponseBody
    public ResponseEntity<Result<Void>> handleAll(Exception ex) {
        log.error("其它异常: {} - {}", ex.getClass().getSimpleName(), ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Result.error(-1, ex.getMessage()));
    }

    @ExceptionHandler({ AccessDeniedException.class, AuthorizationDeniedException.class })
    public ResponseEntity<Result<Void>> handleAccessDenied(RuntimeException ex) {
        log.warn("访问权限不足: {}", ex.getMessage());
        Result<Void> result = Result.error(401, "您的权限不足，无法查看此网页");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(result);
    }

}
