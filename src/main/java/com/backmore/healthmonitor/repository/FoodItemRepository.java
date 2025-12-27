/**
 * 食物实体仓库
 */
package com.backmore.healthmonitor.repository;

import com.backmore.healthmonitor.model.FoodItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FoodItemRepository extends JpaRepository<FoodItem, Long> {
    Optional<FoodItem> findByNameIgnoreCase(String name);
}

