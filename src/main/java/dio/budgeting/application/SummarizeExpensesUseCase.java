package dio.budgeting.application;

import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class SummarizeExpensesUseCase {
    private final TransactionRepository transactionRepository;

    public SummarizeExpensesUseCase(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public record Summary(Map<Category, BigDecimal> byCategory, BigDecimal total) {
    }

    @Tool(name = "summarize-expenses", description = "Retorna o total gasto em reais, geral e por categoria")
    public Summary execute() {
        var byCategory = new LinkedHashMap<Category, BigDecimal>();
        long total = 0;
        for (var category : Category.values()) {
            long cents = transactionRepository.findAllByCategory(category).stream()
                    .mapToLong(Transaction::getAmount)
                    .sum();
            byCategory.put(category, BigDecimal.valueOf(cents, 2));
            total += cents;
        }
        return new Summary(byCategory, BigDecimal.valueOf(total, 2));
    }
}
