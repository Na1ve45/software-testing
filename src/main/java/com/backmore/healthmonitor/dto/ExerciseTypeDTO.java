/**
 * 运动类型DTO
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
public class ExerciseTypeDTO {
    private Long id;
    private String name;
    private double caloriesPerMinute;
}

