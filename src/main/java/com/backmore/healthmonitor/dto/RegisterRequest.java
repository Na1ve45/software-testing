/**
 * 注册请求DTO
 */
package com.backmore.healthmonitor.dto;

import lombok.Data;

@Data
public class RegisterRequest {
    private String username;
    private String password;
    private double targetCaloriesPerDay;
    private double weightKg;
}

