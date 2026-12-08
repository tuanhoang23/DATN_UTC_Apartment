package com.utc.smartapartment.Enum;

public enum InvoiceStatus {
    UNPAID,
    @Deprecated
    PARTIALLY_PAID,
    PAID,
    OVERDUE,
    CANCELLED
}
