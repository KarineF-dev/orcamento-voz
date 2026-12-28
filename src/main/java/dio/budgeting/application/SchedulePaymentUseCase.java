package dio.budgeting.application;

import dio.budgeting.domain.*;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class SchedulePaymentUseCase {
    public static final ZoneId ZONE = ZoneId.of("America/Sao_Paulo");
    private final ScheduledPaymentRepository repository;

    public SchedulePaymentUseCase(ScheduledPaymentRepository repository) {
        this.repository = repository;
    }

    public record Output(String id, String description, Category category, BigDecimal value, LocalDate dueDate, boolean monthly) {
        static Output from(ScheduledPayment p) {
            return new Output(p.id().toString(), p.description(), p.category(),
                    BigDecimal.valueOf(p.amount(), 2),
                    p.nextDueDate(LocalDate.now(ZONE)), p.monthly());
        }
    }

    @Tool(name = "schedule-payment", description = "Agenda um pagamento futuro, único ou uma conta mensal como água, luz ou internet")
    public Output schedule(@ToolParam(description = "Descrição") String description,
                           @ToolParam(description = "Valor em centavos") long amount,
                           @ToolParam(description = "Categoria") Category category,
                           @ToolParam(description = "Vencimento no formato AAAA-MM-DD") String dueDate,
                           @ToolParam(description = "true se a conta se repete todo mês") boolean monthly) {
        if (description == null || description.isBlank() || amount <= 0 || category == null) {
            throw new IllegalArgumentException("Informe descrição, valor positivo e categoria");
        }
        LocalDate date;
        try {
            date = LocalDate.parse(dueDate);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Data inválida");
        }
        if (date.isBefore(LocalDate.now(ZONE))) {
            throw new IllegalArgumentException("A data não pode estar no passado");
        }
        return Output.from(repository.save(
                new ScheduledPayment(UUID.randomUUID(), description, amount, category, date, monthly)));
    }

    @Tool(name = "list-scheduled-payments", description = "Lista os próximos pagamentos agendados")
    public List<Output> upcoming() {
        var today = LocalDate.now(ZONE);
        return repository.findAll().stream()
                .filter(p -> !p.nextDueDate(today).isBefore(today))
                .sorted(Comparator.comparing((ScheduledPayment p) -> p.nextDueDate(today)))
                .map(Output::from)
                .toList();
    }
}
