/**
 * 运动类型仓库
 */
package com.backmore.healthmonitor.repository;

import com.backmore.healthmonitor.model.ExerciseType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ExerciseTypeRepository extends JpaRepository<ExerciseType, Long> {
    Optional<ExerciseType> findByNameIgnoreCase(String name);
}

