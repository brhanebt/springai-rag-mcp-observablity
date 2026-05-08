package com.prcts.springaiworkshop.tools.action;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record Bill(
        String id,
        String name,
        String category,
        double amount,
        String currency,
        LocalDate dueDate,
        LocalDate paidDate,
        BillStatus status,
        boolean recurring,
        String recurrenceInterval,
        String notes,
        boolean deleted,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public Bill withStatus(BillStatus status) {
        return new Bill(id, name, category, amount, currency, dueDate, paidDate, status, recurring, recurrenceInterval, notes, deleted, createdAt, LocalDateTime.now());
    }

    public Bill withDeleted() {
        return new Bill(id, name, category, amount, currency, dueDate, paidDate, BillStatus.CANCELLED, recurring, recurrenceInterval, notes, true, createdAt, LocalDateTime.now());
    }

    public Bill withPaid(LocalDate paidDate) {
        return new Bill(id, name, category, amount, currency, dueDate, paidDate, BillStatus.PAID, recurring, recurrenceInterval, notes, deleted, createdAt, LocalDateTime.now());
    }
}
