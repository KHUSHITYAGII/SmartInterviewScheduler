package com.scheduler.service;

import com.scheduler.model.*;
import com.scheduler.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SchedulingService {
    
    private final CalendarService calendarService;
    private final InterviewRepository interviewRepository;
    private final RoomRepository roomRepository;
    private final EmailService emailService;
    private final NotificationService notificationService;
    
    @Transactional
    public Interview scheduleInterview(ScheduleInterviewRequest request) {
        log.info("Scheduling interview for candidate: {}", request.getCandidateEmail());
        
        // 1. Find available time slots
        List<TimeSlot> availableSlots = findAvailableSlots(request);
        
        if (availableSlots.isEmpty()) {
            throw new RuntimeException("No available slots found for the requested time range");
        }
        
        // 2. Select best slot (earliest available)
        TimeSlot selectedSlot = selectBestSlot(availableSlots, request);
        
        // 3. Book meeting room
        Room room = bookMeetingRoom(selectedSlot, request.getDuration());
        
        // 4. Create interview record
        Interview interview = createInterviewRecord(request, selectedSlot, room);
        
        // 5. Create calendar events
        calendarService.createCalendarEvent(interview);
        
        // 6. Send confirmation emails
        emailService.sendInterviewConfirmation(interview);
        
        // 7. Send real-time notifications
        notificationService.notifyInterviewScheduled(interview);
        
        log.info("Interview scheduled successfully with ID: {}", interview.getId());
        return interview;
    }
    
    private List<TimeSlot> findAvailableSlots(ScheduleInterviewRequest request) {
        // Convert request times to proper timezone
        LocalDateTime startRange = request.getPreferredStartTime();
        LocalDateTime endRange = request.getPreferredEndTime();
        
        return calendarService.findAvailableSlots(
            request.getInterviewers(),
            startRange,
            endRange,
            request.getDuration()
        );
    }
    
    private TimeSlot selectBestSlot(List<TimeSlot> slots, ScheduleInterviewRequest request) {
        // Smart slot selection algorithm
        return slots.stream()
            .filter(slot -> isWithinWorkingHours(slot, request.getInterviewers()))
            .filter(slot -> isReasonableTime(slot, request.getCandidateTimezone()))
            .min(Comparator.comparing(TimeSlot::getStartTime))
            .orElse(slots.get(0)); // Fallback to first available
    }
    
    private boolean isWithinWorkingHours(TimeSlot slot, List<User> interviewers) {
        return interviewers.stream().allMatch(interviewer -> {
            LocalDateTime slotInUserTz = convertToUserTimezone(
                slot.getStartTime(), interviewer.getTimezone()
            );
            
            int hour = slotInUserTz.getHour();
            return hour >= 9 && hour <= 17; // Basic working hours check
        });
    }
    
    private boolean isReasonableTime(TimeSlot slot, String candidateTimezone) {
        LocalDateTime slotInCandidateTz = convertToUserTimezone(
            slot.getStartTime(), candidateTimezone
        );
        
        int hour = slotInCandidateTz.getHour();
        return hour >= 8 && hour <= 20; // Reasonable hours for candidate
    }
    
    private Room bookMeetingRoom(TimeSlot slot, int duration) {
        List<Room> availableRooms = roomRepository.findAvailableRooms(
            slot.getStartTime(),
            slot.getEndTime()
        );
        
        if (availableRooms.isEmpty()) {
            log.warn("No physical rooms available, scheduling as virtual meeting");
            return null; // Virtual meeting
        }
        
        return availableRooms.get(0); // Select first available room
    }
    
    private Interview createInterviewRecord(ScheduleInterviewRequest request, 
                                          TimeSlot selectedSlot, Room room) {
        Interview interview = new Interview();
        interview.setTitle(request.getTitle());
        interview.setDescription(request.getDescription());
        interview.setCandidate(request.getCandidate());
        interview.setInterviewers(selectedSlot.getAvailableInterviewers());
        interview.setScheduledBy(request.getScheduledBy());
        interview.setScheduledTime(selectedSlot.getStartTime());
        interview.setDuration(request.getDuration());
        interview.setRoom(room);
        interview.setStatus(InterviewStatus.SCHEDULED);
        
        if (room == null) {
            interview.setMeetingLink(generateMeetingLink());
        }
        
        return interviewRepository.save(interview);
    }
    
    private String generateMeetingLink() {
        // Integration with Google Meet API or Zoom API
        return "https://meet.google.com/" + UUID.randomUUID().toString();
    }
    
    private LocalDateTime convertToUserTimezone(LocalDateTime dateTime, String timezone) {
        return dateTime.atZone(ZoneId.systemDefault())
                      .withZoneSameInstant(ZoneId.of(timezone))
                      .toLocalDateTime();
    }
    
    public List<TimeSlot> getAvailableSlots(Long candidateId, List<Long> interviewerIds, 
                                           LocalDateTime startRange, LocalDateTime endRange,
                                           int duration) {
        // Public method for API endpoint
        ScheduleInterviewRequest request = new ScheduleInterviewRequest();
        request.setPreferredStartTime(startRange);
        request.setPreferredEndTime(endRange);
        request.setDuration(duration);
        // ... set other fields
        
        return findAvailableSlots(request);
    }
}