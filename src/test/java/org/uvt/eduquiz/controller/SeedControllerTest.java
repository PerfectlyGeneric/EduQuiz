package org.uvt.eduquiz.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.uvt.eduquiz.dto.SeedResponse;
import org.uvt.eduquiz.service.SeedService;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class SeedControllerTest {

    @Mock
    private SeedService seedService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new SeedController(seedService)).build();
    }

    @Test
    void seedSampleData_returnsSeedResponse() throws Exception {
        when(seedService.seedSampleData()).thenReturn(
                new SeedResponse(true, "Sample data seeded successfully.", 3, 4, 8)
        );

        mockMvc.perform(post("/api/seed"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.seeded").value(true))
                .andExpect(jsonPath("$.coursesCreated").value(3))
                .andExpect(jsonPath("$.quizzesCreated").value(4))
                .andExpect(jsonPath("$.questionsCreated").value(8));
    }
}
