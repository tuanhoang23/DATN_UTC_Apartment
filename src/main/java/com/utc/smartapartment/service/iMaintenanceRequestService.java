package com.utc.smartapartment.service;

import com.utc.smartapartment.Enum.MaintenancePriority;
import com.utc.smartapartment.Enum.MaintenanceStatus;
import com.utc.smartapartment.dto.MaintenanceRequestDTO;

import java.util.List;

public interface iMaintenanceRequestService {
    MaintenanceRequestDTO create(MaintenanceRequestDTO dto);
    List<MaintenanceRequestDTO> getMyRequests();
    MaintenanceRequestDTO getDetail(Long id);
    MaintenanceRequestDTO cancel(Long id);
    List<MaintenanceRequestDTO> getAll();
    List<MaintenanceRequestDTO> getByStatus(MaintenanceStatus status);
    List<MaintenanceRequestDTO> filterByPriority(MaintenancePriority priority);
    MaintenanceRequestDTO approve(Long id);
    MaintenanceRequestDTO reject(Long id);
    MaintenanceRequestDTO startProgress(Long id);
    MaintenanceRequestDTO complete(Long id);
    void delete(Long id);
}
