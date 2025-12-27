/**
 * 运动类型实体，记录每分钟消耗的卡路里
 */
package com.backmore.healthmonitor.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "exercise_types")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExerciseType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(nullable = false)
    private double caloriesPerMinute; // 每分钟卡路里消耗
}

