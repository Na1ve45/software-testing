/**
 * 体重日志DTO
 */
package com.backmore.healthmonitor.dto;

import lombok.Data;

@Data
public class WeightLogDTO {
    private String date;
    private double weightKg;
}

