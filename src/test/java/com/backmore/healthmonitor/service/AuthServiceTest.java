package com.backmore.healthmonitor.service;

import com.backmore.healthmonitor.dto.AuthResponse;
import com.backmore.healthmonitor.dto.RegisterRequest;
import com.backmore.healthmonitor.model.User;
import com.backmore.healthmonitor.repository.UserRepository;
import com.backmore.healthmonitor.repository.UserSessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.bcrypt.BCrypt;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class AuthServiceTest {

    private AuthService authService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserSessionRepository userSessionRepository;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
        authService = new AuthService(userRepository, userSessionRepository);
    }

    @Test
    public void testRegister() {
        RegisterRequest req = new RegisterRequest();
        req.setUsername("serviceuser");
        req.setPassword("pass123");
        req.setTargetCaloriesPerDay(2000.0);

        User mockUser = User.builder()
                .id(1L)
                .username("serviceuser")
                .build();

        when(userRepository.save(any(User.class))).thenReturn(mockUser);

        AuthResponse resp = authService.register(req);

        assertNotNull(resp);
        assertEquals("serviceuser", resp.getUsername());
        assertNotNull(resp.getToken());
        verify(userRepository, times(1)).save(any(User.class));
        verify(userSessionRepository, times(1)).save(any());
    }

    @Test
    public void testLoginSuccess() {
        String username = "loginuser";
        String password = "password";
        String hash = BCrypt.hashpw(password, BCrypt.gensalt());

        User user = User.builder()
                .id(1L)
                .username(username)
                .passwordHash(hash)
                .build();

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));

        AuthResponse resp = authService.login(username, password);

        assertNotNull(resp);
        assertEquals(username, resp.getUsername());
        verify(userSessionRepository, times(1)).save(any());
    }

    @Test
    public void testLoginFailure() {
        String username = "failuser";
        String password = "wrongpassword";
        String correctHash = BCrypt.hashpw("correctpassword", BCrypt.gensalt());

        User user = User.builder()
                .username(username)
                .passwordHash(correctHash)
                .build();

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));

        assertThrows(RuntimeException.class, () -> {
            authService.login(username, password);
        });
    }
}
