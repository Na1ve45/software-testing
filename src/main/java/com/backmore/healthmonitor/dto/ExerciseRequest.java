/**
 * 新增运动记录的请求体
 */
package com.backmore.healthmonitor.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ExerciseRequest {
    @NotNull
    private Long exerciseTypeId;

    @Min(1)
    private int durationMinutes;
}

