package com.workora.security;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenService {

    private final SecureRandom random = new SecureRandom();

    private final Map<String, Session> sessions =
            new ConcurrentHashMap<>();

    private record Session(Long userId, Instant expiry) {}

    public String generateToken(Long userId) {

        byte[] bytes = new byte[32];

        random.nextBytes(bytes);

        String token = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);

        sessions.put(
                token,
                new Session(
                        userId,
                        Instant.now().plusSeconds(3600)
                )
        );

        return token;
    }

    public Long validateToken(String token) {

        Session session = sessions.get(token);

        if (session == null) {
            return null;
        }

        if (session.expiry().isBefore(Instant.now())) {
            sessions.remove(token);
            return null;
        }

        return session.userId();
    }

    public void revokeToken(String token) {
        sessions.remove(token);
    }
        public void revokeUserTokens(Long userId) {

        sessions.entrySet().removeIf(
                entry -> entry.getValue()
                        .userId()
                        .equals(userId)
        );
    }
}