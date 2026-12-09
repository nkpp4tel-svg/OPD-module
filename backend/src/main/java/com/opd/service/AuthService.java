package com.opd.service;

import com.opd.dto.LoginRequest;
import com.opd.dto.LoginResponse;
import com.opd.exception.UnauthorizedException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

/**
 * Lightweight demo authentication service (no full RBAC needed per assignment scope).
 */
@Service
public class AuthService {

    private record DemoAccount(String username, String password, String displayName, String role) {
    }

    private static final Map<String, DemoAccount> DEMO_ACCOUNTS = Map.of(
        "doctor", new DemoAccount("doctor", "doctor123", "Dr. Ananya Rao", "DOCTOR"),
        "reception", new DemoAccount("reception", "opd123", "OPD Front Desk", "RECEPTION"),
        "admin", new DemoAccount("admin", "admin123", "OPD Administrator", "ADMIN")
    );

    private final Map<String, LoginResponse> activeSessions = new ConcurrentHashMap<>();

    public LoginResponse login(LoginRequest request) {
        String username = request.username().trim().toLowerCase();
        DemoAccount account = DEMO_ACCOUNTS.get(username);
        if (account == null || !account.password().equals(request.password())) {
            throw new UnauthorizedException("Invalid username or password");
        }

        String token = UUID.randomUUID().toString();
        LoginResponse session = new LoginResponse(
            token,
            account.username(),
            account.displayName(),
            account.role()
        );
        activeSessions.put(token, session);
        return session;
    }

    public LoginResponse getCurrentSession(String authorizationHeader) {
        String token = extractBearerToken(authorizationHeader);
        if (token == null) {
            throw new UnauthorizedException("Missing Authorization bearer token");
        }
        LoginResponse session = activeSessions.get(token);
        if (session == null) {
            throw new UnauthorizedException("Session expired or invalid");
        }
        return session;
    }

    public void logout(String authorizationHeader) {
        String token = extractBearerToken(authorizationHeader);
        if (token != null) {
            activeSessions.remove(token);
        }
    }

    private String extractBearerToken(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            return null;
        }
        String token = authorizationHeader.substring(7).trim();
        return token.isEmpty() ? null : token;
    }
}
