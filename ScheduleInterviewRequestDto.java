package com.scheduler.dto;

import lombok.Data;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ScheduleInterviewRequestDto {
    
    @NotBlank(message = "Interview title is required")
    private String title;
    
    private String description;
    
    @NotNull(message = "Candidate ID is required")
    private Long candidateId;
    
    @NotEmpty(message = "At least one interviewer is required")
    private List<Long> interviewerIds;
    
    @NotNull(message = "Preferred start time is required")
    private LocalDateTime preferredStartTime;
    
    @NotNull(message = "Preferred end time is required")
    private LocalDateTime preferredEndTime;
    
    @Min(value = 15, message = "Duration must be at least 15 minutes")
    @Max(value = 480, message = "Duration cannot exceed 8 hours")
    private int duration = 60; // Default 1 hour
    
    private String candidateTimezone = "UTC";
    
    private boolean requirePhysicalRoom = false;
    
    private String specialRequirements;
}