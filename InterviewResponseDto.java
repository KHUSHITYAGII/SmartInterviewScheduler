package com.scheduler.dto;

import lombok.Data;
import lombok.Builder;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class InterviewResponseDto {
    private Long id;
    private String title;
    private String description;
    private UserDto candidate;
    private List<UserDto> interviewers;
    private UserDto scheduledBy;
    private LocalDateTime scheduledTime;
    private int duration;
    private RoomDto room;
    private String status;
    private String meetingLink;
    private LocalDateTime createdAt;
    private String timezoneDisplayText;
}