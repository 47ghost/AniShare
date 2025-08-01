package com.anishare.util;

import com.anishare.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Date;
import java.util.Map;

public class JwtUtils {
    private static String signKey = "NDdnaG9zdA=="; // 签名密钥
    private static Long expire= 14 * 24 * 60 * 60 * 1000L; // 过期时间，单位毫秒,14天


    public static String generateJwt(User user){
        return Jwts.builder()
                .claim("id", user.getId())
                .claim("username", user.getUsername())
                .claim("role", user.getRole())
                .setExpiration(new Date(System.currentTimeMillis() + expire))
                .signWith(SignatureAlgorithm.HS256, signKey)
                .compact();

    }

    public static Claims parseJWT(String jwt){

        return Jwts.parser()
                .setSigningKey(signKey)
                .parseClaimsJws(jwt)
                .getBody();
    }

}
