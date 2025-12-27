/**
 * 食物实体，定义名称、单位和每单位卡路里
 */
package com.backmore.healthmonitor.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "food_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FoodItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(nullable = false, length = 50)
    private String unitName; // 例如：克、份

    @Column(nullable = false)
    private double caloriesPerUnit; // 每单位卡路里
}

