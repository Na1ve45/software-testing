/**
 * 统计接口：提供最近7天的卡路里与体重数据
 */
package com.backmore.healthmonitor.web;

import com.backmore.healthmonitor.dto.DailySummaryDTO;
import com.backmore.healthmonitor.model.User;
import com.backmore.healthmonitor.repository.UserRepository;
import com.backmore.healthmonitor.repository.WeightLogRepository;
import com.backmore.healthmonitor.security.RequestUserHolder;
import com.backmore.healthmonitor.service.DailyLogService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
public class StatsController {
    private final DailyLogService dailyLogService;
    private final WeightLogRepository weightLogRepository;
    private final UserRepository userRepository;

    public StatsController(DailyLogService dailyLogService, WeightLogRepository weightLogRepository, UserRepository userRepository) {
        this.dailyLogService = dailyLogService;
        this.weightLogRepository = weightLogRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/last7days")
    public Map<String, Object> last7days() {
        User user = userRepository.findById(RequestUserHolder.get()).orElseThrow();
        List<Map<String, Object>> days = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (int i = 6; i >= 0; i--) {
            LocalDate d = today.minusDays(i);
            DailySummaryDTO s = dailyLogService.getSummary(d);
            double weight = weightLogRepository.findByUserAndLogDate(user, d).map(w -> w.getWeightKg()).orElse(user.getWeightKg());
            Map<String, Object> row = new HashMap<>();
            row.put("date", d.toString());
            row.put("in", s.getCaloriesIn());
            row.put("out", s.getCaloriesOut());
            row.put("net", s.getNetCalories());
            row.put("weightKg", weight);
            days.add(row);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("days", days);
        result.put("targetCaloriesPerDay", user.getTargetCaloriesPerDay());
        return result;
    }
}

