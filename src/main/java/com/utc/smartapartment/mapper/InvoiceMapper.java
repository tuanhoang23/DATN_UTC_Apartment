package com.utc.smartapartment.mapper;


import com.utc.smartapartment.dto.InvoiceDTO;
import com.utc.smartapartment.dto.Projection.InvoiceProjection;
import com.utc.smartapartment.dto.WaterRecordDTO;
import com.utc.smartapartment.dto.respone.InvoiceResponeDTO;
import com.utc.smartapartment.entity.Invoice;
import com.utc.smartapartment.entity.WaterRecord;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface InvoiceMapper {

    @Mapping(source = "apartment.id", target = "apartmentId")
    public InvoiceDTO toDto(Invoice invoice);

    @Mapping(target = "apartment", ignore = true)
    public Invoice toEntity(InvoiceDTO invoiceDTO);

    InvoiceResponeDTO toResponseDTO(InvoiceProjection projection);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "apartment", ignore = true)
    @Mapping(target = "invoiceCode", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "totalAmount", ignore = true)
    void updateToInvoiceEntity(@MappingTarget Invoice invoiceEntity, InvoiceDTO invoiceDTO);



}
