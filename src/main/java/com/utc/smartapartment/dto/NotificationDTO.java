package com.utc.smartapartment.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;


@Getter
@Setter
@NoArgsConstructor
public class NotificationDTO {
    private Long id;
    private String title;
    private String content;
    private String notificationType;
    private String targetType;
    private Long targetId;
    private Long createdBy; // user id
    private Boolean isRead;
    private LocalDateTime readAt;
    private LocalDateTime createdAt;
}
