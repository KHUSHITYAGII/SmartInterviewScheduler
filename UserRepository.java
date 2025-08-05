package com.smartscheduler.repository;

import com.smartscheduler.entity.User;
import com.smartscheduler.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);
    
    List<User> findByRole(Role role);
    
    @Query("SELECT u FROM User u WHERE u.role = :role AND u.id NOT IN " +
           "(SELECT i.interviewer.id FROM Interview i WHERE " +
           "i.startTime <= :endTime AND i.endTime >= :startTime)")
    List<User> findAvailableInterviewers(@Param("role") Role role, 
                                       @Param("startTime") java.time.LocalDateTime startTime,
                                       @Param("endTime") java.time.LocalDateTime endTime);
    
    boolean existsByEmail(String email);
}