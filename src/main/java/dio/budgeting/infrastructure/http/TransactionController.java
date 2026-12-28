package dio.budgeting.infrastructure.http;

import dio.budgeting.application.ListTransactionsByCategoryUseCase;
import dio.budgeting.application.PersistTransactionUseCase;
import dio.budgeting.application.SummarizeExpensesUseCase;
import dio.budgeting.domain.Category;
import dio.budgeting.infrastructure.http.request.TransactionRequest;
import dio.budgeting.infrastructure.http.response.TransactionResponse;
import org.springframework.ai.audio.transcription.TranscriptionModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.List;
import dio.budgeting.application.SchedulePaymentUseCase;
import java.time.LocalDate;

@RestController
@RequestMapping("/transactions")
public class TransactionController {
    private final SummarizeExpensesUseCase summarizeExpensesUseCase;
    private final PersistTransactionUseCase persistTransactionUseCase;
    private final ListTransactionsByCategoryUseCase listTransactionsByCategoryUseCase;

    private final TranscriptionModel transcriptionModel;
    private final ChatClient chatClient;
    private final SchedulePaymentUseCase schedulePaymentUseCase;
    private final String systemText;

    public TransactionController(PersistTransactionUseCase persistTransactionUseCase,
                                 ListTransactionsByCategoryUseCase listTransactionsByCategoryUseCase,
                                 TranscriptionModel transcriptionModel,
                                 @Value("classpath:prompts/system-message.st") Resource systemPrompt,
                                 ChatClient.Builder chatClientBuilder,
                                 SchedulePaymentUseCase schedulePaymentUseCase,
                                 SummarizeExpensesUseCase summarizeExpensesUseCase) throws IOException {
        this.summarizeExpensesUseCase = summarizeExpensesUseCase;
        this.persistTransactionUseCase = persistTransactionUseCase;
        this.listTransactionsByCategoryUseCase = listTransactionsByCategoryUseCase;
        this.transcriptionModel = transcriptionModel;
        this.chatClient = chatClientBuilder
                .defaultTools(persistTransactionUseCase, listTransactionsByCategoryUseCase, summarizeExpensesUseCase, schedulePaymentUseCase)
                .build();
        this.systemText = systemPrompt.getContentAsString(Charset.defaultCharset());
        this.schedulePaymentUseCase = schedulePaymentUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse createTransaction(@RequestBody TransactionRequest request) {
        var transaction = persistTransactionUseCase.execute(request.toInput());
        return TransactionResponse.from(transaction);
    }

    @GetMapping("/summary")
    public SummarizeExpensesUseCase.Summary summary() {
        return summarizeExpensesUseCase.execute();
    }

    @GetMapping("/{category}")
    public List<TransactionResponse> readTransactions(@PathVariable Category category) {
        return listTransactionsByCategoryUseCase.execute(category).stream().map(TransactionResponse::from).toList();
    }

    @GetMapping("/scheduled")
    public List<SchedulePaymentUseCase.Output> scheduled() {
        return schedulePaymentUseCase.upcoming();
    }

    public record AiReply(String command, String reply) {
    }

    @PostMapping(value = "/ai", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    AiReply command(@RequestParam("file") MultipartFile file) {
        var command = transcriptionModel.transcribe(file.getResource());
        var reply = chatClient.prompt()
                .system(s -> s.text(systemText + "\nHoje é " + LocalDate.now(SchedulePaymentUseCase.ZONE) + "."))
                .user(command)
                .call()
                .content();
        return new AiReply(command, reply);
    }
}
