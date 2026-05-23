/*
 * Copyright (C) 2026 GenoPasto AI
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package br.com.genopastoai.backend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

@Component
public class JwtTokenProvider {

    private final Key signingKey;
    private final String issuer;
    private final long expirationMs;

    public JwtTokenProvider(
        @Value("${security.jwt.secret}") String secret,
        @Value("${security.jwt.issuer}") String issuer,
        @Value("${security.jwt.expiration-ms}") long expirationMs
    ) {
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.issuer = issuer;
        this.expirationMs = expirationMs;
    }

    public String createToken(String username, Long produtorId, Collection<String> roles) {
        String joinedRoles = roles.stream()
            .map(this::normalizeRole)
            .collect(Collectors.joining(","));
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);
        return Jwts.builder()
            .setSubject(username)
            .setIssuer(issuer)
            .setIssuedAt(now)
            .setExpiration(expiry)
            .claim("roles", joinedRoles)
            .claim("produtor_id", produtorId)
            .signWith(signingKey, SignatureAlgorithm.HS256)
            .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(signingKey).build().parseClaimsJws(token);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    public Authentication getAuthentication(String token) {
        Claims claims = parseClaims(token);
        String username = claims.getSubject();
        Long produtorId = extractProdutorId(claims);
        Collection<SimpleGrantedAuthority> authorities = extractRoles(claims).stream()
            .map(role -> new SimpleGrantedAuthority(normalizeRole(role)))
            .collect(Collectors.toList());
        UserPrincipal principal = new UserPrincipal(username, produtorId, authorities);
        return new UsernamePasswordAuthenticationToken(principal, token, authorities);
    }

    private Claims parseClaims(String token) {
        Jws<Claims> parsed = Jwts.parserBuilder().setSigningKey(signingKey).build().parseClaimsJws(token);
        return parsed.getBody();
    }

    private Long extractProdutorId(Claims claims) {
        Object produtorClaim = claims.get("produtor_id");
        if (produtorClaim == null) {
            produtorClaim = claims.get("produtorId");
        }
        if (produtorClaim instanceof Number number) {
            return number.longValue();
        }
        if (produtorClaim instanceof String value && !value.isBlank()) {
            return Long.valueOf(value);
        }
        return null;
    }

    private List<String> extractRoles(Claims claims) {
        Object rolesClaim = claims.get("roles");
        if (rolesClaim instanceof String roles) {
            return Arrays.stream(roles.split(","))
                .filter(role -> !role.isBlank())
                .toList();
        }
        if (rolesClaim instanceof Collection<?> roles) {
            return roles.stream()
                .filter(Objects::nonNull)
                .map(Object::toString)
                .filter(role -> !role.isBlank())
                .toList();
        }
        return List.of();
    }

    private String normalizeRole(String role) {
        String normalized = role.trim().toUpperCase(Locale.ROOT);
        return normalized.startsWith("ROLE_") ? normalized : "ROLE_" + normalized;
    }
}
