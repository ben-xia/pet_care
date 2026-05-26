package com.petcare.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
  private final Key key;
  private final long adminExpireMinutes;
  private final long mpExpireMinutes;

  public JwtService(
      @Value("${app.jwt.secret}") String secret,
      @Value("${app.jwt.admin-expire-minutes}") long adminExpireMinutes,
      @Value("${app.jwt.mp-expire-minutes}") long mpExpireMinutes) {
    this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    this.adminExpireMinutes = adminExpireMinutes;
    this.mpExpireMinutes = mpExpireMinutes;
  }

  public String createAdminToken(Long id, String username, List<String> permissions) {
    return createToken(id, username, "ADMIN", permissions, adminExpireMinutes);
  }

  public String createMpToken(Long id, String openid) {
    return createToken(id, openid, "MP", java.util.Collections.<String>emptyList(), mpExpireMinutes);
  }

  private String createToken(Long id, String username, String type, List<String> permissions, long expireMinutes) {
    Instant now = Instant.now();
    return Jwts.builder()
        .setSubject(String.valueOf(id))
        .claim("username", username)
        .claim("type", type)
        .claim("permissions", permissions)
        .setIssuedAt(Date.from(now))
        .setExpiration(Date.from(now.plusSeconds(expireMinutes * 60)))
        .signWith(key, SignatureAlgorithm.HS256)
        .compact();
  }

  public Claims parse(String token) {
    return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody();
  }
}
