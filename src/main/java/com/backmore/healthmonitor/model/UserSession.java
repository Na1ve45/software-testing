/**
 * 用户会话实体，保存登录生成的令牌
 */
package com.backmore.healthmonitor.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "user_sessions", indexes = @Index(name = "idx_token", columnList = "token", unique = true))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private User user;

    @Column(nullable = false, length = 64, unique = true)
    private String token;

    @Column(nullable = false)
    private Instant createdAt;
}

