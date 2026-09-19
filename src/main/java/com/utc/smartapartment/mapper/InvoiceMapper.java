package com.utc.smartapartment.mapper;


import com.utc.smartapartment.dto.InvoiceDTO;
import com.utc.smartapartment.dto.WaterRecordDTO;
import com.utc.smartapartment.entity.Invoice;
import com.utc.smartapartment.entity.WaterRecord;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface InvoiceMapper {

    @Mapping(source = "apartment.id", target = "apartmentId")
    public InvoiceDTO toDto(Invoice invoice);

    @Mapping(target = "apartment", ignore = true)
    public Invoice toEntity(InvoiceDTO invoiceDTO);
}
