package com.financeflow.config;

import com.financeflow.model.User;
import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Very small in-memory token store. Good enough for a test target app. */
@Component
public class AuthStore {
    private final Map<String, Long> tokens = new ConcurrentHashMap<>();

    public String issue(User user) {
        String token = UUID.randomUUID().toString();
        tokens.put(token, user.getId());
        return token;
    }

    public Long userIdFor(String header) {
        if (header == null || !header.startsWith("Bearer ")) return null;
        return tokens.get(header.substring(7));
    }
}
