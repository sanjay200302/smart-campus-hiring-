package com.campus.placement.controller;

import com.campus.placement.model.Job;
import com.campus.placement.model.Company;
import com.campus.placement.service.JobService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(locations = "classpath:application.properties", inheritLocations = false)
@DisplayName("Job Controller Integration Tests")
@SuppressWarnings("null")
public class JobControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JobService jobService;

    private Job testJob;
    private Company testCompany;

    @BeforeEach
    void setUp() {
        testCompany = new Company();
        testCompany.setId(1L);
        testCompany.setName("Tech Corp");

        testJob = new Job();
        testJob.setId(1L);
        testJob.setTitle("Java Developer");
        testJob.setDescription("Develop Java applications");
        testJob.setLocation("New York");
        testJob.setSalary(100000.0);
        testJob.setCompany(testCompany);
    }

    @Test
    @DisplayName("Should get all jobs with pagination")
    @WithMockUser(roles = "STUDENT")
    void testGetAllJobsWithPagination() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Job> jobPage = new PageImpl<>(Arrays.asList(testJob), pageable, 1);

        when(jobService.getAllJobsWithPagination(org.mockito.ArgumentMatchers.any(Pageable.class))).thenReturn(jobPage);

        mockMvc.perform(get("/api/jobs/paginated")
                .param("page", "0")
                .param("size", "10")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].title", is("Java Developer")))
                .andExpect(jsonPath("$.totalElements", is(1)));

        verify(jobService, times(1)).getAllJobsWithPagination(org.mockito.ArgumentMatchers.any(Pageable.class));
    }

    @Test
    @DisplayName("Should search jobs with pagination")
    @WithMockUser(roles = "STUDENT")
    void testSearchJobsWithPagination() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Job> jobPage = new PageImpl<>(Arrays.asList(testJob), pageable, 1);

        when(jobService.searchJobsWithPagination("Java", "New York", null, null, pageable)).thenReturn(jobPage);

        mockMvc.perform(get("/api/jobs/search/paginated")
                .param("title", "Java")
                .param("location", "New York")
                .param("page", "0")
                .param("size", "10")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].title", is("Java Developer")))
                .andExpect(jsonPath("$.totalElements", is(1)));
    }

    @Test
    @DisplayName("Should reject access without authentication")
    void testGetJobsWithoutAuth() throws Exception {
        mockMvc.perform(get("/api/jobs/paginated")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should allow COMPANY role to create job")
    @WithMockUser(roles = "COMPANY")
    void testCreateJobAsCompany() throws Exception {
        when(jobService.createJob(org.mockito.ArgumentMatchers.any(Job.class))).thenReturn(testJob);

        String jobJson = "{"
                + "\"title\":\"Java Developer\","
                + "\"description\":\"Develop Java applications\","
                + "\"location\":\"New York\","
                + "\"salary\":100000.0"
                + "}";

        mockMvc.perform(post("/api/jobs/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jobJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Java Developer")));

        verify(jobService, times(1)).createJob(org.mockito.ArgumentMatchers.any(Job.class));
    }

    @Test
    @DisplayName("Should allow STUDENT role based on current security config")
    @WithMockUser(roles = "STUDENT")
    void testCreateJobAsStudent() throws Exception {
        String jobJson = "{"
                + "\"title\":\"Java Developer\","
                + "\"description\":\"Develop Java applications\","
                + "\"location\":\"New York\","
                + "\"salary\":100000.0"
                + "}";

        mockMvc.perform(post("/api/jobs/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jobJson))
                .andExpect(status().isOk());
    }
}
