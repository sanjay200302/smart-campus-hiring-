package com.campus.placement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.campus.placement.model.Company;
import java.util.Optional;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {
    Company findByEmail(String email);
    
    Optional<Company> findByVerificationToken(String token);
    
    Optional<Company> findByEmailAndIsVerifiedTrue(String email);
}
