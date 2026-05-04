package com.campus.placement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.campus.placement.model.Student;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Student findByEmail(String email);
    
    Optional<Student> findByVerificationToken(String token);
    
    Optional<Student> findByEmailAndIsVerifiedTrue(String email);
}

