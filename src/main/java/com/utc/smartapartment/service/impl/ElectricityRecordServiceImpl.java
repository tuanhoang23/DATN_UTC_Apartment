package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.Enum.ApartmentStatus;
import com.utc.smartapartment.dto.ElectricityRecordDTO;
import com.utc.smartapartment.entity.Apartment;
import com.utc.smartapartment.entity.ElectricityRecord;
import com.utc.smartapartment.entity.WaterRecord;
import com.utc.smartapartment.exception.BadRequestException;
import com.utc.smartapartment.exception.BusinessException;
import com.utc.smartapartment.mapper.ElectricityMapper;
import com.utc.smartapartment.repository.ApartmentRepository;
import com.utc.smartapartment.repository.ElectricityRecordRepository;
import com.utc.smartapartment.service.iElectricityRecordService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE , makeFinal = true)
public class ElectricityRecordServiceImpl implements iElectricityRecordService {
    ElectricityRecordRepository repository;
    ElectricityMapper electricityMapper;
    ApartmentRepository apartmentRepository;

    @Override
    public List<ElectricityRecordDTO> findAll() {

        List<ElectricityRecord> recordList = repository.findAll();

        return recordList.stream()
                .map(electricityMapper::toDto)
                .toList();
    }

    @Override
    public ElectricityRecordDTO findById(Long id) {
        ElectricityRecord record = repository.findById(id) .orElseThrow(
                () -> new BadRequestException("Không tìm thấy bản ghi điện"));

        return electricityMapper.toDto(record);
    }

    @Override
    public ElectricityRecordDTO findByApartmentIdAndReadingMonth(Long apartmentId, LocalDate readingMonth) {

        ElectricityRecord record =
                repository
                        .findByApartmentIdAndReadingMonth(
                                apartmentId,
                                readingMonth
                        )
                        .orElseThrow(
                                () -> new BadRequestException(
                                        "Không tìm thấy bản ghi điện"
                                )
                        );

        return electricityMapper.toDto(record);
    }

    @Override
    public List<ElectricityRecordDTO> findByApartmentId(Long apartmentId) {

        List<ElectricityRecord> recordList = repository.findByApartmentId(apartmentId);

        return recordList.stream()
                .map(electricityMapper::toDto)
                .toList();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    @Override
    public ElectricityRecordDTO save(ElectricityRecordDTO record) {
        // kiểm tra cần bắt chặt hơn không cho nhập chỉ số điện của tháng nhỏ hơn tháng hiện tại
        // ví dụ đang tháng 10 thì không cho tạo hóa đơn của tháng 9

        Optional<ElectricityRecord> existing =
                repository
                        .findByApartmentIdAndReadingMonth(
                                record.getApartmentId(),
                                record.getReadingMonth()
                        );

        if (existing.isPresent()) {
            throw new BadRequestException(
                    "Căn hộ đã có chỉ số điện của tháng " + record.getReadingMonth()
            );
        }
        LocalDate currentMonth = record.getReadingMonth();
        LocalDate previousMonth = currentMonth.minusMonths(1);
        Optional<ElectricityRecord> previousRecordCheck =
                repository.findByApartmentIdAndReadingMonth(
                        record.getApartmentId(),
                        previousMonth
                );

        if (previousRecordCheck.isPresent()) {

            BigDecimal previousReading =
                    previousRecordCheck.get().getCurrentReading();

            if (record.getCurrentReading()
                    .compareTo(previousReading) <= 0) {

                throw new BusinessException(
                        "Chỉ số điện mới phải lớn hơn chỉ số điện tháng trước"
                );
            }
        }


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


        boolean exists = repository
                .existsByApartmentIdAndReadingMonth(
                        record.getApartmentId(),
                        record.getReadingMonth()
                );

        if (exists) {
            throw new BusinessException(
                    "Căn hộ đã có bản ghi điện trong tháng này"
            );
        }

        // 2. Kiểm tra chỉ số hiện tại
        if (record.getCurrentReading() == null) {
            throw new BusinessException(
                    "Chỉ số điện hiện tại không được để trống"
            );
        }

        // 3. Kiểm tra đơn giá
        if (record.getUnitPrice() == null ||
                record.getUnitPrice().compareTo(BigDecimal.ZERO) < 0) {

            throw new BusinessException(
                    "Đơn giá điện không hợp lệ"
            );
        }

        // 4. Tìm bản ghi điện gần nhất của căn hộ
        Optional<ElectricityRecord> previousRecord =
                repository
                        .findTopByApartmentIdAndReadingMonthBeforeOrderByReadingMonthDesc(
                                record.getApartmentId(),
                                record.getReadingMonth()
                        );


        // 5. Nếu có bản ghi trước thì lấy currentReading
        //  Nếu chưa có thì previousReading = 0
        BigDecimal previousReading = previousRecord
                .map(ElectricityRecord::getCurrentReading)
                .orElse(BigDecimal.ZERO);

        // 6. Kiểm tra chỉ số mới
        if (record.getCurrentReading()
                .compareTo(previousReading) < 0) {

            throw new BusinessException(
                    "Chỉ số điện mới không được nhỏ hơn chỉ số điện cũ"
            );
        }

        // 7. Tính số điện tiêu thụ
        BigDecimal consumption = record.getCurrentReading().subtract(previousReading);


        BigDecimal totalAmount = consumption.multiply(record.getUnitPrice());

        ElectricityRecord electricityRecord =
                electricityMapper.toEntity(record);


        electricityRecord.setApartment(apartment);
        electricityRecord.setPreviousReading(previousReading);
        electricityRecord.setConsumption(consumption);
        electricityRecord.setTotalAmount(totalAmount);


        ElectricityRecord recordSave =
                repository.save(electricityRecord);

        return electricityMapper.toDto(recordSave);
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    @Override
    public List<ElectricityRecordDTO> findByReadingMonth(LocalDate readingMonth) {
        List<ElectricityRecord> records =
                repository.findByReadingMonth(readingMonth);

        return records.stream()
                .map(electricityMapper::toDto)
                .toList();
    }


}
