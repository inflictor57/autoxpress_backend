package com.autoxpress;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import com.autoxpress.entity.UserEntity;
import com.autoxpress.repository.UserRepository;

/** Checks usernames and passwords (plain text, no hashing) and remembers who is logged in. */
@Service
public class AuthService {

    private final UserRepository users;

    // token -> user. Kept in memory, so the tokens are forgotten when the backend restarts.
    private final Map<String, SessionUser> sessions = new ConcurrentHashMap<>();

    public AuthService(UserRepository users) {
        this.users = users;
    }

    public Map<String, Object> login(String username, String password) {
        UserEntity found = users.findByUsername(username).orElse(null);

        // Same message for "no such user" and "wrong password"
        if (found == null || !password.equals(found.getPassword())) {
            throw new ApiException(401, "Wrong username or password.");
        }

        SessionUser user = new SessionUser(found.getUserId(), found.getUsername(), found.getFullName(), found.getRole());

        String token = UUID.randomUUID().toString();
        sessions.put(token, user);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("token", token);
        result.put("user_id", user.userId());
        result.put("username", user.username());
        result.put("full_name", user.fullName());
        result.put("role", user.role());
        return result;
    }

    public void logout(String token) {
        if (token != null) {
            sessions.remove(token);
        }
    }
}
