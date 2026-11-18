package com.utc.smartapartment.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BatchInvoiceRequestDTO {
    /**
     * Tháng lập hóa đơn (ví dụ: 2026-11-01)
     */
    LocalDate billingMonth;

    /**
     * Tùy chọn: ID tòa nhà cần lập hóa đơn. Nếu null thì lập cho toàn bộ các tòa nhà / căn hộ.
     */
    Long buildingId;

    /**
     * Tùy chọn: Đơn giá phí dịch vụ theo m2. Nếu null sẽ lấy từ cấu hình mặc định (10.000 VNĐ/m2).
     */
    BigDecimal serviceFeeRate;

    /**
     * Tùy chọn: Hạn thanh toán. Nếu null mặc định là billingMonth + 15 ngày.
     */
    LocalDate dueDate;

    /**
     * Có ghi đè hóa đơn đã tồn tại trong tháng của căn hộ hay không. Mặc định false (bỏ qua).
     */
    @Builder.Default
    Boolean overrideExisting = false;
}
