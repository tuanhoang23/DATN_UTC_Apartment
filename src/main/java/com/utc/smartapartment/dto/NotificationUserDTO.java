package com.utc.smartapartment.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

/**
 * DTO cho bảng `notification_users`.
 */
@Getter
@Setter
@NoArgsConstructor
public class NotificationUserDTO {
    private Long id;
    private Long notificationId;
    private Long userId;
    private Boolean isRead;
    private LocalDateTime readAt;
}
