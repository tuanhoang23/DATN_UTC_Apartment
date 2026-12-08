package com.utc.smartapartment.dto.request;


import com.utc.smartapartment.Enum.NotificationType;
import com.utc.smartapartment.Enum.TagetNotificationType;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreateNotificationDTO {
     String title;

     String content;

     NotificationType notificationType;

     TagetNotificationType targetType;

     Long targetId;

     List<Long> targetIds;
}
