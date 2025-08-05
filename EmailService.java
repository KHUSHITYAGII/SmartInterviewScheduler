package com.scheduler.service;

import com.scheduler.model.Interview;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {
    
    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;
    
    public void sendInterviewConfirmation(Interview interview) {
        try {
            // Send to candidate
            sendEmailToCandidate(interview);
            
            // Send to interviewers
            interview.getInterviewers().forEach(interviewer -> 
                sendEmailToInterviewer(interview, interviewer)
            );
            
            log.info("Interview confirmation emails sent for interview ID: {}", 
                    interview.getId());
                    
        } catch (Exception e) {
            log.error("Failed to send interview confirmation emails", e);
        }
    }
    
    private void sendEmailToCandidate(Interview interview) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        
        helper.setTo(interview.getCandidate().getEmail());
        helper.setSubject("Interview Scheduled: " + interview.getTitle());
        
        Context context = new Context();
        context.setVariable("candidateName", interview.getCandidate().getName());
        context.setVariable("interviewTitle", interview.getTitle());
        context.setVariable("interviewDate", 
            interview.getScheduledTime().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")));
        context.setVariable("interviewTime", 
            interview.getScheduledTime().format(DateTimeFormatter.ofPattern("hh:mm a")));
        context.setVariable("duration", interview.getDuration() + " minutes");
        context.setVariable("location", getLocationInfo(interview));
        context.setVariable("meetingLink", interview.getMeetingLink());
        context.setVariable("candidateEmail", interview.getCandidate().getEmail());
        
        String htmlContent = templateEngine.process("interviewer-notification", context);
        helper.setText(htmlContent, true);
        
        mailSender.send(message);
    }
    
    private String getInterviewerNames(Interview interview) {
        return interview.getInterviewers().stream()
            .map(com.scheduler.model.User::getName)
            .reduce((a, b) -> a + ", " + b)
            .orElse("TBD");
    }
    
    private String getLocationInfo(Interview interview) {
        if (interview.getRoom() != null) {
            return interview.getRoom().getName() + " - " + interview.getRoom().getLocation();
        }
        return "Virtual Meeting";
    }
    
    public void sendReschedulingNotification(Interview interview) {
        // Implementation for rescheduling emails
        log.info("Sending rescheduling notification for interview ID: {}", interview.getId());
    }
    
    public void sendCancellationNotification(Interview interview) {
        // Implementation for cancellation emails
        log.info("Sending cancellation notification for interview ID: {}", interview.getId());
    }
}