/**
 * 新增进食记录的请求体
 */
package com.backmore.healthmonitor.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class IntakeRequest {
    @NotNull
    private Long foodItemId;

    @Min(0)
    private double amount;
}

