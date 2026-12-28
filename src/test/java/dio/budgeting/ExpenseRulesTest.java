package dio.budgeting;

import dio.budgeting.application.PersistTransactionUseCase;
import dio.budgeting.application.SummarizeExpensesUseCase;
import dio.budgeting.application.input.PersistTransactionInput;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class ExpenseRulesTest {
    private final TransactionRepository repository = mock(TransactionRepository.class);

    @Test
    void rejectsNonPositiveAmount() {
        var useCase = new PersistTransactionUseCase(repository);
        var input = new PersistTransactionInput("Mercado", 0, Category.GROCERIES);

        assertThrows(IllegalArgumentException.class, () -> useCase.execute(input));
        verifyNoInteractions(repository);
    }

    @Test
    void sumsCentsAsReais() {
        when(repository.findAllByCategory(Category.GROCERIES))
                .thenReturn(List.of(new Transaction("Mercado", 1050, Category.GROCERIES)));

        var summary = new SummarizeExpensesUseCase(repository).execute();

        assertEquals(new BigDecimal("10.50"), summary.total());
    }
}
