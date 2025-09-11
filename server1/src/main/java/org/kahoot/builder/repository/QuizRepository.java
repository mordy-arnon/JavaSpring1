package org.kahoot.builder.repository;

import org.kahoot.builder.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizRepository extends JpaRepository<Quiz, Long> {

    List<Quiz> findByIsActiveTrue();
    
    List<Quiz> findByOwnerIdAndIsActiveTrue(Long ownerId);
    
    boolean existsByIdAndOwnerId(Long id, Long ownerId);
}