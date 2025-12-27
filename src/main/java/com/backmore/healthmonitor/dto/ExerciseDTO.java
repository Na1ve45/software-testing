/**
 * 运动记录DTO
 */
package com.backmore.healthmonitor.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExerciseDTO {
    private Long id;
    private String exerciseName;
    private int durationMinutes;
    private double calories;
}

