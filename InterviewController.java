package com.scheduler.controller;

import com.scheduler.dto.*;
import com.scheduler.model.*;
import com.scheduler.service.SchedulingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/interviews")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class InterviewController {
    
    private final SchedulingService schedulingService;
    
    @PostMapping("/schedule")
    public ResponseEntity<InterviewResponseDto> scheduleInterview(
            @Valid @RequestBody ScheduleInterviewRequestDto request) {
        
        Interview interview = schedulingService.scheduleInterview(
            mapToServiceRequest(request)
        );
        
        return ResponseEntity.ok(mapToResponseDto(interview));
    }
    
    @GetMapping("/available-slots")
    public ResponseEntity<List<TimeSlotDto>> getAvailableSlots(
            @RequestParam Long candidateId,
            @RequestParam List<Long> interviewerIds,
            @RequestParam String startTime,
            @RequestParam String endTime,
            @RequestParam(defaultValue = "60") int duration) {
        
        LocalDateTime start = LocalDateTime.parse(startTime);
        LocalDateTime end = LocalDateTime.parse(endTime);
        
        List<TimeSlot> slots = schedulingService.getAvailableSlots(
            candidateId, interviewerIds, start, end, duration
        );
        
        List<TimeSlotDto> response = slots.stream()
            .map(this::mapToTimeSlotDto)
            .toList();
            
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<InterviewResponseDto> getInterview(@PathVariable Long id) {
        // Implementation
        return ResponseEntity.ok(new InterviewResponseDto());
    }
    
    @PutMapping("/{id}/reschedule")
    public ResponseEntity<InterviewResponseDto> rescheduleInterview(
            @PathVariable Long id,
            @Valid @RequestBody RescheduleRequestDto request) {
        // Implementation
        return ResponseEntity.ok(new InterviewResponseDto());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelInterview(@PathVariable Long id) {
        // Implementation
        return ResponseEntity.ok().build();
    }
    
    // Mapping methods
    private ScheduleInterviewRequest mapToServiceRequest(ScheduleInterviewRequestDto dto) {
        // Implementation
        return new ScheduleInterviewRequest();
    }
    
    private InterviewResponseDto mapToResponseDto(Interview interview) {
        // Implementation
        return new InterviewResponseDto();
    }
    
    private TimeSlotDto mapToTimeSlotDto(TimeSlot slot) {
        // Implementation
        return new TimeSlotDto();
    }
}