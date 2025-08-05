package com.scheduler.dto;

import lombok.Data;
import lombok.Builder;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class TimeSlotDto {
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private List<UserDto> availableInterviewers;
    private RoomDto availableRoom;
    private String displayText; // "March 15, 2024 at 2:00 PM IST"
    private boolean isRecommended;
    private String timezone;
}