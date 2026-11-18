package com.utc.smartapartment.dto;


import com.utc.smartapartment.Enum.MaintenanceCategory;
import com.utc.smartapartment.Enum.MaintenancePriority;
import com.utc.smartapartment.Enum.MaintenanceStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MaintenanceRequestDTO {
     Long id;
     Long apartmentId;
     String apartmentCode;
     String buildingName;
     Long createdBy;
     String residentName;
     String phone;
     String title;
     String description;
     String imageUrl;
     MaintenanceCategory category;
     MaintenancePriority priority;
     MaintenanceStatus status;
     LocalDateTime createdAt;
     LocalDateTime completedAt;
}
