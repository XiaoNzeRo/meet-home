package com.jxufe.nzy.lease.common.utils;

import com.jxufe.nzy.lease.common.exception.LeaseException;
import com.jxufe.nzy.lease.common.result.ResultCodeEnum;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtUtil {

    private static final long tokenExpiration = 1L * 30 * 24 * 60 * 60 * 1000;

    private final SecretKey secretKey;

    public JwtUtil(@Value("${JWT_SIGNING_KEY}") String signingKey) {
        this.secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(signingKey));
    }

    // 创建一个 token
    public String createToken(Long id, String username) {
        String token = Jwts.builder()
                .expiration(new Date(System.currentTimeMillis() + tokenExpiration))
                .claim("id", id)
                .claim("username", username)
                .subject("User Login")
                .signWith(secretKey)
                .compact();

        return token;
    }

    // 解析（验证）一个 token
    public Jws<Claims> parseToken(String token) {
        if (token == null) {    // 未登录
            throw new LeaseException(ResultCodeEnum.ADMIN_LOGIN_AUTH);
        }

        try {
            JwtParser jwtParser = Jwts.parser().verifyWith(secretKey).build();
            Jws<Claims> claimsJws = jwtParser.parseSignedClaims(token);

            return claimsJws;
        } catch (ExpiredJwtException e) {   // token 已过期
            throw new LeaseException(ResultCodeEnum.TOKEN_EXPIRED);
        } catch (JwtException e) {
            throw new LeaseException(ResultCodeEnum.TOKEN_INVALID);
        }
    }
}
