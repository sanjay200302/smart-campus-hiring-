package com.campus.placement.controller;

import com.campus.placement.dto.JobResponse;
import com.campus.placement.dto.RegisterRequest;
import com.campus.placement.model.Company;
import com.campus.placement.model.Job;
import com.campus.placement.service.CompanyService;
import com.campus.placement.service.JobService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/companies")
@CrossOrigin(origins = "*")
public class CompanyController {

    @Autowired
    private CompanyService companyService;

    @Autowired
    private JobService jobService;

    @PostMapping("/register")
    public ResponseEntity<Company> register(@Valid @RequestBody RegisterRequest registerRequest) {
        Company company = new Company();
        company.setName(registerRequest.getName());
        company.setEmail(registerRequest.getEmail());
        company.setPassword(registerRequest.getPassword());
        return ResponseEntity.ok(companyService.register(company));
    }

    @PostMapping("/login")
    public ResponseEntity<Company> login(@RequestBody Company loginRequest) {
        Company company = companyService.login(loginRequest.getEmail(), loginRequest.getPassword());
        if (company != null) {
            return ResponseEntity.ok(company);
        }
        return ResponseEntity.badRequest().build();
    }

    @PostMapping("/post-job")
    @PreAuthorize("hasRole('COMPANY')")
    public ResponseEntity<Job> postJob(@RequestBody Job job, Authentication authentication) {
        // Get company from authentication
        Company company = companyService.findByEmail(authentication.getName());
        job.setCompany(company);
        return ResponseEntity.ok(jobService.createJob(job));
    }

    @GetMapping("/my-jobs")
    @PreAuthorize("hasRole('COMPANY')")
    public ResponseEntity<List<JobResponse>> getMyJobs(Authentication authentication) {
        Company company = companyService.findByEmail(authentication.getName());
        List<Job> jobs = jobService.getJobsByCompany(company.getId());
        List<JobResponse> responses = jobs.stream().map(job -> {
            JobResponse response = new JobResponse();
            response.setId(job.getId());
            response.setTitle(job.getTitle());
            response.setDescription(job.getDescription());
            response.setLocation(job.getLocation());
            response.setSalary(job.getSalary());
            response.setCompanyName(job.getCompany().getName());
            return response;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }
}
