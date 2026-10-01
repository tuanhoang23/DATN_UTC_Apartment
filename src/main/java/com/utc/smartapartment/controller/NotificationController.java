package com.utc.smartapartment.controller;


import com.utc.smartapartment.ApiResponse.ApiResponse;
import com.utc.smartapartment.dto.NotificationDTO;
import com.utc.smartapartment.dto.request.CreateNotificationDTO;
import com.utc.smartapartment.service.iNotificationService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/notification")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class NotificationController {

    iNotificationService notificationService;


    @PostMapping("send-notification")
    public ResponseEntity<ApiResponse<CreateNotificationDTO>> createNotification(
            @RequestBody CreateNotificationDTO dto
    ) {

        notificationService.createNotification(dto);
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Gửi thông báo thành công",
                        null
                )
        );
    }

    @PutMapping("/get-all")
    public ResponseEntity<ApiResponse<List<NotificationDTO>>> getAllNotification() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Đọc thông báo thành công",
                        notificationService.getMyNotifications()
                )
        );
    }

    @GetMapping("unread")
    public ResponseEntity<ApiResponse<Long>> unreadNotification() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy thông báo chưa đọc thành công",
                        notificationService.countUnread()
                )
        );
    }

    @PutMapping("/{notificationId}/read")
    public ResponseEntity<ApiResponse<NotificationDTO>> markAsRead(
            @PathVariable Long notificationId
    ) {
    // lấy id của notificationuser
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Đánh dấu thông báo đã đọc thành công",
                        notificationService.markAsRead(notificationId)
                )
        );
    }

    @PutMapping("/read-all")
    public ResponseEntity<ApiResponse<Void>> markReadAll() {

        notificationService.readAll();

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Đánh dấu tất cả thông báo đã đọc thành công",
                        null
                )
        );
    }

    @GetMapping("/{notificationId}")
    public ResponseEntity<ApiResponse<NotificationDTO>> getDetail(
            @PathVariable Long notificationId
    ) {
    // lấy id của notificationuser
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy chi tiết thông báo thành công",
                        notificationService
                                .getNotificationDetail(notificationId)
                )
        );
    }

}
