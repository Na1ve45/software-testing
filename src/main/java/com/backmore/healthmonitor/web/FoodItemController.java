/**
 * 食物管理接口：提供食物的增删改查
 */
package com.backmore.healthmonitor.web;

import com.backmore.healthmonitor.dto.FoodItemDTO;
import com.backmore.healthmonitor.model.FoodItem;
import com.backmore.healthmonitor.service.FoodService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/foods")
public class FoodItemController {
    private final FoodService foodService;

    public FoodItemController(FoodService foodService) {
        this.foodService = foodService;
    }

    @GetMapping
    public List<FoodItemDTO> list() {
        return foodService.listAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @PostMapping
    public FoodItemDTO create(@Valid @RequestBody FoodItemDTO dto) {
        FoodItem item = FoodItem.builder()
                .name(dto.getName())
                .unitName(dto.getUnitName())
                .caloriesPerUnit(dto.getCaloriesPerUnit())
                .build();
        return toDto(foodService.create(item));
    }

    @PutMapping("/{id}")
    public FoodItemDTO update(@PathVariable Long id, @Valid @RequestBody FoodItemDTO dto) {
        FoodItem item = FoodItem.builder()
                .name(dto.getName())
                .unitName(dto.getUnitName())
                .caloriesPerUnit(dto.getCaloriesPerUnit())
                .build();
        return toDto(foodService.update(id, item));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        foodService.delete(id);
    }

    private FoodItemDTO toDto(FoodItem item) {
        return FoodItemDTO.builder()
                .id(item.getId())
                .name(item.getName())
                .unitName(item.getUnitName())
                .caloriesPerUnit(item.getCaloriesPerUnit())
                .build();
    }
}

