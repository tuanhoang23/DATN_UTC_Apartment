package com.utc.smartapartment.service;

import com.utc.smartapartment.dto.FacilityBookingDTO;
import com.utc.smartapartment.entity.FacilityBooking;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface iFacilityBookingService {
    List<FacilityBooking> findAll();
    Optional<FacilityBooking> findById(Long id);
    List<FacilityBooking> findByFacilityId(Long facilityId);
    List<FacilityBooking> findByResidentId(Long residentId);
    List<FacilityBooking> findByBookingDate(LocalDate bookingDate);
    FacilityBooking save(FacilityBooking booking);
    void deleteById(Long id);

    List<FacilityBookingDTO> getMyBookings();
    FacilityBookingDTO createBooking(FacilityBookingDTO dto);
    void cancelBooking(Long id);
    List<FacilityBookingDTO> getAllBookings();
    void changeBookingStatus(Long id, String status);
    List<FacilityBookingDTO> getBusySlots(Long facilityId, LocalDate date);
}