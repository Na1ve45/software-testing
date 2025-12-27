/**
 * 运动记录仓库
 */
package com.backmore.healthmonitor.repository;

import com.backmore.healthmonitor.model.ExerciseEntry;
import com.backmore.healthmonitor.model.DailyLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExerciseEntryRepository extends JpaRepository<ExerciseEntry, Long> {
    List<ExerciseEntry> findByDailyLog(DailyLog dailyLog);
}

