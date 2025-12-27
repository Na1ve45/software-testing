package com.backmore.healthmonitor.web;

import com.backmore.healthmonitor.dto.AuthResponse;
import com.backmore.healthmonitor.dto.RegisterRequest;
import com.backmore.healthmonitor.dto.WeightLogDTO;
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
public class WeightControllerTest {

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
    private WeightLogRepository weightLogRepository;

    private String token;

    @BeforeEach
    public void setup() throws Exception {
        userSessionRepository.deleteAll();
        intakeEntryRepository.deleteAll();
        exerciseEntryRepository.deleteAll();
        dailyLogRepository.deleteAll();
        weightLogRepository.deleteAll();
        userRepository.deleteAll();

        RegisterRequest register = new RegisterRequest();
        register.setUsername("weightuser");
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
    public void testWeightLogCRUD() throws Exception {
        WeightLogDTO dto = new WeightLogDTO();
        dto.setDate(LocalDate.now().toString());
        dto.setWeightKg(72.5);

        // Add weight log
        mockMvc.perform(post("/api/weights")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.weightKg").value(72.5));

        // List weight logs
        mockMvc.perform(get("/api/weights")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].weightKg").value(72.5));
        
        // Update existing weight log
        dto.setWeightKg(71.0);
        mockMvc.perform(post("/api/weights")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.weightKg").value(71.0));
    }
}
