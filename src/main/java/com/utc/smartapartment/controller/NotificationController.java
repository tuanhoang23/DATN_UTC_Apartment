package com.utc.smartapartment.controller;


import com.utc.smartapartment.ApiResponse.ApiResponse;
import com.utc.smartapartment.dto.request.CreateNotificationDTO;
import com.utc.smartapartment.service.iNotificationService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/notiffication")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class NotificationController {

    iNotificationService notificationService;


    @PostMapping("send-notiffication")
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

}
