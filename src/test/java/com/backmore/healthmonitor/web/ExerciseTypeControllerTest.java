package com.backmore.healthmonitor.web;

import com.backmore.healthmonitor.dto.AuthResponse;
import com.backmore.healthmonitor.dto.ExerciseTypeDTO;
import com.backmore.healthmonitor.dto.RegisterRequest;
import com.backmore.healthmonitor.repository.ExerciseTypeRepository;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class ExerciseTypeControllerTest {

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
    private ExerciseTypeRepository exerciseTypeRepository;

    private String token;

    @BeforeEach
    public void setup() throws Exception {
        userSessionRepository.deleteAll();
        intakeEntryRepository.deleteAll();
        exerciseEntryRepository.deleteAll();
        dailyLogRepository.deleteAll();
        userRepository.deleteAll();
        exerciseTypeRepository.deleteAll();

        RegisterRequest register = new RegisterRequest();
        register.setUsername("exuser");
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
    public void testExerciseTypeCRUD() throws Exception {
        ExerciseTypeDTO dto = ExerciseTypeDTO.builder()
                .name("游泳")
                .caloriesPerMinute(12.0)
                .build();

        // Create
        MvcResult createResult = mockMvc.perform(post("/api/exercise-types")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("游泳"))
                .andReturn();

        ExerciseTypeDTO saved = objectMapper.readValue(createResult.getResponse().getContentAsString(), ExerciseTypeDTO.class);

        // List
        mockMvc.perform(get("/api/exercise-types")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("游泳"));

        // Update
        saved.setCaloriesPerMinute(15.0);
        mockMvc.perform(put("/api/exercise-types/" + saved.getId())
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(saved)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.caloriesPerMinute").value(15.0));

        // Delete
        mockMvc.perform(delete("/api/exercise-types/" + saved.getId())
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/exercise-types")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
