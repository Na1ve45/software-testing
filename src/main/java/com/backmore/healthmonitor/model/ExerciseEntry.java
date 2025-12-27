/**
 * 运动记录实体，关联运动类型与当天日志并保存计算后的卡路里
 */
package com.backmore.healthmonitor.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "exercise_entries")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExerciseEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private DailyLog dailyLog;

    @ManyToOne(optional = false)
    private ExerciseType exerciseType;

    @Column(nullable = false)
    private int durationMinutes; // 运动时长（分钟）

    @Column(nullable = false)
    private double calories; // 该次运动消耗的卡路里（冗余字段，便于统计）
}

