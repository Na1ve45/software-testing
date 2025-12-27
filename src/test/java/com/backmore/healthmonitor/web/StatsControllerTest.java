package com.backmore.healthmonitor.web;

import com.backmore.healthmonitor.dto.AuthResponse;
import com.backmore.healthmonitor.dto.RegisterRequest;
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
public class StatsControllerTest {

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
        register.setUsername("statsuser");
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
    public void testGetLast7DaysStats() throws Exception {
        mockMvc.perform(get("/api/stats/last7days")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.days").isArray())
                .andExpect(jsonPath("$.days.length()").value(7))
                .andExpect(jsonPath("$.targetCaloriesPerDay").value(2000.0));
    }
}
