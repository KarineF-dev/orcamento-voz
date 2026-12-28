package dio.budgeting.domain;

import java.time.LocalDate;
import java.util.UUID;

public record ScheduledPayment(UUID id, String description, long amount, Category category, LocalDate dueDate, boolean monthly) {
    public LocalDate nextDueDate(LocalDate today) {
        var next = dueDate;
        for (int months = 1; monthly && next.isBefore(today); months++) {
            next = dueDate.plusMonths(months);
        }
        return next;
    }
}
