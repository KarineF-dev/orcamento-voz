package dio.budgeting.infrastructure.persistence.repository;

import dio.budgeting.domain.*;
import dio.budgeting.infrastructure.persistence.entity.ScheduledPaymentEntity;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.stream.StreamSupport;

@Repository
public class JpaScheduledPaymentRepository implements ScheduledPaymentRepository {
    private final ScheduledPaymentEntityRepository entities;

    public JpaScheduledPaymentRepository(ScheduledPaymentEntityRepository entities) {
        this.entities = entities;
    }

    @Override
    public ScheduledPayment save(ScheduledPayment payment) {
        return entities.save(ScheduledPaymentEntity.from(payment)).toDomain();
    }

    @Override
    public List<ScheduledPayment> findAll() {
        return StreamSupport.stream(entities.findAll().spliterator(), false)
                .map(ScheduledPaymentEntity::toDomain)
                .toList();
    }
}
