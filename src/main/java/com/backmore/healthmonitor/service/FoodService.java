/**
 * 食物服务，提供基础CRUD
 */
package com.backmore.healthmonitor.service;

import com.backmore.healthmonitor.model.FoodItem;
import com.backmore.healthmonitor.repository.FoodItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class FoodService {
    private final FoodItemRepository foodItemRepository;

    public FoodService(FoodItemRepository foodItemRepository) {
        this.foodItemRepository = foodItemRepository;
    }

    public List<FoodItem> listAll() {
        return foodItemRepository.findAll();
    }

    public FoodItem create(FoodItem item) {
        return foodItemRepository.save(item);
    }

    public FoodItem update(Long id, FoodItem patch) {
        FoodItem item = foodItemRepository.findById(id).orElseThrow();
        item.setName(patch.getName());
        item.setUnitName(patch.getUnitName());
        item.setCaloriesPerUnit(patch.getCaloriesPerUnit());
        return foodItemRepository.save(item);
    }

    public void delete(Long id) {
        foodItemRepository.deleteById(id);
    }
}

