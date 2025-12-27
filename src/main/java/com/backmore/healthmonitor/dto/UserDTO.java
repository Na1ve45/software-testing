/**
 * 用户信息DTO
 */
package com.backmore.healthmonitor.dto;

import lombok.Data;

@Data
public class UserDTO {
    private Long id;
    private String username;
    private double targetCaloriesPerDay;
    private double weightKg;
}

