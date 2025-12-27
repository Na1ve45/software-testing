/**
 * 用户实体，包含登录名、密码Hash、每日目标卡路里与当前体重
 */
package com.backmore.healthmonitor.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users", uniqueConstraints = @UniqueConstraint(columnNames = "username"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String username;

    @Column(nullable = false, length = 120)
    private String passwordHash;

    @Column(nullable = false)
    private double targetCaloriesPerDay = 2000.0;

    @Column(nullable = false)
    private double weightKg = 60.0;
}

