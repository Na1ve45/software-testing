/**
 * 认证接口：注册与登录
 */
package com.backmore.healthmonitor.web;

import com.backmore.healthmonitor.dto.AuthResponse;
import com.backmore.healthmonitor.dto.LoginRequest;
import com.backmore.healthmonitor.dto.RegisterRequest;
import com.backmore.healthmonitor.service.AuthService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public AuthResponse register(@RequestBody RegisterRequest req) {
        return authService.register(req);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest req) {
        return authService.login(req.getUsername(), req.getPassword());
    }
}

