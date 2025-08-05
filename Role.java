// Role.java
package com.smartscheduler.enums;

public enum Role {
    ADMIN,
    INTERVIEWER,
    CANDIDATE,
    HR
}

// InterviewStatus.java
package com.smartscheduler.enums;

public enum InterviewStatus {
    SCHEDULED,
    CONFIRMED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED,
    RESCHEDULED
}

// NotificationType.java
package com.smartscheduler.enums;

public enum NotificationType {
    EMAIL,
    SMS,
    PUSH_NOTIFICATION,
    WEBHOOK
}