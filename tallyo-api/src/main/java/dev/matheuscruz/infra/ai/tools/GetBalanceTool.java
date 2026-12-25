package dev.matheuscruz.infra.ai.tools;

import dev.langchain4j.agent.tool.Tool;
import dev.matheuscruz.domain.AmountAndTypeOnly;
import dev.matheuscruz.domain.RecordRepository;
import dev.matheuscruz.domain.Transactions;
import dev.matheuscruz.infra.ai.AiUserContext;
import jakarta.enterprise.context.ApplicationScoped;
import java.math.BigDecimal;
import java.util.List;

@ApplicationScoped
public class GetBalanceTool {

    final RecordRepository recordRepository;
    final AiUserContext userContext;

    public GetBalanceTool(RecordRepository recordRepository, AiUserContext userContext) {
        this.recordRepository = recordRepository;
        this.userContext = userContext;
    }

    @Tool(value = "get the account balance of the current user")
    public BigDecimal getBalance() {
        List<AmountAndTypeOnly> list = this.recordRepository
                .getRecordsWithAmountAndTypeOnlyByUser(userContext.requireUserId());
        return list.stream()
                .map(record -> record.getTransaction().equals(Transactions.OUT)
                        ? record.getAmount().multiply(new BigDecimal(-1))
                        : record.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

    }
}
