package com.veeresh.chatbox.chatbox.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import io.jsonwebtoken.security.Keys;


import javax.crypto.SecretKey;
import java.time.LocalDate;
import java.util.Date;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    //get signing key from secret
    public SecretKey getSigningKey(){
        byte[] keyBytes= Decoders.BASE64.decode(secret);
        return Keys.hmacShaKeyFor(keyBytes);
    }


    //generate the token from using key
    public String generateToken(String userId){
        Date currentDate= new Date();
        Date expirytime=new Date(currentDate.getTime()+expiration);

        return Jwts.builder()
                .subject(userId)
                .issuedAt(currentDate)
                .expiration(expirytime)
                .signWith(getSigningKey())
                .compact();
    }


    //fetch the user id from token
    public String extractUser(String token){

        Claims claims=Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return claims.getSubject();

    }

    //validate token
    public boolean validateToken(String token){

        try {
            extractUser(token);
            return true;
        }
        catch (Exception e){
            System.out.println(e.getMessage());
            return false;
        }
    }

}
