/**
 * 每日日志接口：新增进食/运动记录与获取当天汇总
 */
package com.backmore.healthmonitor.web;

import com.backmore.healthmonitor.dto.*;
import com.backmore.healthmonitor.service.DailyLogService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/daily-logs")
public class DailyLogController {
    private final DailyLogService dailyLogService;

    public DailyLogController(DailyLogService dailyLogService) {
        this.dailyLogService = dailyLogService;
    }

    @GetMapping("/{date}")
    public DailySummaryDTO summary(@PathVariable String date) {
        LocalDate d = LocalDate.parse(date);
        return dailyLogService.getSummary(d);
    }

    @PostMapping("/{date}/intakes")
    public IntakeDTO addIntake(@PathVariable String date, @Valid @RequestBody IntakeRequest req) {
        LocalDate d = LocalDate.parse(date);
        return dailyLogService.addIntake(d, req);
    }

    @PostMapping("/{date}/exercises")
    public ExerciseDTO addExercise(@PathVariable String date, @Valid @RequestBody ExerciseRequest req) {
        LocalDate d = LocalDate.parse(date);
        return dailyLogService.addExercise(d, req);
    }
}

