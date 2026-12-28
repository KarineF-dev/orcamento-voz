package dio.budgeting.infrastructure.persistence.repository;

import dio.budgeting.infrastructure.persistence.entity.ScheduledPaymentEntity;
import org.springframework.data.repository.CrudRepository;
import java.util.UUID;

public interface ScheduledPaymentEntityRepository extends CrudRepository<ScheduledPaymentEntity, UUID> {
}
