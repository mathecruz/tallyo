package dev.matheuscruz.infra.queue;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.matheuscruz.domain.Record;
import dev.matheuscruz.domain.RecordRepository;
import dev.matheuscruz.domain.Transactions;
import dev.matheuscruz.domain.User;
import dev.matheuscruz.domain.UserRepository;
import dev.matheuscruz.infra.ai.AiUserContext;
import dev.matheuscruz.infra.ai.TextAiService;
import dev.matheuscruz.infra.ai.data.AiOperations;
import dev.matheuscruz.infra.ai.data.AllRecognizedOperations;
import dev.matheuscruz.infra.ai.data.RecognizedOperation;
import dev.matheuscruz.infra.ai.data.RecognizedTransaction;
import dev.matheuscruz.infra.ai.tools.GetBalanceTool;
import dev.matheuscruz.infra.outbox.OutboxMessage;
import dev.matheuscruz.infra.outbox.OutboxMessageRepository;
import dev.matheuscruz.infra.phone.PhoneVerification;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.enterprise.context.control.ActivateRequestContext;
import jakarta.inject.Inject;
import java.math.BigDecimal;
import java.util.List;
import org.eclipse.microprofile.reactive.messaging.Message;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class SQSTest {

    static final String PHONE = "5511999999999";

    @Inject
    SQS sqs;

    @Inject
    UserRepository userRepository;

    @Inject
    RecordRepository recordRepository;

    @Inject
    OutboxMessageRepository outboxMessageRepository;

    @Inject
    PhoneVerification phoneVerification;

    @Inject
    AiUserContext aiUserContext;

    @Inject
    ObjectMapper objectMapper;

    @Inject
    GetBalanceTool getBalanceTool;

    @BeforeEach
    void setUp() {
        QuarkusTransaction.requiringNew().run(() -> {
            outboxMessageRepository.deleteAll();
            recordRepository.deleteAll();
            userRepository.deleteAll();
        });
    }

    @Test
    void should_linkPhone_when_ownerSendsTheCode() {
        String userId = createUser("john@email.com");
        String message = startVerification(userId);
        assertThat(userRepository.findByPhoneNumber(PHONE)).isEmpty();

        receive(PHONE, message);

        assertThat(userRepository.findByPhoneNumber(PHONE)).get().extracting(User::getId).isEqualTo(userId);
        assertThat(lastReply()).contains("Telefone confirmado");
    }

    @Test
    void should_notLinkPhone_when_codeComesFromAnotherNumber() {
        String message = startVerification(createUser("john@email.com"));

        receive("5511888888888", message);

        assertThat(userRepository.findByPhoneNumber(PHONE)).isEmpty();
        assertThat(userRepository.findByPhoneNumber("5511888888888")).isEmpty();
        assertThat(lastReply()).contains("Código inválido");
    }

    @Test
    void should_movePhone_when_itsHolderConfirmsAnotherAccount() {
        String oldUser = createUser("old@email.com");
        receive(PHONE, startVerification(oldUser));
        String newUser = createUser("new@email.com");

        receive(PHONE, startVerification(newUser));

        assertThat(userRepository.findByPhoneNumber(PHONE)).get().extracting(User::getId).isEqualTo(newUser);
    }

    @Test
    void should_notRecordAnything_when_phoneIsNotConfirmed() {
        createUser("john@email.com");

        receive(PHONE, "mercado 45,90");

        assertThat(recordRepository.count()).isZero();
        assertThat(lastReply()).contains("ainda não está ligado");
    }

    @Test
    @ActivateRequestContext
    void should_readBalanceOfSender_when_modelCallsTheTool() {
        String userId = createUser("john@email.com");
        receive(PHONE, startVerification(userId));
        QuarkusTransaction.requiringNew().run(() -> {
            recordRepository.persist(income(userId, "10.00"));
            recordRepository.persist(income("another-user", "999.00"));
        });
        TextAiService model = message -> new AllRecognizedOperations(
                List.of(new RecognizedOperation(AiOperations.GET_BALANCE, new RecognizedTransaction(BigDecimal.ZERO,
                        "Saldo " + getBalanceTool.getBalance(), Transactions.OUT, false, null))));
        SQS sqsWithModel = new SQS(objectMapper, model, recordRepository, userRepository, outboxMessageRepository,
                aiUserContext, phoneVerification, "queue");

        receive(sqsWithModel, PHONE, "qual o meu saldo?");

        assertThat(lastReply()).contains("Saldo 10.00");
    }

    private String createUser(String email) {
        User user = User.create(email, "hash", "John", "Doe", PHONE);
        QuarkusTransaction.requiringNew().run(() -> userRepository.persist(user));
        return user.getId();
    }

    private String startVerification(String userId) {
        return QuarkusTransaction.requiringNew()
                .call(() -> phoneVerification.start(userRepository.findByUserId(userId).orElseThrow()));
    }

    private Record income(String userId, String amount) {
        return new Record.Builder().userId(userId).amount(new BigDecimal(amount)).description("income")
                .transaction(Transactions.IN).build();
    }

    private void receive(String sender, String text) {
        receive(sqs, sender, text);
    }

    private void receive(SQS queue, String sender, String text) {
        queue.receiveMessages(Message.of("""
                {"sender":"%s","kind":"TEXT","messageId":"id","status":"READ","messageBody":"%s"}
                """.formatted(sender, text))).toCompletableFuture().join();
    }

    private String lastReply() {
        return outboxMessageRepository.find("order by createdAt desc").firstResultOptional()
                .map(OutboxMessage::getPayload).orElseThrow();
    }
}
