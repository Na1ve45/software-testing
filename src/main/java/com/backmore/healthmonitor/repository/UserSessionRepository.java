/**
 * 用户会话仓库
 */
package com.backmore.healthmonitor.repository;

import com.backmore.healthmonitor.model.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserSessionRepository extends JpaRepository<UserSession, Long> {
    Optional<UserSession> findByToken(String token);
}

