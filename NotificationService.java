package com.scheduler.service;

import com.scheduler.dto.NotificationDto;
import com.scheduler.model.Interview;
import com.scheduler.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {
    
    private final SimpMessagingTemplate messagingTemplate;
    
    public void notifyInterviewScheduled(Interview interview) {
        NotificationDto notification = NotificationDto.builder()
            .type("INTERVIEW_SCHEDULED")
            .title("Interview Scheduled")
            .message(String.format("Interview with %s scheduled for %s", 
                interview.getCandidate().getName(),
                interview.getScheduledTime().format(DateTimeFormatter.ofPattern("MMM dd, hh:mm a"))))
            .interviewId(interview.getId())
            .timestamp(LocalDateTime.now())
            .build();
        
        // Notify candidate
        sendToUser(interview.getCandidate().getEmail(), notification);
        
        // Notify all interviewers
        interview.getInterviewers().forEach(interviewer -> 
            sendToUser(interviewer.getEmail(), notification)
        );
        
        // Notify the person who scheduled it
        sendToUser(interview.getScheduledBy().getEmail(), notification);
        
        log.info("Real-time notifications sent for interview ID: {}", interview.getId());
    }
    
    public void notifyScheduleConflict(String userEmail, Interview conflictingInterview) {
        NotificationDto notification = NotificationDto.builder()
            .type("SCHEDULE_CONFLICT")
            .title("Schedule Conflict Detected")
            .message("Potential conflict with your existing meeting")
            .interviewId(conflictingInterview.getId())
            .timestamp(LocalDateTime.now())
            .build();
        
        sendToUser(userEmail, notification);
    }
    
    public void notifyInterviewReminder(Interview interview, int minutesBefore) {
        NotificationDto notification = NotificationDto.builder()
            .type("INTERVIEW_REMINDER")
            .title("Interview Reminder")
            .message(String.format("Interview with %s starts in %d minutes", 
                interview.getCandidate().getName(), minutesBefore))
            .interviewId(interview.getId())
            .timestamp(LocalDateTime.now())
            .build();
        
        // Send to all participants
        sendToUser(interview.getCandidate().getEmail(), notification);
        interview.getInterviewers().forEach(interviewer -> 
            sendToUser(interviewer.getEmail(), notification)
        );
    }
    
    private void sendToUser(String userEmail, NotificationDto notification) {
        try {
            messagingTemplate.convertAndSendToUser(
                userEmail, 
                "/queue/notifications", 
                notification
            );
        } catch (Exception e) {
            log.error("Failed to send notification to user: " + userEmail, e);
        }
    }
}