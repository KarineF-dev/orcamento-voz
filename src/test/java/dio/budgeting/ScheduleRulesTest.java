package dio.budgeting;

import dio.budgeting.application.SchedulePaymentUseCase;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.ScheduledPayment;
import dio.budgeting.domain.ScheduledPaymentRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

class ScheduleRulesTest {
    @Test
    void monthlyBillMovesToTheNextMonth() {
        var bill = new ScheduledPayment(UUID.randomUUID(), "Internet", 10000, Category.BILLS,
                LocalDate.of(2027, 1, 31), true);

        assertEquals(LocalDate.of(2027, 2, 28), bill.nextDueDate(LocalDate.of(2027, 2, 1)));
        assertEquals(LocalDate.of(2027, 3, 31), bill.nextDueDate(LocalDate.of(2027, 3, 1)));
    }

    @Test
    void rejectsPastDate() {
        var repository = mock(ScheduledPaymentRepository.class);
        var useCase = new SchedulePaymentUseCase(repository);

        assertThrows(IllegalArgumentException.class,
                () -> useCase.schedule("Conta", 1000, Category.AUTO, "2000-01-01", false));
        verifyNoInteractions(repository);
    }
}
