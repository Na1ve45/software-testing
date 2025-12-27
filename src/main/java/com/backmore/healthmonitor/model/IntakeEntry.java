/**
 * 进食记录实体，关联食物与当天日志并保存计算后的卡路里
 */
package com.backmore.healthmonitor.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "intake_entries")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IntakeEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private DailyLog dailyLog;

    @ManyToOne(optional = false)
    private FoodItem foodItem;

    @Column(nullable = false)
    private double amount; // 摄入量（单位：foodItem.unitName）

    @Column(nullable = false)
    private double calories; // 该次进食总卡路里（冗余字段，便于统计）
}

