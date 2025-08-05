package com.scheduler.service;

import com.scheduler.model.*;
import com.scheduler.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@TestPropertySource(locations = "classpath:application-test.properties")
class SchedulingServiceTest {
    
    @MockBean
    private CalendarService calendarService;
    
    @MockBean
    private InterviewRepository interviewRepository;
    
    @MockBean
    private EmailService emailService;
    
    private SchedulingService schedulingService;
    
    @BeforeEach
    void setUp() {
        schedulingService = new SchedulingService(
            calendarService, interviewRepository, null, emailService, null
        );
    }
    
    @Test
    void testScheduleInterview_Success() {
        // Given
        User candidate = createTestUser("candidate@test.com", Role.CANDIDATE);
        User interviewer = createTestUser("interviewer@test.com", Role.INTERVIEWER);
        
        ScheduleInterviewRequest request = new ScheduleInterviewRequest();
        request.setTitle("Technical Interview");
        request.setCandidate(candidate);
        request.setInterviewers(Arrays.asList(interviewer));
        request.setDuration(60);
        request.setPreferredStartTime(LocalDateTime.now().plusDays(1));
        request.setPreferredEndTime(LocalDateTime.now().plusDays(7));
        
        TimeSlot availableSlot = new TimeSlot();
        availableSlot.setStartTime(LocalDateTime.now().plusDays(2));
        availableSlot.setEndTime(LocalDateTime.now().plusDays(2).plusMinutes(60));
        availableSlot.setAvailableInterviewers(Arrays.asList(interviewer));
        
        when(calendarService.findAvailableSlots(any(), any(), any(), anyInt()))
            .thenReturn(Arrays.asList(availableSlot));
        
        Interview savedInterview = new Interview();
        savedInterview.setId(1L);
        when(interviewRepository.save(any(Interview.class))).thenReturn(savedInterview);
        
        // When
        Interview result = schedulingService.scheduleInterview(request);
        
        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(emailService).sendInterviewConfirmation(any(Interview.class));
    }
    
    @Test
    void testScheduleInterview_NoAvailableSlots() {
        // Given
        ScheduleInterviewRequest request = new ScheduleInterviewRequest();
        // ... setup request
        
        when(calendarService.findAvailableSlots(any(), any(), any(), anyInt()))
            .thenReturn(Arrays.asList());
        
        // When & Then
        assertThrows(RuntimeException.class, () -> {
            schedulingService.scheduleInterview(request);
        });
    }
    
    private User createTestUser(String email, Role role) {
        User user = new User();
        user.setEmail(email);
        user.setRole(role);
        user.setTimezone("Asia/Kolkata");
        return user;
    }
}