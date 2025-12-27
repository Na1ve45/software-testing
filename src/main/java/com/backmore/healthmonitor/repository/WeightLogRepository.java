/**
 * 体重日志仓库
 */
package com.backmore.healthmonitor.repository;

import com.backmore.healthmonitor.model.WeightLog;
import com.backmore.healthmonitor.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface WeightLogRepository extends JpaRepository<WeightLog, Long> {
    Optional<WeightLog> findByUserAndLogDate(User user, LocalDate date);
    List<WeightLog> findByUserOrderByLogDateAsc(User user);
}

