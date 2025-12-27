/**
 * 运动类型服务，提供基础CRUD
 */
package com.backmore.healthmonitor.service;

import com.backmore.healthmonitor.model.ExerciseType;
import com.backmore.healthmonitor.repository.ExerciseTypeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ExerciseService {
    private final ExerciseTypeRepository exerciseTypeRepository;

    public ExerciseService(ExerciseTypeRepository exerciseTypeRepository) {
        this.exerciseTypeRepository = exerciseTypeRepository;
    }

    public List<ExerciseType> listAll() {
        return exerciseTypeRepository.findAll();
    }

    public ExerciseType create(ExerciseType item) {
        return exerciseTypeRepository.save(item);
    }

    public ExerciseType update(Long id, ExerciseType patch) {
        ExerciseType item = exerciseTypeRepository.findById(id).orElseThrow();
        item.setName(patch.getName());
        item.setCaloriesPerMinute(patch.getCaloriesPerMinute());
        return exerciseTypeRepository.save(item);
    }

    public void delete(Long id) {
        exerciseTypeRepository.deleteById(id);
    }
}

