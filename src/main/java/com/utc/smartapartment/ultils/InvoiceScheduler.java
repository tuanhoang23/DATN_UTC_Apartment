package com.utc.smartapartment.ultils;


import com.utc.smartapartment.Enum.InvoiceStatus;
import com.utc.smartapartment.entity.Invoice;
import com.utc.smartapartment.repository.InvoiceRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE , makeFinal = true)
public class InvoiceScheduler {
    InvoiceRepository invoiceRepository;

    @Scheduled(
            cron = "0 0 0 * * *",
            zone = "Asia/Ho_Chi_Minh"
    )
    @Transactional
    public void updateOverdueInvoices(){

        LocalDate today = LocalDate.now();

        List<Invoice> invoices =
                invoiceRepository.findByDueDateBeforeAndStatusIn(
                        today,
                        List.of(
                                InvoiceStatus.UNPAID,
                                InvoiceStatus.PARTIALLY_PAID
                        )
                );

        for (Invoice invoice : invoices) {

            invoice.setStatus(InvoiceStatus.OVERDUE);

        }

        invoiceRepository.saveAll(invoices);
    }
}
