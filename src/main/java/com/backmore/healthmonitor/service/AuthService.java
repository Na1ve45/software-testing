/**
 * 认证服务，处理注册、登录与会话令牌生成
 */
package com.backmore.healthmonitor.service;

import com.backmore.healthmonitor.dto.AuthResponse;
import com.backmore.healthmonitor.dto.RegisterRequest;
import com.backmore.healthmonitor.model.User;
import com.backmore.healthmonitor.model.UserSession;
import com.backmore.healthmonitor.repository.UserRepository;
import com.backmore.healthmonitor.repository.UserSessionRepository;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@Transactional
public class AuthService {
    private final UserRepository userRepository;
    private final UserSessionRepository userSessionRepository;

    public AuthService(UserRepository userRepository, UserSessionRepository userSessionRepository) {
        this.userRepository = userRepository;
        this.userSessionRepository = userSessionRepository;
    }

    public AuthResponse register(RegisterRequest req) {
        String hash = BCrypt.hashpw(req.getPassword(), BCrypt.gensalt());
        User user = User.builder()
                .username(req.getUsername())
                .passwordHash(hash)
                .targetCaloriesPerDay(req.getTargetCaloriesPerDay())
                .weightKg(req.getWeightKg() > 0 ? req.getWeightKg() : 60.0)
                .build();
        user = userRepository.save(user);
        return issue(user);
    }

    public AuthResponse login(String username, String password) {
        User user = userRepository.findByUsername(username).orElseThrow();
        if (!BCrypt.checkpw(password, user.getPasswordHash())) {
            throw new RuntimeException("invalid credentials");
        }
        return issue(user);
    }

    private AuthResponse issue(User user) {
        String token = UUID.randomUUID().toString().replace("-", "");
        UserSession session = UserSession.builder()
                .user(user)
                .token(token)
                .createdAt(Instant.now())
                .build();
        userSessionRepository.save(session);
        AuthResponse resp = new AuthResponse();
        resp.setUserId(user.getId());
        resp.setUsername(user.getUsername());
        resp.setToken(token);
        return resp;
    }
}
