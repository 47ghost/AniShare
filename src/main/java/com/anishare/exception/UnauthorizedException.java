package com.anishare.exception;

public class UnauthorizedException extends RuntimeException{
    public UnauthorizedException() { super("令牌无效或未登录"); }
    public UnauthorizedException(String msg) { super(msg); }
}
