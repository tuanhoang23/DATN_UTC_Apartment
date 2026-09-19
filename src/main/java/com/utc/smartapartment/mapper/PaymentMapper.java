package com.utc.smartapartment.mapper;


import com.utc.smartapartment.dto.InvoiceDTO;
import com.utc.smartapartment.dto.PaymentDTO;
import com.utc.smartapartment.entity.Invoice;
import com.utc.smartapartment.entity.Payment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface PaymentMapper {

    @Mapping(source = "invoice.id", target = "invoiceId")
    public PaymentDTO toDto(Payment payment);

    @Mapping(target = "invoice", ignore = true)
    public Payment toEntity(PaymentDTO paymentDTO);
}
