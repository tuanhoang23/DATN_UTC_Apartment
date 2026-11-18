package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.dto.ExtraFeeDTO;
import com.utc.smartapartment.entity.Apartment;
import com.utc.smartapartment.entity.ExtraFee;
import com.utc.smartapartment.entity.Invoice;
import com.utc.smartapartment.entity.Resident;
import com.utc.smartapartment.exception.BusinessException;
import com.utc.smartapartment.mapper.ExtraFeeMapper;
import com.utc.smartapartment.repository.ApartmentRepository;
import com.utc.smartapartment.repository.ExtraFeeRepository;
import com.utc.smartapartment.repository.ResidentRepository;
import com.utc.smartapartment.service.iExtraFeeService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ExtraFeeServiceImpl implements iExtraFeeService {

    ExtraFeeRepository extraFeeRepository;
    ApartmentRepository apartmentRepository;
    ResidentRepository residentRepository;
    ExtraFeeMapper extraFeeMapper;

    @Transactional
    @Override
    public ExtraFeeDTO create(ExtraFeeDTO dto) {
        if (dto.getApartmentId() == null) {
            throw new BusinessException("Mã căn hộ không được để trống");
        }
        if (dto.getAmount() == null || dto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Số tiền chi phí phát sinh phải lớn hơn 0");
        }

        Apartment apartment = apartmentRepository.findById(dto.getApartmentId())
                .orElseThrow(() -> new BusinessException("Không tìm thấy căn hộ #" + dto.getApartmentId()));

        Resident resident = null;
        if (dto.getResidentId() != null) {
            resident = residentRepository.findById(dto.getResidentId()).orElse(null);
        }

        ExtraFee entity = ExtraFee.builder()
                .apartment(apartment)
                .resident(resident)
                .title(dto.getTitle() != null ? dto.getTitle() : "Chi phí phát sinh khác")
                .feeType(dto.getFeeType() != null ? dto.getFeeType() : "OTHER")
                .amount(dto.getAmount())
                .billingMonth(dto.getBillingMonth() != null ? dto.getBillingMonth() : LocalDate.now().withDayOfMonth(1))
                .status("PENDING")
                .note(dto.getNote())
                .createdAt(LocalDateTime.now())
                .build();

        ExtraFee saved = extraFeeRepository.save(entity);
        return extraFeeMapper.toDto(saved);
    }

    @Override
    public List<ExtraFeeDTO> getPendingByApartment(Long apartmentId, String month) {
        LocalDate[] range = resolveMonthRange(month);
        return extraFeeRepository.findPendingFees(apartmentId, range[0], range[1])
                .stream()
                .map(extraFeeMapper::toDto)
                .toList();
    }

    @Override
    public BigDecimal calculatePendingFee(Long apartmentId, String month) {
        if (apartmentId == null) return BigDecimal.ZERO;
        LocalDate[] range = resolveMonthRange(month);
        BigDecimal sum = extraFeeRepository.calculateTotalPendingFee(apartmentId, range[0], range[1]);
        return sum != null ? sum : BigDecimal.ZERO;
    }

    @Override
    public List<ExtraFeeDTO> getByInvoiceId(Long invoiceId) {
        return extraFeeRepository.findByInvoiceId(invoiceId)
                .stream()
                .map(extraFeeMapper::toDto)
                .toList();
    }

    @Transactional
    @Override
    public void markAsBilled(Long apartmentId, LocalDate startDate, LocalDate endDate, Invoice invoice) {
        List<ExtraFee> pendingList = extraFeeRepository.findPendingFees(apartmentId, startDate, endDate);
        LocalDateTime now = LocalDateTime.now();
        for (ExtraFee fee : pendingList) {
            fee.setStatus("BILLED");
            fee.setInvoice(invoice);
            fee.setBilledAt(now);
        }
        if (!pendingList.isEmpty()) {
            extraFeeRepository.saveAll(pendingList);
        }
    }

    @Transactional
    @Override
    public void cancel(Long id) {
        ExtraFee fee = extraFeeRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy khoản chi phí phát sinh #" + id));
        fee.setStatus("CANCELLED");
        extraFeeRepository.save(fee);
    }

    private LocalDate[] resolveMonthRange(String billingMonth) {
        LocalDate monthDate;
        try {
            if (billingMonth != null && !billingMonth.isBlank()) {
                String clean = billingMonth.trim();
                if (clean.length() == 7) {
                    monthDate = LocalDate.parse(clean + "-01");
                } else if (clean.contains("/")) {
                    String[] parts = clean.split("/");
                    if (parts.length >= 2) {
                        monthDate = LocalDate.of(Integer.parseInt(parts[1]), Integer.parseInt(parts[0]), 1);
                    } else {
                        monthDate = LocalDate.now();
                    }
                } else {
                    monthDate = LocalDate.parse(clean);
                }
            } else {
                monthDate = LocalDate.now();
            }
        } catch (Exception e) {
            monthDate = LocalDate.now();
        }

        LocalDate start = monthDate.withDayOfMonth(1);
        LocalDate end = monthDate.withDayOfMonth(monthDate.lengthOfMonth());
        return new LocalDate[]{start, end};
    }

}
