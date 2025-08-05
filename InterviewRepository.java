package com.scheduler.repository;

import com.scheduler.model.Interview;
import com.scheduler.model.InterviewStatus;
import com.scheduler.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface InterviewRepository extends JpaRepository<Interview, Long> {
    
    List<Interview> findByCandidate(User candidate);
    
    List<Interview> findByScheduledBy(User scheduledBy);
    
    @Query("SELECT i FROM Interview i JOIN i.interviewers interviewer WHERE interviewer = :interviewer")
    List<Interview> findByInterviewer(@Param("interviewer") User interviewer);
    
    @Query("SELECT i FROM Interview i WHERE i.scheduledTime BETWEEN :start AND :end")
    List<Interview> findByScheduledTimeBetween(
        @Param("start") LocalDateTime start, 
        @Param("end") LocalDateTime end
    );
    
    @Query("SELECT i FROM Interview i JOIN i.interviewers interviewer " +
           "WHERE interviewer = :interviewer AND i.scheduledTime BETWEEN :start AND :end")
    List<Interview> findConflictingInterviews(
        @Param("interviewer") User interviewer,
        @Param("start") LocalDateTime start,
        @Param("end") LocalDateTime end
    );
    
    List<Interview> findByStatus(InterviewStatus status);
    
    @Query("SELECT i FROM Interview i WHERE i.scheduledTime < :reminderTime " +
           "AND i.scheduledTime > :now AND i.status = 'SCHEDULED'")
    List<Interview> findInterviewsNeedingReminder(
        @Param("reminderTime") LocalDateTime reminderTime,
        @Param("now") LocalDateTime now
    );
}