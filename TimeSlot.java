package com.scheduler.model;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TimeSlot {
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private List<User> availableInterviewers;
    private Room availableRoom;
    private String timezone;
    
    public boolean isValidSlot() {
        return startTime != null && endTime != null && 
               startTime.isBefore(endTime) && 
               availableInterviewers != null && !availableInterviewers.isEmpty();
    }
}