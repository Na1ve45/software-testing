/**
 * 运动类型管理接口：提供运动类型的增删改查
 */
package com.backmore.healthmonitor.web;

import com.backmore.healthmonitor.dto.ExerciseTypeDTO;
import com.backmore.healthmonitor.model.ExerciseType;
import com.backmore.healthmonitor.service.ExerciseService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/exercise-types")
public class ExerciseTypeController {
    private final ExerciseService exerciseService;

    public ExerciseTypeController(ExerciseService exerciseService) {
        this.exerciseService = exerciseService;
    }

    @GetMapping
    public List<ExerciseTypeDTO> list() {
        return exerciseService.listAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @PostMapping
    public ExerciseTypeDTO create(@Valid @RequestBody ExerciseTypeDTO dto) {
        ExerciseType item = ExerciseType.builder()
                .name(dto.getName())
                .caloriesPerMinute(dto.getCaloriesPerMinute())
                .build();
        return toDto(exerciseService.create(item));
    }

    @PutMapping("/{id}")
    public ExerciseTypeDTO update(@PathVariable Long id, @Valid @RequestBody ExerciseTypeDTO dto) {
        ExerciseType item = ExerciseType.builder()
                .name(dto.getName())
                .caloriesPerMinute(dto.getCaloriesPerMinute())
                .build();
        return toDto(exerciseService.update(id, item));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        exerciseService.delete(id);
    }

    private ExerciseTypeDTO toDto(ExerciseType item) {
        return ExerciseTypeDTO.builder()
                .id(item.getId())
                .name(item.getName())
                .caloriesPerMinute(item.getCaloriesPerMinute())
                .build();
    }
}

