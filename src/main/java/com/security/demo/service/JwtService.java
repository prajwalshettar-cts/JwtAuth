package com.security.demo.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.function.Function;

@Service
public class JwtService {
    @Value("${jwt.secretKey}")
    private String key;

    public String geterateToken(String username){
        return Jwts.builder().claims(new HashMap<>()).subject(username)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis()+1000 * 60 * 60 * 24))
                .signWith(getKey())
                .compact();

    }
    private Key getKey(){
//        byte[] keybytes= Decoders.BASE64.decode(key);
        return Keys.hmacShaKeyFor(key.getBytes(StandardCharsets.UTF_8));
    }


    public String getUsername(String token) {
        return extractClaim(token,Claims::getSubject);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        Claims claims = extractAllClaims(token);  // parse + verify token
        return claimsResolver.apply(claims);       // apply whatever function you passed
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith((SecretKey) getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean validate(String token, UserDetails user){
        String uname = getUsername(token);
        return user.getUsername().equals(uname) && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        Claims c = extractAllClaims(token);
        return c.getExpiration().before(new Date());
    }
}
