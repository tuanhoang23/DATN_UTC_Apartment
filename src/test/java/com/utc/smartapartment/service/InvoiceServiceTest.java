package com.utc.smartapartment.service;

import com.utc.smartapartment.Enum.ApartmentStatus;
import com.utc.smartapartment.Enum.InvoiceStatus;
import com.utc.smartapartment.dto.BatchInvoiceRequestDTO;
import com.utc.smartapartment.dto.InvoiceDTO;
import com.utc.smartapartment.dto.respone.BatchInvoiceResponseDTO;
import com.utc.smartapartment.entity.*;
import com.utc.smartapartment.mapper.InvoiceMapper;
import com.utc.smartapartment.mapper.PaymentMapper;
import com.utc.smartapartment.repository.*;
import com.utc.smartapartment.service.impl.InvoiceServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InvoiceServiceTest {

    @Mock
    InvoiceRepository invoiceRepository;

    @Mock
    ApartmentRepository apartmentRepository;

    @Mock
    ElectricityRecordRepository electricityRecordRepository;

    @Mock
    WaterRecordRepository waterRecordRepository;

    @Mock
    InvoiceMapper invoiceMapper;

    @Mock
    PaymentRepository paymentRepository;

    @Mock
    iVietQrService vietQRService;

    @Mock
    PaymentMapper paymentMapper;

    @Mock
    iVehicleService vehicleService;

    @Mock
    FacilityBookingRepository facilityBookingRepository;

    @InjectMocks
    InvoiceServiceImpl invoiceService;

    private Apartment apartment;
    private final LocalDate billingMonth = LocalDate.of(2026, 11, 1);

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(invoiceService, "defaultServiceFeeRate", BigDecimal.valueOf(10000));

        apartment = Apartment.builder()
                .id(1L)
                .apartmentCode("A-101")
                .area(BigDecimal.valueOf(70.50))
                .build();
    }

    @Test
    @DisplayName("save: Tự động tính phí dịch vụ theo diện tích, phí xe từ vehicleService và phí tiện ích từ bookings")
    void save_WhenFeesNotProvided_ShouldAutoCalculateAllFees() {
        InvoiceDTO requestDto = new InvoiceDTO();
        requestDto.setApartmentId(1L);
        requestDto.setBillingMonth(billingMonth);

        when(apartmentRepository.findById(1L)).thenReturn(Optional.of(apartment));
        when(invoiceRepository.existsByApartmentIdAndBillingMonth(1L, billingMonth)).thenReturn(false);

        LocalDate startDate = billingMonth.withDayOfMonth(1);
        LocalDate endDate = billingMonth.withDayOfMonth(billingMonth.lengthOfMonth());

        ElectricityRecord electricityRecord = ElectricityRecord.builder()
                .totalAmount(BigDecimal.valueOf(350000))
                .build();
        when(electricityRecordRepository.findByApartmentIdAndReadingMonthBetween(eq(1L), eq(startDate), eq(endDate)))
                .thenReturn(Optional.of(electricityRecord));

        WaterRecord waterRecord = WaterRecord.builder()
                .totalAmount(BigDecimal.valueOf(120000))
                .build();
        when(waterRecordRepository.findByApartmentIdAndReadingMonthBetween(eq(1L), eq(startDate), eq(endDate)))
                .thenReturn(Optional.of(waterRecord));

        when(vehicleService.calculateMonthlyParkingFee(1L)).thenReturn(BigDecimal.valueOf(1300000));
        when(facilityBookingRepository.calculateTotalFacilityFeeByApartmentAndMonth(1L, startDate, endDate))
                .thenReturn(BigDecimal.valueOf(200000));

        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(invocation -> {
            Invoice inv = invocation.getArgument(0);
            inv.setId(99L);
            return inv;
        });

        when(invoiceMapper.toDto(any(Invoice.class))).thenAnswer(invocation -> {
            Invoice inv = invocation.getArgument(0);
            InvoiceDTO dto = new InvoiceDTO();
            dto.setId(inv.getId());
            dto.setApartmentId(inv.getApartment().getId());
            dto.setServiceFee(inv.getServiceFee());
            dto.setParkingFee(inv.getParkingFee());
            dto.setFacilityFee(inv.getFacilityFee());
            dto.setElectricityFee(inv.getElectricityFee());
            dto.setWaterFee(inv.getWaterFee());
            dto.setTotalAmount(inv.getTotalAmount());
            dto.setStatus(inv.getStatus());
            return dto;
        });

        InvoiceDTO result = invoiceService.save(requestDto);

        assertNotNull(result);
        // serviceFee = 70.50 * 10000 = 705000.00
        assertEquals(0, BigDecimal.valueOf(705000).compareTo(result.getServiceFee()));
        assertEquals(0, BigDecimal.valueOf(1300000).compareTo(result.getParkingFee()));
        assertEquals(0, BigDecimal.valueOf(200000).compareTo(result.getFacilityFee()));
        assertEquals(0, BigDecimal.valueOf(350000).compareTo(result.getElectricityFee()));
        assertEquals(0, BigDecimal.valueOf(120000).compareTo(result.getWaterFee()));

        // totalAmount = 705000 + 1300000 + 200000 + 350000 + 120000 = 2675000
        assertEquals(0, BigDecimal.valueOf(2675000).compareTo(result.getTotalAmount()));
        assertEquals(InvoiceStatus.UNPAID, result.getStatus());

        verify(vehicleService, times(1)).calculateMonthlyParkingFee(1L);
        verify(facilityBookingRepository, times(1)).calculateTotalFacilityFeeByApartmentAndMonth(1L, startDate, endDate);
    }

    @Test
    @DisplayName("save: Ưu tiên giá trị truyền tay nếu người dùng nhập cụ thể số tiền")
    void save_WhenFeesExplicitlyProvided_ShouldRespectManualOverrides() {
        InvoiceDTO requestDto = new InvoiceDTO();
        requestDto.setApartmentId(1L);
        requestDto.setBillingMonth(billingMonth);
        requestDto.setServiceFee(BigDecimal.valueOf(500000));
        requestDto.setParkingFee(BigDecimal.valueOf(800000));
        requestDto.setFacilityFee(BigDecimal.valueOf(100000));
        requestDto.setElectricityFee(BigDecimal.valueOf(200000));
        requestDto.setWaterFee(BigDecimal.valueOf(100000));
        requestDto.setOtherFee(BigDecimal.valueOf(50000));

        when(apartmentRepository.findById(1L)).thenReturn(Optional.of(apartment));
        when(invoiceRepository.existsByApartmentIdAndBillingMonth(1L, billingMonth)).thenReturn(false);

        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(invoiceMapper.toDto(any(Invoice.class))).thenAnswer(invocation -> {
            Invoice inv = invocation.getArgument(0);
            InvoiceDTO dto = new InvoiceDTO();
            dto.setServiceFee(inv.getServiceFee());
            dto.setParkingFee(inv.getParkingFee());
            dto.setFacilityFee(inv.getFacilityFee());
            dto.setTotalAmount(inv.getTotalAmount());
            return dto;
        });

        InvoiceDTO result = invoiceService.save(requestDto);

        assertNotNull(result);
        assertEquals(0, BigDecimal.valueOf(500000).compareTo(result.getServiceFee()));
        assertEquals(0, BigDecimal.valueOf(800000).compareTo(result.getParkingFee()));
        assertEquals(0, BigDecimal.valueOf(100000).compareTo(result.getFacilityFee()));

        // totalAmount = 500000 + 800000 + 100000 + 200000 + 100000 + 50000 = 1750000
        assertEquals(0, BigDecimal.valueOf(1750000).compareTo(result.getTotalAmount()));

        // Không gọi hàm tự động vì đã truyền tay
        verify(vehicleService, never()).calculateMonthlyParkingFee(anyLong());
        verify(facilityBookingRepository, never()).calculateTotalFacilityFeeByApartmentAndMonth(anyLong(), any(), any());
    }

    @Test
    @DisplayName("generateBatchInvoices: Tạo hóa đơn hàng loạt và bỏ qua căn hộ đã có hóa đơn khi overrideExisting = false")
    void generateBatchInvoices_ShouldProcessAllApartmentsAndSkipDuplicates() {
        Apartment apt1 = Apartment.builder().id(1L).apartmentCode("A-101").area(BigDecimal.valueOf(60)).build();
        Apartment apt2 = Apartment.builder().id(2L).apartmentCode("A-102").area(BigDecimal.valueOf(80)).build();

        BatchInvoiceRequestDTO request = BatchInvoiceRequestDTO.builder()
                .billingMonth(billingMonth)
                .overrideExisting(false)
                .build();

        when(apartmentRepository.findAll()).thenReturn(List.of(apt1, apt2));

        // Căn 1 chưa có hóa đơn
        when(invoiceRepository.findByApartmentIdAndBillingMonth(1L, billingMonth)).thenReturn(Optional.empty());
        when(vehicleService.calculateMonthlyParkingFee(1L)).thenReturn(BigDecimal.valueOf(100000));
        when(facilityBookingRepository.calculateTotalFacilityFeeByApartmentAndMonth(eq(1L), any(), any()))
                .thenReturn(BigDecimal.valueOf(50000));

        // Căn 2 đã có hóa đơn
        Invoice existingInvoice = Invoice.builder()
                .id(200L)
                .invoiceCode("INV-202611-2")
                .totalAmount(BigDecimal.valueOf(1500000))
                .build();
        when(invoiceRepository.findByApartmentIdAndBillingMonth(2L, billingMonth)).thenReturn(Optional.of(existingInvoice));

        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(invocation -> {
            Invoice inv = invocation.getArgument(0);
            inv.setId(101L);
            return inv;
        });

        BatchInvoiceResponseDTO response = invoiceService.generateBatchInvoices(request);

        assertNotNull(response);
        assertEquals(2, response.getTotalApartments());
        assertEquals(1, response.getSuccessCount());
        assertEquals(1, response.getSkippedCount());
        assertEquals(0, response.getFailedCount());

        assertEquals(2, response.getDetails().size());
        assertEquals("CREATED", response.getDetails().get(0).getStatus());
        assertEquals("SKIPPED", response.getDetails().get(1).getStatus());
    }

    @Test
    @DisplayName("generateBatchInvoices: Lọc danh sách căn hộ theo buildingId khi được cung cấp")
    void generateBatchInvoices_WithBuildingId_ShouldFilterApartments() {
        Apartment apt1 = Apartment.builder().id(1L).apartmentCode("B-101").area(BigDecimal.valueOf(75)).build();

        BatchInvoiceRequestDTO request = BatchInvoiceRequestDTO.builder()
                .billingMonth(billingMonth)
                .buildingId(5L)
                .overrideExisting(false)
                .build();

        when(apartmentRepository.findByFloorBuildingId(5L)).thenReturn(List.of(apt1));
        when(invoiceRepository.findByApartmentIdAndBillingMonth(1L, billingMonth)).thenReturn(Optional.empty());
        when(vehicleService.calculateMonthlyParkingFee(1L)).thenReturn(BigDecimal.ZERO);
        when(facilityBookingRepository.calculateTotalFacilityFeeByApartmentAndMonth(eq(1L), any(), any()))
                .thenReturn(BigDecimal.ZERO);
        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BatchInvoiceResponseDTO response = invoiceService.generateBatchInvoices(request);

        assertNotNull(response);
        assertEquals(1, response.getTotalApartments());
        assertEquals(1, response.getSuccessCount());
        verify(apartmentRepository, times(1)).findByFloorBuildingId(5L);
        verify(apartmentRepository, never()).findAll();
    }

    @Test
    @DisplayName("autoGenerateMonthlyInvoices: Tự động tạo cho căn có cư dân và bỏ qua căn AVAILABLE / đã có hóa đơn")
    void autoGenerateMonthlyInvoices_ShouldSkipVacantAndDuplicates() {
        Apartment occupiedApt = Apartment.builder()
                .id(1L)
                .apartmentCode("D3-202")
                .area(BigDecimal.valueOf(80))
                .status(ApartmentStatus.OWNER_OCCUPIED)
                .build();
        Apartment vacantApt = Apartment.builder()
                .id(2L)
                .apartmentCode("D3-203")
                .area(BigDecimal.valueOf(70))
                .status(ApartmentStatus.AVAILABLE)
                .build();
        Apartment alreadyBilledApt = Apartment.builder()
                .id(3L)
                .apartmentCode("D3-303")
                .area(BigDecimal.valueOf(70))
                .status(ApartmentStatus.RENTED)
                .build();

        LocalDate inputDate = LocalDate.of(2026, 12, 2);
        LocalDate expectedNormalizedMonth = LocalDate.of(2026, 12, 1);

        when(apartmentRepository.findAll()).thenReturn(List.of(occupiedApt, vacantApt, alreadyBilledApt));
        when(invoiceRepository.findByApartmentIdAndBillingMonth(1L, expectedNormalizedMonth)).thenReturn(Optional.empty());
        when(invoiceRepository.findByApartmentIdAndBillingMonth(3L, expectedNormalizedMonth))
                .thenReturn(Optional.of(Invoice.builder().id(30L).invoiceCode("INV-202612-3").build()));
        when(vehicleService.calculateMonthlyParkingFee(1L)).thenReturn(BigDecimal.valueOf(100000));
        when(facilityBookingRepository.calculateTotalFacilityFeeByApartmentAndMonth(eq(1L), any(), any()))
                .thenReturn(BigDecimal.ZERO);
        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(invocation -> {
            Invoice inv = invocation.getArgument(0);
            inv.setId(500L);
            return inv;
        });

        BatchInvoiceResponseDTO response = invoiceService.autoGenerateMonthlyInvoices(inputDate);

        assertNotNull(response);
        assertEquals(expectedNormalizedMonth, response.getBillingMonth());
        assertEquals(3, response.getTotalApartments());
        assertEquals(1, response.getSuccessCount());
        assertEquals(2, response.getSkippedCount());
        assertEquals(0, response.getFailedCount());
        verify(invoiceRepository, never()).findByApartmentIdAndBillingMonth(eq(2L), any());
    }
}
