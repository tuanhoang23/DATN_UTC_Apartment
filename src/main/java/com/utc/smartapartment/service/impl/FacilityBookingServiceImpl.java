package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.entity.FacilityBooking;
import com.utc.smartapartment.repository.FacilityBookingRepository;
import com.utc.smartapartment.service.iFacilityBookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FacilityBookingServiceImpl implements iFacilityBookingService {
    private final FacilityBookingRepository repository;

    @Override
    public List<FacilityBooking> findAll() {
        return repository.findAll();
    }

    @Override
    public Optional<FacilityBooking> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public List<FacilityBooking> findByFacilityId(Long facilityId) {
        // Not directly provided by repository; using custom query if needed.
        return repository.findAll().stream()
                .filter(b -> b.getFacility() != null && b.getFacility().getId().equals(facilityId))
                .toList();
    }

    @Override
    public List<FacilityBooking> findByResidentId(Long residentId) {
        return repository.findAll().stream()
                .filter(b -> b.getResident() != null && b.getResident().getId().equals(residentId))
                .toList();
    }

    @Override
    public List<FacilityBooking> findByBookingDate(LocalDate bookingDate) {
        // Assuming repository has method; otherwise filter.
        return repository.findAll().stream()
                .filter(b -> b.getBookingDate() != null && b.getBookingDate().equals(bookingDate))
                .toList();
    }

    @Override
    public FacilityBooking save(FacilityBooking booking) {
        return repository.save(booking);
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}
