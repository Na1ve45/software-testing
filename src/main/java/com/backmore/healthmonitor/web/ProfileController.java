/**
 * 用户信息接口：获取与更新目标卡路里/体重
 */
package com.backmore.healthmonitor.web;

import com.backmore.healthmonitor.dto.UserDTO;
import com.backmore.healthmonitor.model.User;
import com.backmore.healthmonitor.repository.UserRepository;
import com.backmore.healthmonitor.security.RequestUserHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/me")
public class ProfileController {
    private final UserRepository userRepository;

    public ProfileController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    public UserDTO me() {
        User user = userRepository.findById(RequestUserHolder.get()).orElseThrow();
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setTargetCaloriesPerDay(user.getTargetCaloriesPerDay());
        dto.setWeightKg(user.getWeightKg());
        return dto;
    }

    @PutMapping
    public UserDTO update(@RequestBody UserDTO patch) {
        User user = userRepository.findById(RequestUserHolder.get()).orElseThrow();
        user.setTargetCaloriesPerDay(patch.getTargetCaloriesPerDay());
        if (patch.getWeightKg() > 0) {
            user.setWeightKg(patch.getWeightKg());
        }
        user = userRepository.save(user);
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setTargetCaloriesPerDay(user.getTargetCaloriesPerDay());
        dto.setWeightKg(user.getWeightKg());
        return dto;
    }
}
