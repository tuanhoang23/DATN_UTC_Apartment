package com.utc.smartapartment.mapper;


import com.utc.smartapartment.dto.NotificationDTO;
import com.utc.smartapartment.entity.Invoice;
import com.utc.smartapartment.entity.Notification;
import com.utc.smartapartment.entity.NotificationUser;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface NotificationMapper {

    @Mapping(source = "createdBy.id", target = "createdBy")
    NotificationDTO toDto(Notification notification);

    @Mapping(target = "createdBy", ignore = true)
    Notification toEntity(NotificationDTO dto);

    @Mapping(source = "notification.id", target = "id")
    @Mapping(source = "notification.title", target = "title")
    @Mapping(source = "notification.content", target = "content")
    @Mapping(source = "notification.notificationType", target = "notificationType")
    @Mapping(source = "notification.targetType", target = "targetType")
    @Mapping(source = "notification.targetId", target = "targetId")
    @Mapping(source = "notification.createdAt", target = "createdAt")
    @Mapping(source = "isRead", target = "isRead")
    @Mapping(source = "readAt", target = "readAt")
    NotificationDTO toDto(NotificationUser notificationUser);
}
