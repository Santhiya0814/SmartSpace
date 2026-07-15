package com.smartspace.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SecurityException;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Provides JWT token generation, validation, and claim extraction.
 *
 * <p>This component uses the JJWT 0.12.x library with HMAC-SHA256 signing.
 * The secret key, expiration duration, and issuer are configured via
 * {@code application.yml} under the {@code app.jwt.*} namespace.</p>
 *
 * <h3>Token structure</h3>
 * <ul>
 *   <li><strong>subject</strong> – the user ID</li>
 *   <li><strong>email</strong> – custom claim</li>
 *   <li><strong>role</strong> – custom claim (e.g. USER, ADMIN)</li>
 * </ul>
 *
 * @author SmartSpace AI Team
 * @since 1.0
 */
@Slf4j
@Component
public class JwtTokenProvider {

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.expiration-ms}")
    private long jwtExpirationMs;

    @Value("${app.jwt.issuer}")
    private String jwtIssuer;

    /** HMAC-SHA key derived from the configured secret string. */
    private SecretKey secretKey;

    /**
     * Initialises the {@link SecretKey} from the configured secret string.
     * Called automatically by Spring after dependency injection is complete.
     */
    @PostConstruct
    public void init() {
        this.secretKey = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        log.info("JWT token provider initialised – issuer: {}", jwtIssuer);
    }

    // ------------------------------------------------------------------ //
    //  Token generation
    // ------------------------------------------------------------------ //

    /**
     * Generates a signed JWT for the given user.
     *
     * @param userId the unique user identifier (becomes the token subject)
     * @param email  the user's email address
     * @param role   the user's role (e.g. {@code USER}, {@code ADMIN})
     * @return a compact, URL-safe JWT string
     */
    public String generateToken(String userId, String email, String role) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

        String token = Jwts.builder()
                .subject(userId)
                .claim("email", email)
                .claim("role", role)
                .issuer(jwtIssuer)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();

        log.debug("Generated JWT for userId={} role={} expires={}", userId, role, expiryDate);
        return token;
    }

    // ------------------------------------------------------------------ //
    //  Claim extraction
    // ------------------------------------------------------------------ //

    /**
     * Extracts the user ID (subject) from a valid JWT.
     *
     * @param token the JWT string
     * @return the user ID stored as the token subject
     */
    public String getUserIdFromToken(String token) {
        return parseClaims(token).getSubject();
    }

    /**
     * Extracts the user's email from a valid JWT.
     *
     * @param token the JWT string
     * @return the email stored as a custom claim
     */
    public String getEmailFromToken(String token) {
        return parseClaims(token).get("email", String.class);
    }

    /**
     * Extracts the user's role from a valid JWT.
     *
     * @param token the JWT string
     * @return the role stored as a custom claim (e.g. {@code USER}, {@code ADMIN})
     */
    public String getRoleFromToken(String token) {
        return parseClaims(token).get("role", String.class);
    }

    // ------------------------------------------------------------------ //
    //  Validation
    // ------------------------------------------------------------------ //

    /**
     * Validates the given JWT token.
     *
     * <p>Checks the signature, expiration, format, and general structural
     * integrity. Any failure is logged at {@code WARN} level and results
     * in a {@code false} return value – no exception is propagated.</p>
     *
     * @param token the JWT string to validate
     * @return {@code true} if the token is valid, {@code false} otherwise
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (SecurityException e) {
            log.warn("Invalid JWT signature: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.warn("Malformed JWT token: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            log.warn("Expired JWT token: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.warn("Unsupported JWT token: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.warn("JWT claims string is empty: {}", e.getMessage());
        }
        return false;
    }

    // ------------------------------------------------------------------ //
    //  Internal helpers
    // ------------------------------------------------------------------ //

    /**
     * Parses and returns the claims payload from a signed JWT.
     *
     * @param token the JWT string
     * @return the extracted {@link Claims}
     */
    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
