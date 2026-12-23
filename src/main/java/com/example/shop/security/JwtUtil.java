package com.example.shop.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;
import java.time.Instant;

@Component
public class JwtUtil {
    private final SecretKey key;
    private final long expirationMs;
    private final long refreshWindowMs;
    private static final String ISSUER="lab4-shop";
    public JwtUtil(@Value("${app.jwt.secret:}") String secret,
                   @Value("${app.jwt.expiration-ms:86400000}") long expirationMs,
                   @Value("${app.jwt.refresh-window-ms:600000}") long refreshWindowMs) {
        // Un secret aléatoire par démarrage si non configuré : aucun secret statique publié.
        key=secret.isBlank()?Keys.secretKeyFor(SignatureAlgorithm.HS256):Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        if(expirationMs<1000 || refreshWindowMs<0)throw new IllegalArgumentException("Durées JWT invalides");
        this.expirationMs=expirationMs;this.refreshWindowMs=refreshWindowMs;
    }
    public String generateToken(String username,String role){
        Instant now=Instant.now();
        return Jwts.builder().setIssuer(ISSUER).setId(UUID.randomUUID().toString()).setSubject(username)
            .claim("role",role).setIssuedAt(Date.from(now)).setExpiration(Date.from(now.plusMillis(expirationMs)))
            .signWith(key,SignatureAlgorithm.HS256).compact();
    }
    public Claims claims(String token){
        Jws<Claims> jws=Jwts.parserBuilder().requireIssuer(ISSUER).setSigningKey(key).build().parseClaimsJws(token);
        if(!"HS256".equals(jws.getHeader().getAlgorithm()) || jws.getBody().getSubject()==null
            || jws.getBody().getExpiration()==null)throw new JwtException("Jeton non conforme");
        return jws.getBody();
    }
    public boolean validateToken(String token){
        try{claims(token);return true;}catch(JwtException|IllegalArgumentException e){return false;}
    }
    public String extractUsername(String token){return claims(token).getSubject();}
    public boolean canRefresh(String token){
        long remaining=claims(token).getExpiration().getTime()-System.currentTimeMillis();
        return remaining>0 && remaining<=refreshWindowMs;
    }
    public long expiresInSeconds(){return expirationMs/1000;}
}
