/**
 * 每日日志实体，代表某一天的记录集合（按用户维度）
 */
package com.backmore.healthmonitor.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "daily_logs", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "logDate"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailyLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate logDate;

    @ManyToOne(optional = false)
    private User user;

    @OneToMany(mappedBy = "dailyLog", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<IntakeEntry> intakes = new ArrayList<>();

    @OneToMany(mappedBy = "dailyLog", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ExerciseEntry> exercises = new ArrayList<>();
}
