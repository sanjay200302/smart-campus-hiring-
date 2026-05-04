package com.campus.placement.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.campus.placement.model.Job;
import com.campus.placement.repository.JobRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

@Service
public class JobService {

    @Autowired
    private JobRepository jobRepository;

    public Job createJob(Job job) {
        if (job != null) {
            return jobRepository.save(job);
        }
        return null;
    }

    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }

    /**
     * Get all jobs with pagination
     */
    public Page<Job> getAllJobsWithPagination(Pageable pageable) {
        return jobRepository.findAll(pageable);
    }

    public List<Job> getJobsByCompany(Long companyId) {
        return jobRepository.findByCompanyId(companyId);
    }

    /**
     * Get jobs by company with pagination
     */
    public Page<Job> getJobsByCompanyWithPagination(Long companyId, Pageable pageable) {
        return jobRepository.findByCompanyId(companyId, pageable);
    }

    public List<Job> searchJobs(String title, String location, Double minSalary, Double maxSalary) {
        return jobRepository.findJobsWithFilters(title, location, minSalary, maxSalary);
    }

    /**
     * Search jobs with pagination
     */
    public Page<Job> searchJobsWithPagination(String title, String location, Double minSalary, Double maxSalary, Pageable pageable) {
        return jobRepository.findJobsWithFilters(title, location, minSalary, maxSalary, pageable);
    }
}
