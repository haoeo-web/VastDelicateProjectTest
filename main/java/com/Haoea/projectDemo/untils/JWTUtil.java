package com.Haoea.projectDemo.untils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.Claim;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class JWTUtil {
    private static final String KEY = "Haoea";


    public static String genJWT(Map<String,Object> claims) {
        String token = JWT.create()
                .withClaim("user", claims)//添加载荷
                .withExpiresAt(new Date(System.currentTimeMillis() + 1000 * 60*60*12))

                .sign(Algorithm.HMAC256(KEY));//指定密钥
        return token;
    }

    public static Map<String,Object> parseToken(String token) {
        JWTVerifier verifier = JWT.require(Algorithm.HMAC256(KEY))
                .build();
        DecodedJWT decodedJWT = verifier.verify(token);
        Map<String, Claim> claims = decodedJWT.getClaims();
        Map<String, Object> user = claims.get("user").asMap();
        return user;
    }
}
