package com.prcts.springaiworkshop.tools.action;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class BillsManagementTools {

    private final ConcurrentHashMap<String, Bill> bills = new ConcurrentHashMap<>();

    @Tool(description = """
            Create a new bill. Requires name, category (e.g. Utilities, Rent, Subscription, Insurance),
            amount, currency (e.g. USD), due date (yyyy-MM-dd), and whether it recurs.
            Optionally provide recurrence interval (MONTHLY, WEEKLY, YEARLY) and notes.
            """)
    public Bill createBill(
            @ToolParam(description = "Name of the bill e.g. Netflix, Electricity") String name,
            @ToolParam(description = "Category: Utilities, Rent, Subscription, Insurance, Internet, Medical, Other") String category,
            @ToolParam(description = "Amount due") double amount,
            @ToolParam(description = "Currency code e.g. USD, ETB") String currency,
            @ToolParam(description = "Due date in yyyy-MM-dd format") String dueDate,
            @ToolParam(description = "Whether this is a recurring bill") boolean recurring,
            @ToolParam(description = "Recurrence interval: MONTHLY, WEEKLY, YEARLY. Use null if not recurring") String recurrenceInterval,
            @ToolParam(description = "Optional notes about the bill") String notes) {

        String id = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Bill bill = new Bill(
                id, name, category, amount, currency,
                LocalDate.parse(dueDate), null,
                BillStatus.DUE, recurring, recurrenceInterval,
                notes, false,
                LocalDateTime.now(), LocalDateTime.now()
        );
        bills.put(id, bill);
        return bill;
    }

    @Tool(description = "Get a bill by its ID")
    public Bill getBillById(@ToolParam(description = "The bill ID") String id) {
        Bill bill = bills.get(id);
        if (bill == null || bill.deleted()) return null;
        return bill;
    }

    @Tool(description = "Get all active (non-deleted) bills")
    public List<Bill> getAllBills() {
        return bills.values().stream()
                .filter(b -> !b.deleted())
                .toList();
    }

    @Tool(description = "Get all bills filtered by status: DUE, PAID, OVERDUE, CANCELLED, PENDING")
    public List<Bill> getBillsByStatus(@ToolParam(description = "Status to filter by") String status) {
        BillStatus billStatus = BillStatus.valueOf(status.toUpperCase());
        return bills.values().stream()
                .filter(b -> !b.deleted() && b.status() == billStatus)
                .toList();
    }

    @Tool(description = "Get all bills filtered by category e.g. Utilities, Rent, Subscription")
    public List<Bill> getBillsByCategory(@ToolParam(description = "Category name") String category) {
        return bills.values().stream()
                .filter(b -> !b.deleted() && b.category().equalsIgnoreCase(category))
                .toList();
    }

    @Tool(description = "Get all overdue bills — bills whose due date has passed and are not yet paid")
    public List<Bill> getOverdueBills() {
        return bills.values().stream()
                .filter(b -> !b.deleted()
                        && b.status() == BillStatus.DUE
                        && b.dueDate().isBefore(LocalDate.now()))
                .toList();
    }

    @Tool(description = "Get all bills due within the next N days")
    public List<Bill> getBillsDueWithinDays(@ToolParam(description = "Number of days to look ahead") int days) {
        LocalDate cutoff = LocalDate.now().plusDays(days);
        return bills.values().stream()
                .filter(b -> !b.deleted()
                        && b.status() == BillStatus.DUE
                        && !b.dueDate().isBefore(LocalDate.now())
                        && !b.dueDate().isAfter(cutoff))
                .toList();
    }

    @Tool(description = "Mark a bill as paid with the payment date")
    public Bill markBillAsPaid(
            @ToolParam(description = "The bill ID") String id,
            @ToolParam(description = "Payment date in yyyy-MM-dd format") String paidDate) {
        Bill bill = bills.get(id);
        if (bill == null || bill.deleted()) return null;
        Bill updated = bill.withPaid(LocalDate.parse(paidDate));
        bills.put(id, updated);
        return updated;
    }

    @Tool(description = "Update bill details such as amount, due date, notes, or recurrence")
    public Bill updateBill(
            @ToolParam(description = "The bill ID") String id,
            @ToolParam(description = "New amount, or -1 to keep existing") double amount,
            @ToolParam(description = "New due date in yyyy-MM-dd format, or null to keep existing") String dueDate,
            @ToolParam(description = "New notes, or null to keep existing") String notes,
            @ToolParam(description = "New recurrence interval, or null to keep existing") String recurrenceInterval) {
        Bill bill = bills.get(id);
        if (bill == null || bill.deleted()) return null;
        Bill updated = new Bill(
                bill.id(), bill.name(), bill.category(),
                amount > 0 ? amount : bill.amount(),
                bill.currency(),
                dueDate != null ? LocalDate.parse(dueDate) : bill.dueDate(),
                bill.paidDate(), bill.status(), bill.recurring(),
                recurrenceInterval != null ? recurrenceInterval : bill.recurrenceInterval(),
                notes != null ? notes : bill.notes(),
                false, bill.createdAt(), LocalDateTime.now()
        );
        bills.put(id, updated);
        return updated;
    }

    @Tool(description = "Soft delete a bill by ID — marks it as deleted and cancelled without removing it")
    public String deleteBill(@ToolParam(description = "The bill ID to delete") String id) {
        Bill bill = bills.get(id);
        if (bill == null || bill.deleted()) return "Bill not found or already deleted";
        bills.put(id, bill.withDeleted());
        return "Bill " + id + " has been deleted";
    }

    @Tool(description = "Get a summary of all bills: total due, total paid, overdue count, and upcoming count")
    public Map<String, Object> getBillsSummary() {
        List<Bill> active = bills.values().stream().filter(b -> !b.deleted()).toList();
        double totalDue = active.stream().filter(b -> b.status() == BillStatus.DUE).mapToDouble(Bill::amount).sum();
        double totalPaid = active.stream().filter(b -> b.status() == BillStatus.PAID).mapToDouble(Bill::amount).sum();
        long overdueCount = active.stream().filter(b -> b.status() == BillStatus.DUE && b.dueDate().isBefore(LocalDate.now())).count();
        long upcomingCount = active.stream().filter(b -> b.status() == BillStatus.DUE && !b.dueDate().isBefore(LocalDate.now())).count();
        return Map.of(
                "totalBills", active.size(),
                "totalDue", totalDue,
                "totalPaid", totalPaid,
                "overdueCount", overdueCount,
                "upcomingCount", upcomingCount
        );
    }
}
