/**
 * 登录请求DTO
 */
package com.backmore.healthmonitor.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String username;
    private String password;
}
