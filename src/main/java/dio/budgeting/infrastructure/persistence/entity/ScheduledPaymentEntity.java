package dio.budgeting.infrastructure.persistence.entity;

import dio.budgeting.domain.Category;
import dio.budgeting.domain.ScheduledPayment;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;

@Entity
public class ScheduledPaymentEntity {
    @Id
    private UUID id;
    private String description;
    private long amount;
    @Enumerated(EnumType.STRING)
    private Category category;
    private LocalDate dueDate;
    private boolean monthly;

    protected ScheduledPaymentEntity() {
    }

    public static ScheduledPaymentEntity from(ScheduledPayment p) {
        var e = new ScheduledPaymentEntity();
        e.id = p.id();
        e.description = p.description();
        e.amount = p.amount();
        e.category = p.category();
        e.dueDate = p.dueDate();
        e.monthly = p.monthly();
        return e;
    }

    public ScheduledPayment toDomain() {
        return new ScheduledPayment(id, description, amount, category, dueDate, monthly);
    }
}
