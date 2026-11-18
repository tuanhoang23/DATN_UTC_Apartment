package com.utc.smartapartment.service;

import com.utc.smartapartment.dto.ExtraFeeDTO;
import com.utc.smartapartment.entity.Invoice;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface iExtraFeeService {
    ExtraFeeDTO create(ExtraFeeDTO dto);
    List<ExtraFeeDTO> getPendingByApartment(Long apartmentId, String month);
    BigDecimal calculatePendingFee(Long apartmentId, String month);
    List<ExtraFeeDTO> getByInvoiceId(Long invoiceId);
    void markAsBilled(Long apartmentId, LocalDate startDate, LocalDate endDate, Invoice invoice);
    void cancel(Long id);
}
