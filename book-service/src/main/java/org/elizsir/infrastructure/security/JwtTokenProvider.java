package org.elizsir.infrastructure.security;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.UUID;

@Component
public class JwtTokenProvider {

    @Value("${JWT_SECRET}")
    private String secret;

    @Value("${JWT_ACCESS_TOKEN_EXPIRY}")
    private long accessTokenExpiry;

    public String generateAccessToken(UUID userId, String username, String role) {
        return generateToken(userId, username, role, accessTokenExpiry);
    }

    private String generateToken(UUID userId, String username, String role, long expiry) {
        try {
            Date now = new Date();
            Date expiryDate = new Date(now.getTime() + expiry);

            JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                    .subject(username)
                    .claim("userId", userId.toString())
                    .claim("role", role)
                    .issueTime(now)
                    .expirationTime(expiryDate)
                    .build();

            SignedJWT signedJWT = new SignedJWT(
                    new JWSHeader(JWSAlgorithm.HS256),
                    claimsSet
            );

            signedJWT.sign(new MACSigner(secret.getBytes()));
            return signedJWT.serialize();

        } catch (Exception e) {
            throw new RuntimeException("JWT generation error", e);
        }
    }

    public UUID getUserIdFromToken(String token) {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            return UUID.fromString(signedJWT.getJWTClaimsSet().getStringClaim("userId"));
        } catch (Exception e) {
            throw new RuntimeException("Invalid token", e);
        }
    }

    public String getUsernameFromToken(String token) {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            return signedJWT.getJWTClaimsSet().getSubject();
        } catch (Exception e) {
            throw new RuntimeException("Invalid token", e);
        }
    }

    public boolean validateToken(String token) {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            MACVerifier verifier = new MACVerifier(secret.getBytes());

            if (!signedJWT.verify(verifier)) return false;

            Date expiration = signedJWT.getJWTClaimsSet().getExpirationTime();
            return expiration != null && expiration.after(new Date());

        } catch (Exception e) {
            return false;
        }
    }
}