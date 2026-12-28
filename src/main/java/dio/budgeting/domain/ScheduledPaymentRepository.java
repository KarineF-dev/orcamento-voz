package dio.budgeting.domain;

import java.util.List;

public interface ScheduledPaymentRepository {
    ScheduledPayment save(ScheduledPayment payment);

    List<ScheduledPayment> findAll();
}
