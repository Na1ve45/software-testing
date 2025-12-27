/**
 * 进食记录仓库
 */
package com.backmore.healthmonitor.repository;

import com.backmore.healthmonitor.model.IntakeEntry;
import com.backmore.healthmonitor.model.DailyLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IntakeEntryRepository extends JpaRepository<IntakeEntry, Long> {
    List<IntakeEntry> findByDailyLog(DailyLog dailyLog);
}

