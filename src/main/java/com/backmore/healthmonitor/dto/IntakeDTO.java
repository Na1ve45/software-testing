/**
 * 进食记录DTO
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
public class IntakeDTO {
    private Long id;
    private String foodName;
    private String unitName;
    private double amount;
    private double calories;
}

