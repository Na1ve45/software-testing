package com.backmore.healthmonitor.web;

import com.backmore.healthmonitor.dto.*;
import com.backmore.healthmonitor.model.FoodItem;
import com.backmore.healthmonitor.model.ExerciseType;
import com.backmore.healthmonitor.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class DailyLogControllerTest {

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

    @Autowired
    private ExerciseTypeRepository exerciseTypeRepository;

    private String token;
    private Long foodId;
    private Long exerciseId;

    @BeforeEach
    public void setup() throws Exception {
        userSessionRepository.deleteAll();
        intakeEntryRepository.deleteAll();
        exerciseEntryRepository.deleteAll();
        dailyLogRepository.deleteAll();
        userRepository.deleteAll();
        foodItemRepository.deleteAll();
        exerciseTypeRepository.deleteAll();

        // 注册用户并获取 Token
        RegisterRequest register = new RegisterRequest();
        register.setUsername("loguser");
        register.setPassword("pass123");
        register.setTargetCaloriesPerDay(2000.0);
        register.setWeightKg(70.0);

        MvcResult regResult = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isOk())
                .andReturn();

        AuthResponse auth = objectMapper.readValue(regResult.getResponse().getContentAsString(), AuthResponse.class);
        this.token = auth.getToken();

        // 预置食物和运动类型
        FoodItem food = foodItemRepository.save(FoodItem.builder().name("香蕉").unitName("根").caloriesPerUnit(90).build());
        this.foodId = food.getId();

        ExerciseType ex = exerciseTypeRepository.save(ExerciseType.builder().name("慢跑").caloriesPerMinute(10).build());
        this.exerciseId = ex.getId();
    }

    @Test
    public void testAddIntakeAndExerciseAndGetSummary() throws Exception {
        String date = LocalDate.now().toString();

        // 1. 添加进食记录
        IntakeRequest intakeReq = new IntakeRequest();
        intakeReq.setFoodItemId(foodId);
        intakeReq.setAmount(2.0);

        mockMvc.perform(post("/api/daily-logs/" + date + "/intakes")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(intakeReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.foodName").value("香蕉"))
                .andExpect(jsonPath("$.calories").value(180.0));

        // 2. 添加运动记录
        ExerciseRequest exReq = new ExerciseRequest();
        exReq.setExerciseTypeId(exerciseId);
        exReq.setDurationMinutes(30);

        mockMvc.perform(post("/api/daily-logs/" + date + "/exercises")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(exReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exerciseName").value("慢跑"))
                .andExpect(jsonPath("$.calories").value(300.0));

        // 3. 获取汇总
        mockMvc.perform(get("/api/daily-logs/" + date)
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.caloriesIn").value(180.0))
                .andExpect(jsonPath("$.caloriesOut").value(300.0))
                .andExpect(jsonPath("$.netCalories").value(-120.0));
    }
}
