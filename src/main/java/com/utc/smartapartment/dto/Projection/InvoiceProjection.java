package com.utc.smartapartment.dto.Projection;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public interface InvoiceProjection {

    Long getId();
    String getInvoiceCode();
    Long getApartmentId();
    String getApartmentCode();
    String getBuildingName();
    String getResidentName();
    String getPhone();
    LocalDate getBillingMonth();
    LocalDate getDueDate();
    BigDecimal getServiceFee();
    BigDecimal getParkingFee();
    BigDecimal getElectricityFee();
    BigDecimal getWaterFee();
    BigDecimal getFacilityFee();
    BigDecimal getOtherFee();
    BigDecimal getTotalAmount();
    BigDecimal getPaidAmount();
    BigDecimal getRemainingAmount();
    String getStatus();
    String getPaymentMethod();
    LocalDateTime getPaidAt();
}
