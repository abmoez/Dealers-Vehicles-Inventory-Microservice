package com.example.ms1.security.jwt;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.util.List;

@Component
public class JwtUtils {

    private final SecretKey key;

    public JwtUtils(JwtProperties props) {
        this.key = Keys.hmacShaKeyFor(props.getSecret().getBytes());
    }

    public Jws<Claims> parse(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token);
    }

    public String getUserId(Claims claims) {
        return claims.getSubject();
    }

    public String getTenantId(Claims claims) {
        return claims.get("tenant_id", String.class);
    }

    public List<String> getRoles(Claims claims) {
        return claims.get("roles", List.class);
    }
}