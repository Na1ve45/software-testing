/**
 * 登录/注册响应DTO，包含令牌
 */
package com.backmore.healthmonitor.dto;

import lombok.Data;

@Data
public class AuthResponse {
    private Long userId;
    private String username;
    private String token;
}

