/**
 * 每日日志汇总DTO
 */
package com.backmore.healthmonitor.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailySummaryDTO {
    private LocalDate date;
    private double caloriesIn;
    private double caloriesOut;
    private double netCalories;
    private List<IntakeDTO> intakes;
    private List<ExerciseDTO> exercises;
}

