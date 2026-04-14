package com.example.lab6.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.Map;

@Service
public class JwtService {

    // Tạo chữ ký số (Bí mật) để khóa token
    private Key getSigningKey() {
        String secret = "0123456789.0123456789.0123456789"; // Chuỗi secret phải dài ít nhất 32 ký tự
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    // Hàm tạo Token khi user đăng nhập thành công
    public String create(UserDetails user, int expirySeconds) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .setClaims(Map.of("name", "Poly"))
                .setSubject(user.getUsername())
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(now + 1000L * expirySeconds))
                .signWith(this.getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // Hàm bóc tách nội dung từ Token
    public Claims getBody(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(this.getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // Hàm kiểm tra xem Token còn hạn sử dụng không
    public boolean validate(Claims claims) {
        return claims.getExpiration().after(new Date());
    }
}