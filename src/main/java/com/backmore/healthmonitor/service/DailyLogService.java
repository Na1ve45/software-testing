/**
 * 每日日志服务，负责创建日志、添加记录与汇总统计
 */
package com.backmore.healthmonitor.service;

import com.backmore.healthmonitor.dto.*;
import com.backmore.healthmonitor.model.*;
import com.backmore.healthmonitor.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class DailyLogService {
    private final DailyLogRepository dailyLogRepository;
    private final FoodItemRepository foodItemRepository;
    private final ExerciseTypeRepository exerciseTypeRepository;
    private final IntakeEntryRepository intakeEntryRepository;
    private final ExerciseEntryRepository exerciseEntryRepository;
    private final UserRepository userRepository;

    public DailyLogService(DailyLogRepository dailyLogRepository,
                           FoodItemRepository foodItemRepository,
                           ExerciseTypeRepository exerciseTypeRepository,
                           IntakeEntryRepository intakeEntryRepository,
                           ExerciseEntryRepository exerciseEntryRepository,
                           UserRepository userRepository) {
        this.dailyLogRepository = dailyLogRepository;
        this.foodItemRepository = foodItemRepository;
        this.exerciseTypeRepository = exerciseTypeRepository;
        this.intakeEntryRepository = intakeEntryRepository;
        this.exerciseEntryRepository = exerciseEntryRepository;
        this.userRepository = userRepository;
    }

    public DailyLog getOrCreate(LocalDate date) {
        Long userId = com.backmore.healthmonitor.security.RequestUserHolder.get();
        User user = userRepository.findById(userId).orElseThrow();
        return dailyLogRepository.findByUserAndLogDate(user, date)
                .orElseGet(() -> dailyLogRepository.save(DailyLog.builder().user(user).logDate(date).build()));
    }

    public IntakeDTO addIntake(LocalDate date, IntakeRequest req) {
        DailyLog log = getOrCreate(date);
        FoodItem food = foodItemRepository.findById(req.getFoodItemId()).orElseThrow();
        double calories = food.getCaloriesPerUnit() * req.getAmount();
        IntakeEntry entry = IntakeEntry.builder()
                .dailyLog(log)
                .foodItem(food)
                .amount(req.getAmount())
                .calories(calories)
                .build();
        entry = intakeEntryRepository.save(entry);
        return toIntakeDTO(entry);
    }

    public ExerciseDTO addExercise(LocalDate date, ExerciseRequest req) {
        DailyLog log = getOrCreate(date);
        ExerciseType type = exerciseTypeRepository.findById(req.getExerciseTypeId()).orElseThrow();
        double calories = type.getCaloriesPerMinute() * req.getDurationMinutes();
        ExerciseEntry entry = ExerciseEntry.builder()
                .dailyLog(log)
                .exerciseType(type)
                .durationMinutes(req.getDurationMinutes())
                .calories(calories)
                .build();
        entry = exerciseEntryRepository.save(entry);
        return toExerciseDTO(entry);
    }

    public DailySummaryDTO getSummary(LocalDate date) {
        DailyLog log = getOrCreate(date);
        List<IntakeEntry> intakes = intakeEntryRepository.findByDailyLog(log);
        List<ExerciseEntry> exercises = exerciseEntryRepository.findByDailyLog(log);
        double in = intakes.stream().mapToDouble(IntakeEntry::getCalories).sum();
        double out = exercises.stream().mapToDouble(ExerciseEntry::getCalories).sum();
        return DailySummaryDTO.builder()
                .date(date)
                .caloriesIn(in)
                .caloriesOut(out)
                .netCalories(in - out)
                .intakes(intakes.stream().map(this::toIntakeDTO).collect(Collectors.toList()))
                .exercises(exercises.stream().map(this::toExerciseDTO).collect(Collectors.toList()))
                .build();
    }

    private IntakeDTO toIntakeDTO(IntakeEntry e) {
        return IntakeDTO.builder()
                .id(e.getId())
                .foodName(e.getFoodItem().getName())
                .unitName(e.getFoodItem().getUnitName())
                .amount(e.getAmount())
                .calories(e.getCalories())
                .build();
    }

    private ExerciseDTO toExerciseDTO(ExerciseEntry e) {
        return ExerciseDTO.builder()
                .id(e.getId())
                .exerciseName(e.getExerciseType().getName())
                .durationMinutes(e.getDurationMinutes())
                .calories(e.getCalories())
                .build();
    }
}
