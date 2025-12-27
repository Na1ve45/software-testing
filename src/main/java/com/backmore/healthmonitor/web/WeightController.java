/**
 * 体重日志接口：查询与新增
 */
package com.backmore.healthmonitor.web;

import com.backmore.healthmonitor.dto.WeightLogDTO;
import com.backmore.healthmonitor.model.User;
import com.backmore.healthmonitor.model.WeightLog;
import com.backmore.healthmonitor.repository.UserRepository;
import com.backmore.healthmonitor.repository.WeightLogRepository;
import com.backmore.healthmonitor.security.RequestUserHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/weights")
public class WeightController {
    private final WeightLogRepository weightLogRepository;
    private final UserRepository userRepository;

    public WeightController(WeightLogRepository weightLogRepository, UserRepository userRepository) {
        this.weightLogRepository = weightLogRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<WeightLogDTO> list() {
        User user = userRepository.findById(RequestUserHolder.get()).orElseThrow();
        return weightLogRepository.findByUserOrderByLogDateAsc(user).stream()
                .map(w -> {
                    WeightLogDTO dto = new WeightLogDTO();
                    dto.setDate(w.getLogDate().toString());
                    dto.setWeightKg(w.getWeightKg());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @PostMapping
    public WeightLogDTO add(@RequestBody WeightLogDTO req) {
        User user = userRepository.findById(RequestUserHolder.get()).orElseThrow();
        LocalDate date = req.getDate() != null ? LocalDate.parse(req.getDate()) : LocalDate.now();
        WeightLog w = weightLogRepository.findByUserAndLogDate(user, date)
                .orElse(WeightLog.builder().user(user).logDate(date).build());
        w.setWeightKg(req.getWeightKg());
        w = weightLogRepository.save(w);
        WeightLogDTO dto = new WeightLogDTO();
        dto.setDate(w.getLogDate().toString());
        dto.setWeightKg(w.getWeightKg());
        return dto;
    }
}

