package com.scheduler.dto;

import lombok.Data;
import lombok.Builder;
import java.time.LocalDateTime;

@Data
@Builder
public class NotificationDto {
    private String type;
    private String title;
    private String message;
    private Long interviewId;
    private LocalDateTime timestamp;
    private boolean isRead = false;
    private String actionUrl;
}