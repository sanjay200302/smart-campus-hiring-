package com.campus.placement.service;

import com.campus.placement.model.Job;
import com.campus.placement.model.Company;
import com.campus.placement.repository.JobRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@DisplayName("Job Service Unit Tests")
@SuppressWarnings("null")
public class JobServiceTest {

    @Mock
    private JobRepository jobRepository;

    @InjectMocks
    private JobService jobService;

    private Job testJob;
    private Company testCompany;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        testCompany = new Company();
        testCompany.setId(1L);
        testCompany.setName("Tech Corp");
        testCompany.setEmail("techcorp@example.com");

        testJob = new Job();
        testJob.setId(1L);
        testJob.setTitle("Senior Java Developer");
        testJob.setDescription("Looking for experienced Java developer");
        testJob.setLocation("San Francisco");
        testJob.setSalary(120000.0);
        testJob.setCompany(testCompany);
    }

    @Test
    @DisplayName("Should create job successfully")
    void testCreateJob() {
        when(jobRepository.save(any(Job.class))).thenReturn(testJob);

        Job result = jobService.createJob(testJob);

        assertNotNull(result);
        assertEquals("Senior Java Developer", result.getTitle());
        assertEquals(120000.0, result.getSalary());
        verify(jobRepository, times(1)).save(any(Job.class));
    }

    @Test
    @DisplayName("Should not create job if null")
    void testCreateJobNull() {
        Job result = jobService.createJob(null);

        assertNull(result);
        verify(jobRepository, times(0)).save(any(Job.class));
    }

    @Test
    @DisplayName("Should get all jobs")
    void testGetAllJobs() {
        List<Job> jobs = Arrays.asList(testJob);
        when(jobRepository.findAll()).thenReturn(jobs);

        List<Job> result = jobService.getAllJobs();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Senior Java Developer", result.get(0).getTitle());
    }

    @Test
    @DisplayName("Should get jobs with pagination")
    void testGetAllJobsWithPagination() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Job> jobPage = new PageImpl<>(Arrays.asList(testJob), pageable, 1);
        
        when(jobRepository.findAll(pageable)).thenReturn(jobPage);

        Page<Job> result = jobService.getAllJobsWithPagination(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(0, result.getNumber());
        assertEquals(10, result.getSize());
    }

    @Test
    @DisplayName("Should get jobs by company")
    void testGetJobsByCompany() {
        List<Job> jobs = Arrays.asList(testJob);
        when(jobRepository.findByCompanyId(1L)).thenReturn(jobs);

        List<Job> result = jobService.getJobsByCompany(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("Should search jobs with filters")
    void testSearchJobs() {
        List<Job> jobs = Arrays.asList(testJob);
        when(jobRepository.findJobsWithFilters("Java", "San Francisco", null, null)).thenReturn(jobs);

        List<Job> result = jobService.searchJobs("Java", "San Francisco", null, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Senior Java Developer", result.get(0).getTitle());
    }
}
