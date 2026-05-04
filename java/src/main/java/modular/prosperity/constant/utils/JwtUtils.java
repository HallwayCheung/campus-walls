// java
package modular.prosperity.constant.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 工具类，负责 Token 的生成、验证和解析
 */
@Component
public class JwtUtils {

    // 从 application.yml 配置文件中注入密钥
    @Value("${jwt.secret}")
    private String secret;

    // 从 application.yml 配置文件中注入过期时间
    @Value("${jwt.expiration}")
    private Long expiration;

    private byte[] getSigningKeyBytes() {
        return secret.getBytes();
    }

    // ============================= Token 生成 (盖章) =============================

    public String generateToken(Long userId) {
        Map<String, Object> claims = new HashMap<>();
        return createToken(claims, String.valueOf(userId));
    }

    private String createToken(Map<String, Object> claims, String subject) {
        Date now = new Date();
        Date expirationDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(now)
                .setExpiration(expirationDate)
                .signWith(SignatureAlgorithm.HS256, getSigningKeyBytes())
                .compact();
    }

    // ============================= Token 验证和解析 (验章) =============================

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .setSigningKey(getSigningKeyBytes())
                .parseClaimsJws(token)
                .getBody();
    }

    public Long getUserIdFromToken(String token) {
        String subject = extractAllClaims(token).getSubject();
        return Long.parseLong(subject);
    }

    private Boolean isTokenExpired(String token) {
        return extractAllClaims(token).getExpiration().before(new Date());
    }

    public Boolean validateToken(String token) {
        try {
            extractAllClaims(token);
            return !isTokenExpired(token);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 获取 token 剩余有效时间（秒）
     */
    public long getRemainingExpiration(String token) {
        try {
            Date expiration = extractAllClaims(token).getExpiration();
            long remaining = expiration.getTime() - System.currentTimeMillis();
            return Math.max(0, remaining / 1000);
        } catch (Exception e) {
            return 0;
        }
    }
}
