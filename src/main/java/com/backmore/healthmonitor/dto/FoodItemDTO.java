/**
 * 食物实体DTO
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
public class FoodItemDTO {
    private Long id;
    private String name;
    private String unitName;
    private double caloriesPerUnit;
}

