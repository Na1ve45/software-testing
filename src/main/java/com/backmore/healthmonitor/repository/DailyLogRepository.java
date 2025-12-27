/**
 * 每日日志仓库（按用户）
 */
package com.backmore.healthmonitor.repository;

import com.backmore.healthmonitor.model.DailyLog;
import com.backmore.healthmonitor.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface DailyLogRepository extends JpaRepository<DailyLog, Long> {
    Optional<DailyLog> findByUserAndLogDate(User user, LocalDate date);
}
