package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.Enum.ApartmentStatus;
import com.utc.smartapartment.dto.WaterRecordDTO;
import com.utc.smartapartment.entity.Apartment;
import com.utc.smartapartment.entity.ElectricityRecord;
import com.utc.smartapartment.entity.WaterRecord;
import com.utc.smartapartment.exception.BadRequestException;
import com.utc.smartapartment.exception.BusinessException;
import com.utc.smartapartment.mapper.WaterMapper;
import com.utc.smartapartment.repository.ApartmentRepository;
import com.utc.smartapartment.repository.WaterRecordRepository;
import com.utc.smartapartment.service.iWaterRecordService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE , makeFinal = true)
public class WaterRecordServiceImpl implements iWaterRecordService {
    WaterRecordRepository waterRecordRepository;
    WaterMapper waterMapper;
    ApartmentRepository apartmentRepository;

    @Override
    public List<WaterRecordDTO> findAll() {
        List<WaterRecord> records = waterRecordRepository.findAll();

        return records.stream()
                .map(waterMapper::toDto)
                .toList();
    }

    @Override
    public Optional<WaterRecord> findById(Long id) {
        return waterRecordRepository.findById(id);
    }

    @Override
    public WaterRecordDTO findByApartmentIdAndReadingMonth(Long apartmentId, LocalDate readingMonth) {
        WaterRecord record =waterRecordRepository
                .findByApartmentIdAndReadingMonth(apartmentId, readingMonth).orElseThrow(
                        () -> new BusinessException("Không tìm thấy bản ghi hóa đơn nước"));

        return waterMapper.toDto(record);
    }

    @Override
    public List<WaterRecordDTO> findByApartmentId(Long apartmentId) {

        List<WaterRecord> records = waterRecordRepository.findByApartmentId(apartmentId);

        return records.stream().map(waterMapper::toDto).toList();
    }

    @Transactional
    @Override
    public WaterRecordDTO save(WaterRecordDTO record) {
        // kiểm tra cần bắt chặt hơn không cho nhập chỉ số điện của tháng nhỏ hơn tháng hiện tại
        // ví dụ đang tháng 10 thì không cho tạo hóa đơn của tháng 9

        Optional<WaterRecord> existing =
                waterRecordRepository
                        .findByApartmentIdAndReadingMonth(
                                record.getApartmentId(),
                                record.getReadingMonth()
                        );

        if (existing.isPresent()) {
            throw new BadRequestException(
                    "Căn hộ đã có chỉ số nước của tháng " + record.getReadingMonth()
            );
        }

        LocalDate currentMonth = record.getReadingMonth();
        LocalDate previousMonth = currentMonth.minusMonths(1);
        Optional<WaterRecord> previousRecordCheck =
                waterRecordRepository.findByApartmentIdAndReadingMonth(
                        record.getApartmentId(),
                        previousMonth
                );

        if (previousRecordCheck.isPresent()) {

            BigDecimal previousReading =
                    previousRecordCheck.get().getCurrentReading();

            if (record.getCurrentReading()
                    .compareTo(previousReading) <= 0) {

                throw new BusinessException(
                        "Chỉ số nước mới phải lớn hơn chỉ số nước tháng trước"
                );
            }
        }
        // 1. Tìm căn hộ
        Apartment apartment = apartmentRepository
                .findById(record.getApartmentId())
                .orElseThrow(
                        () -> new BusinessException(
                                "Không tìm thấy căn hộ"
                        )
                );

        if(apartment.getStatus().equals(ApartmentStatus.AVAILABLE)){
            throw new BusinessException(
                    "căn hộ chưa có người ở "
            );
        }

        // 2. Tìm bản ghi nước gần nhất
        Optional<WaterRecord> previousRecord =
                waterRecordRepository
                        .findTopByApartmentIdAndReadingMonthBeforeOrderByReadingMonthDesc(
                                record.getApartmentId(),
                                record.getReadingMonth()
                        );

        // 3. Nếu chưa có bản ghi trước thì previousReading = 0
        BigDecimal previousReading = previousRecord
                .map(WaterRecord::getCurrentReading)
                .orElse(BigDecimal.ZERO);


        if (record.getCurrentReading() == null) {
            throw new BusinessException(
                    "Chỉ số nước hiện tại không được để trống"
            );
        }

        // 5. Kiểm tra đơn giá
        if (record.getUnitPrice() == null ||
                record.getUnitPrice().compareTo(BigDecimal.ZERO) < 0) {

            throw new BusinessException(
                    "Đơn giá nước không hợp lệ"
            );
        }

        // 6. Chỉ số hiện tại không được nhỏ hơn chỉ số trước
        if (record.getCurrentReading()
                .compareTo(previousReading) < 0) {

            throw new BusinessException(
                    "Chỉ số nước mới không được nhỏ hơn chỉ số nước cũ"
            );
        }

        // 7. Tính lượng nước tiêu thụ
        BigDecimal consumption =
                record.getCurrentReading()
                        .subtract(previousReading);

        // 8. Tính tiền nước
        BigDecimal totalAmount =
                consumption.multiply(record.getUnitPrice());

        WaterRecord waterRecord =
                waterMapper.toEntity(record);

        waterRecord.setApartment(apartment);
        waterRecord.setPreviousReading(previousReading);
        waterRecord.setConsumption(consumption);
        waterRecord.setTotalAmount(totalAmount);

        WaterRecord recordSave =
                waterRecordRepository.save(waterRecord);

        return waterMapper.toDto(recordSave);
    }

    @Override
    public void deleteById(Long id) {
        waterRecordRepository.deleteById(id);
    }

    @Override
    public List<WaterRecordDTO> findByReadingMonth(LocalDate readingMonth) {
        List<WaterRecord> records =
                waterRecordRepository.findByReadingMonth(readingMonth);

        return records.stream()
                .map(waterMapper::toDto)
                .toList();
    }
}
