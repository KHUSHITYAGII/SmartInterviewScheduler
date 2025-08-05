package com.scheduler.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false, unique = true)
    private String email;
    
    @Column(nullable = false)
    private String password;
    
    @Enumerated(EnumType.STRING)
    private Role role; // HR, INTERVIEWER, CANDIDATE
    
    private String timezone; // e.g., "Asia/Kolkata"
    
    private String calendarId; // Google Calendar ID
    
    @Column(name = "google_access_token")
    private String googleAccessToken;
    
    @Column(name = "google_refresh_token")
    private String googleRefreshToken;
    
    private String workingHoursStart; // "09:00"
    private String workingHoursEnd;   // "18:00"
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}

enum Role {
    HR, INTERVIEWER, CANDIDATE
}