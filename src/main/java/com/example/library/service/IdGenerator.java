package com.example.library.service;

import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class IdGenerator {
    public String generateId(String prefix) {
        String token = UUID.randomUUID().toString().substring(0, 8);
        if (prefix == null || prefix.isBlank()) {
            return UUID.randomUUID().toString();
        }
        return prefix.trim() + "-" + token;
    }

    public String generateId() {
        return generateId(null);
    }
}
