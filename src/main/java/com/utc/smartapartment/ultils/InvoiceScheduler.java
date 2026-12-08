package com.utc.smartapartment.ultils;

import com.utc.smartapartment.Enum.InvoiceStatus;
import com.utc.smartapartment.dto.respone.BatchInvoiceResponseDTO;
import com.utc.smartapartment.entity.Invoice;
import com.utc.smartapartment.repository.InvoiceRepository;
import com.utc.smartapartment.service.iInvoiceService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InvoiceScheduler {
    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    InvoiceRepository invoiceRepository;
    iInvoiceService invoiceService;

    @Scheduled(
            cron = "0 0 0 * * *",
            zone = "Asia/Ho_Chi_Minh"
    )
    @Transactional
    public void updateOverdueInvoices() {
        LocalDate today = LocalDate.now(VN_ZONE);

        List<Invoice> invoices = invoiceRepository.findByDueDateBeforeAndStatusIn(
                today,
                List.of(InvoiceStatus.UNPAID)
        );

        for (Invoice invoice : invoices) {
            invoice.setStatus(InvoiceStatus.OVERDUE);
        }

        invoiceRepository.saveAll(invoices);
    }

    /**
     * Tự động lập hóa đơn định kỳ lúc 00:05 ngày mùng 1 hàng tháng (giờ Việt Nam).
     */
    @Scheduled(
            cron = "0 5 0 1 * *",
            zone = "Asia/Ho_Chi_Minh"
    )
    public void generateMonthlyInvoicesOnFirstDay() {
        runAutoMonthlyInvoiceGeneration("Cron mùng 1 đầu tháng");
    }

    /**
     * Kiểm tra và lập bù hóa đơn tháng hiện tại khi hệ thống khởi động
     * (tránh trường hợp server tắt qua thời điểm giao tháng).
     */
    @EventListener(ApplicationReadyEvent.class)
    public void generateMonthlyInvoicesOnStartup() {
        runAutoMonthlyInvoiceGeneration("Khởi động hệ thống");
    }

    private void runAutoMonthlyInvoiceGeneration(String triggerSource) {
        LocalDate currentMonth = LocalDate.now(VN_ZONE).withDayOfMonth(1);
        try {
            BatchInvoiceResponseDTO result = invoiceService.autoGenerateMonthlyInvoices(currentMonth);
            if (result != null && (result.getSuccessCount() > 0 || result.getFailedCount() > 0)) {
                log.info(
                        "[AutoInvoice - {}] Kỳ {}: Tạo mới={}, Bỏ qua={}, Lỗi={}",
                        triggerSource,
                        currentMonth,
                        result.getSuccessCount(),
                        result.getSkippedCount(),
                        result.getFailedCount()
                );
            }
        } catch (Exception ex) {
            log.error("[AutoInvoice - {}] Lỗi khi tự động tạo hóa đơn kỳ {}: {}",
                    triggerSource, currentMonth, ex.getMessage(), ex);
        }
    }
}
