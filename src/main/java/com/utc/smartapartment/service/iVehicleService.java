package com.utc.smartapartment.service;

import com.utc.smartapartment.Enum.VehicleStatus;
import com.utc.smartapartment.Enum.VehicleType;
import com.utc.smartapartment.dto.VehicleDTO;
import com.utc.smartapartment.entity.Vehicle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface iVehicleService {
    VehicleDTO registerVehicle(VehicleDTO dto);
    VehicleDTO createByAdmin(VehicleDTO dto);
    VehicleDTO update(Long id, VehicleDTO dto);
    VehicleDTO getById(Long id);
    List<VehicleDTO> getMyVehicles();
    List<VehicleDTO> getByApartmentId(Long apartmentId);
    Page<VehicleDTO> getAllVehicles(String keyword,VehicleType vehicleType, VehicleStatus status, Long apartmentId, Pageable pageable);
    void changeStatus(Long id, VehicleStatus status);
    void delete(Long id);
    public BigDecimal calculateMonthlyParkingFee(Long apartmentId);
}