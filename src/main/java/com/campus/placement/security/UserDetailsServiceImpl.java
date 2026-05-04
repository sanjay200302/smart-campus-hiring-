package com.campus.placement.security;

import com.campus.placement.model.Company;
import com.campus.placement.model.Student;
import com.campus.placement.repository.CompanyRepository;
import com.campus.placement.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // First try to find as student
        Student student = studentRepository.findByEmail(email);
        if (student != null) {
            return new UserPrincipal(student.getId(), student.getEmail(), student.getPassword(), student.getRole());
        }

        // Then try as company
        Company company = companyRepository.findByEmail(email);
        if (company != null) {
            return new UserPrincipal(company.getId(), company.getEmail(), company.getPassword(), company.getRole());
        }

        throw new UsernameNotFoundException("User not found with email: " + email);
    }
}