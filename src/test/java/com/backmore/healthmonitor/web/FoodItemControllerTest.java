package com.backmore.healthmonitor.web;

import com.backmore.healthmonitor.dto.FoodItemDTO;
import com.backmore.healthmonitor.service.FoodService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.backmore.healthmonitor.dto.AuthResponse;
import com.backmore.healthmonitor.dto.RegisterRequest;
import com.backmore.healthmonitor.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
public class FoodItemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private DailyLogRepository dailyLogRepository;

    @Autowired
    private IntakeEntryRepository intakeEntryRepository;

    @Autowired
    private ExerciseEntryRepository exerciseEntryRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserSessionRepository userSessionRepository;

    @Autowired
    private FoodItemRepository foodItemRepository;

    private String token;

    @BeforeEach
    public void setup() throws Exception {
        userSessionRepository.deleteAll();
        intakeEntryRepository.deleteAll();
        exerciseEntryRepository.deleteAll();
        dailyLogRepository.deleteAll();
        userRepository.deleteAll();
        foodItemRepository.deleteAll();

        RegisterRequest register = new RegisterRequest();
        register.setUsername("fooduser");
        register.setPassword("pass123");
        register.setTargetCaloriesPerDay(2000.0);
        register.setWeightKg(70.0);

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isOk())
                .andReturn();

        AuthResponse response = objectMapper.readValue(result.getResponse().getContentAsString(), AuthResponse.class);
        this.token = response.getToken();
    }

    @Test
    public void testCreateAndGetFoodItem() throws Exception {
        FoodItemDTO food = FoodItemDTO.builder()
                .name("苹果")
                .unitName("个")
                .caloriesPerUnit(52.0)
                .build();

        mockMvc.perform(post("/api/foods")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(food)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("苹果"));

        mockMvc.perform(get("/api/foods")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("苹果"));
    }
}
