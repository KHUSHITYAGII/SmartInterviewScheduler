package com.scheduler.service;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.services.calendar.Calendar;
import com.google.api.services.calendar.model.*;
import com.scheduler.model.User;
import com.scheduler.model.TimeSlot;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CalendarService {
    
    private final Calendar.Builder calendarBuilder;
    
    public List<TimeSlot> findAvailableSlots(
            List<User> interviewers, 
            LocalDateTime startRange, 
            LocalDateTime endRange,
            int durationMinutes) {
        
        List<TimeSlot> availableSlots = new ArrayList<>();
        
        try {
            // Get busy times for all interviewers
            Map<User, List<TimePeriod>> busyTimes = new HashMap<>();
            
            for (User interviewer : interviewers) {
                List<TimePeriod> busy = getBusyTimes(interviewer, startRange, endRange);
                busyTimes.put(interviewer, busy);
            }
            
            // Find common free slots
            LocalDateTime current = startRange;
            while (current.isBefore(endRange.minusMinutes(durationMinutes))) {
                LocalDateTime slotEnd = current.plusMinutes(durationMinutes);
                
                List<User> availableInterviewers = interviewers.stream()
                    .filter(interviewer -> isUserFree(interviewer, current, slotEnd, busyTimes))
                    .collect(Collectors.toList());
                
                if (availableInterviewers.size() >= interviewers.size()) {
                    TimeSlot slot = new TimeSlot();
                    slot.setStartTime(current);
                    slot.setEndTime(slotEnd);
                    slot.setAvailableInterviewers(availableInterviewers);
                    availableSlots.add(slot);
                }
                
                current = current.plusMinutes(30); // Check every 30 minutes
            }
            
        } catch (Exception e) {
            log.error("Error finding available slots", e);
        }
        
        return availableSlots;
    }
    
    private List<TimePeriod> getBusyTimes(User user, LocalDateTime start, LocalDateTime end) {
        try {
            Calendar calendar = getCalendarService(user);
            
            FreeBusyRequest request = new FreeBusyRequest();
            request.setTimeMin(convertToDateTime(start, user.getTimezone()));
            request.setTimeMax(convertToDateTime(end, user.getTimezone()));
            
            List<FreeBusyRequestItem> items = Arrays.asList(
                new FreeBusyRequestItem().setId(user.getEmail())
            );
            request.setItems(items);
            
            FreeBusyResponse response = calendar.freebusy().query(request).execute();
            
            return response.getCalendars().get(user.getEmail())
                .getBusy().stream()
                .map(period -> new TimePeriod(
                    convertFromDateTime(period.getStart(), user.getTimezone()),
                    convertFromDateTime(period.getEnd(), user.getTimezone())
                ))
                .collect(Collectors.toList());
                
        } catch (Exception e) {
            log.error("Error getting busy times for user: " + user.getEmail(), e);
            return Collections.emptyList();
        }
    }
    
    private boolean isUserFree(User user, LocalDateTime start, LocalDateTime end, 
                              Map<User, List<TimePeriod>> busyTimes) {
        List<TimePeriod> userBusyTimes = busyTimes.get(user);
        
        return userBusyTimes.stream()
            .noneMatch(busy -> 
                (start.isBefore(busy.getEnd()) && end.isAfter(busy.getStart()))
            );
    }
    
    public Event createCalendarEvent(com.scheduler.model.Interview interview) {
        try {
            Event event = new Event()
                .setSummary(interview.getTitle())
                .setDescription(interview.getDescription());
            
            // Set start and end time
            DateTime startDateTime = convertToDateTime(
                interview.getScheduledTime(), 
                interview.getCandidate().getTimezone()
            );
            DateTime endDateTime = convertToDateTime(
                interview.getScheduledTime().plusMinutes(interview.getDuration()),
                interview.getCandidate().getTimezone()
            );
            
            event.setStart(new EventDateTime().setDateTime(startDateTime));
            event.setEnd(new EventDateTime().setDateTime(endDateTime));
            
            // Add attendees
            List<EventAttendee> attendees = new ArrayList<>();
            attendees.add(new EventAttendee().setEmail(interview.getCandidate().getEmail()));
            
            interview.getInterviewers().forEach(interviewer -> 
                attendees.add(new EventAttendee().setEmail(interviewer.getEmail()))
            );
            
            event.setAttendees(attendees);
            
            // Create event in primary calendar
            Calendar calendar = getCalendarService(interview.getScheduledBy());
            return calendar.events().insert("primary", event).execute();
            
        } catch (Exception e) {
            log.error("Error creating calendar event", e);
            throw new RuntimeException("Failed to create calendar event", e);
        }
    }
    
    private Calendar getCalendarService(User user) throws Exception {
        // Create credential using user's stored tokens
        Credential credential = createCredential(user);
        return calendarBuilder.setHttpRequestInitializer(credential).build();
    }
    
    private Credential createCredential(User user) {
        // Implementation for creating Google OAuth2 credential
        // This would use the stored access/refresh tokens
        return null; // Simplified for brevity
    }
    
    private DateTime convertToDateTime(LocalDateTime localDateTime, String timezone) {
        return new DateTime(
            Date.from(localDateTime.atZone(ZoneId.of(timezone)).toInstant())
        );
    }
    
    private LocalDateTime convertFromDateTime(DateTime dateTime, String timezone) {
        return LocalDateTime.ofInstant(
            new Date(dateTime.getValue()).toInstant(),
            ZoneId.of(timezone)
        );
    }
    
    // Helper class for time periods
    @lombok.Data
    @lombok.AllArgsConstructor
    private static class TimePeriod {
        private LocalDateTime start;
        private LocalDateTime end;
    }
}