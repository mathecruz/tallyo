package dev.matheuscruz.presentation;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.matheuscruz.domain.Categories;
import dev.matheuscruz.domain.CategoryTotal;
import dev.matheuscruz.domain.Record;
import dev.matheuscruz.domain.RecordRepository;
import dev.matheuscruz.domain.Transactions;
import dev.matheuscruz.presentation.data.CreateRecordRequest;
import dev.matheuscruz.presentation.data.PageRecord;
import dev.matheuscruz.presentation.data.RecordItemResponse;
import dev.matheuscruz.presentation.data.UpdateRecordRequest;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.quarkus.test.security.jwt.Claim;
import io.quarkus.test.security.jwt.JwtSecurity;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class RecordResourceTest {

    static final String USER_ID = "user-1";
    static final String OTHER_USER_ID = "user-2";

    @Inject
    RecordRepository recordRepository;

    @BeforeEach
    @Transactional
    void setUp() {
        recordRepository.deleteAll();
    }

    @Test
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should update all fields when valid UpdateRecordRequest is provided")
    void should_updateAllFields_when_validUpdateRecordRequestIsProvided() {
        Long id = persistRecord(USER_ID);
        var request = new UpdateRecordRequest(new BigDecimal("99.90"), "Curso de Java", Transactions.OUT,
                Categories.KNOWLEDGE, LocalDate.of(2025, 1, 15));

        given().contentType("application/json").body(request).when().put("/api/records/" + id).then().log()
                .ifValidationFails().statusCode(204);

        Record updated = findById(id);
        assertThat(updated.getAmount()).isEqualByComparingTo("99.90");
        assertThat(updated.getDescription()).isEqualTo("Curso de Java");
        assertThat(updated.getTransaction()).isEqualTo(Transactions.OUT);
        assertThat(updated.getCategory()).isEqualTo(Categories.KNOWLEDGE);
        assertThat(updated.getTransactionDate()).isEqualTo(LocalDate.of(2025, 1, 15));
    }

    @Test
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should set category to NONE when transaction is changed to IN")
    void should_setCategoryToNone_when_transactionIsChangedToIn() {
        Long id = persistRecord(USER_ID);
        var request = new UpdateRecordRequest(new BigDecimal("10.00"), "Salário", Transactions.IN, Categories.COMFORT,
                LocalDate.of(2025, 1, 15));

        given().contentType("application/json").body(request).when().put("/api/records/" + id).then().log()
                .ifValidationFails().statusCode(204);

        assertThat(findById(id).getCategory()).isEqualTo(Categories.NONE);
    }

    @Test
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should return Not Found when record belongs to another user")
    void should_returnNotFound_when_recordBelongsToAnotherUser() {
        Long id = persistRecord(OTHER_USER_ID);
        var request = new UpdateRecordRequest(new BigDecimal("99.90"), "Hacked", Transactions.IN, null,
                LocalDate.of(2025, 1, 15));

        given().contentType("application/json").body(request).when().put("/api/records/" + id).then().log()
                .ifValidationFails().statusCode(404);

        assertThat(findById(id).getDescription()).isEqualTo("Mercado");
    }

    @Test
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should return Bad Request when transaction date is missing")
    void should_returnBadRequest_when_transactionDateIsMissing() {
        Long id = persistRecord(USER_ID);
        var request = new UpdateRecordRequest(new BigDecimal("99.90"), "Mercado", Transactions.OUT,
                Categories.FIXED_COSTS, null);

        given().contentType("application/json").body(request).when().put("/api/records/" + id).then().log()
                .ifValidationFails().statusCode(400);
    }

    @Test
    @DisplayName("should return Unauthorized when user is not authenticated")
    void should_returnUnauthorized_when_userIsNotAuthenticated() {
        var request = new UpdateRecordRequest(new BigDecimal("99.90"), "Mercado", Transactions.OUT,
                Categories.FIXED_COSTS, LocalDate.of(2025, 1, 15));

        given().contentType("application/json").body(request).when().put("/api/records/1").then().log()
                .ifValidationFails().statusCode(401);
    }

    @Test
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should return the transaction date when records are listed")
    void should_returnTransactionDate_when_recordsAreListed() {
        persistRecord(USER_ID);

        var page = given().queryParam("page", 0).queryParam("limit", 10).when().get("/api/records").then().log()
                .ifValidationFails().statusCode(200).extract().as(PageRecord.class);

        assertThat(page.items()).hasSize(1);
        assertThat(page.items().getFirst().transactionDate()).isEqualTo(LocalDate.of(2024, 12, 31));
    }

    @Test
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should return expenses by category when user has records")
    void should_returnExpensesByCategory_when_userHasRecords() {
        persistSample();

        var response = getRecords("");

        assertThat(response.expensesByCategory()).extracting(CategoryTotal::category, total -> total.total().intValue())
                .containsExactly(tuple(Categories.FIXED_COSTS, 500), tuple(Categories.PLEASURES, 30));
    }

    @Test
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should return newest records first when user has records")
    void should_returnNewestRecordsFirst_when_userHasRecords() {
        persistSample();

        var response = getRecords("");

        assertThat(response.items()).extracting(RecordItemResponse::description).containsExactly("Energy", "Cinema",
                "Rent", "Salary");
    }

    @Test
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should sort by transaction date when a record is older than its creation")
    void should_sortByTransactionDate_when_recordIsOlderThanItsCreation() {
        persistRecord(USER_ID, "Rent", "400.00", Transactions.OUT, Categories.FIXED_COSTS);
        persistRecord(USER_ID);

        assertThat(getRecords("").items()).extracting(RecordItemResponse::description).containsExactly("Rent",
                "Mercado");
    }

    @Test
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should return only the category records when category is provided")
    void should_returnOnlyCategoryRecords_when_categoryIsProvided() {
        persistSample();

        var response = getRecords("&category=FIXED_COSTS");

        assertThat(response.items()).extracting(RecordItemResponse::description).containsExactly("Energy", "Rent");
        assertThat(response.totalRecords()).isEqualTo(2);
        assertThat(response.totalExpenses()).isEqualByComparingTo("530");
    }

    @Test
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should create the record for the signed-in user when valid CreateRecordRequest is provided")
    void should_createRecordForSignedInUser_when_validCreateRecordRequestIsProvided() {
        var request = new CreateRecordRequest(new BigDecimal("45.90"), "Feira", Transactions.OUT, Categories.COMFORT,
                LocalDate.of(2025, 1, 15));

        given().contentType("application/json").body(request).when().post("/api/records").then().log()
                .ifValidationFails().statusCode(201);

        Record created = QuarkusTransaction.requiringNew().call(() -> recordRepository.listAll()).getFirst();
        assertThat(created.getUserId()).isEqualTo(USER_ID);
        assertThat(created.getAmount()).isEqualByComparingTo("45.90");
        assertThat(created.getDescription()).isEqualTo("Feira");
        assertThat(created.getCategory()).isEqualTo(Categories.COMFORT);
        assertThat(created.getTransactionDate()).isEqualTo(LocalDate.of(2025, 1, 15));
    }

    @Test
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should use today and no category when income has only the required fields")
    void should_useTodayAndNoCategory_when_incomeHasOnlyRequiredFields() {
        var request = new CreateRecordRequest(new BigDecimal("1000.00"), "Salário", Transactions.IN, null, null);

        given().contentType("application/json").body(request).when().post("/api/records").then().log()
                .ifValidationFails().statusCode(201);

        Record created = QuarkusTransaction.requiringNew().call(() -> recordRepository.listAll()).getFirst();
        assertThat(created.getCategory()).isEqualTo(Categories.NONE);
        assertThat(created.getTransactionDate()).isEqualTo(LocalDate.now(Record.ZONE));
    }

    @Test
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should return Bad Request when amount is missing on creation")
    void should_returnBadRequest_when_amountIsMissingOnCreation() {
        var request = new CreateRecordRequest(null, "Feira", Transactions.OUT, Categories.COMFORT, null);

        given().contentType("application/json").body(request).when().post("/api/records").then().log()
                .ifValidationFails().statusCode(400);
    }

    private PageRecord getRecords(String filter) {
        return given().when().get("/api/records?page=0&limit=10" + filter).then().log().ifValidationFails()
                .statusCode(200).extract().as(PageRecord.class);
    }

    private void persistSample() {
        persistRecord(USER_ID, "Salary", "1000.00", Transactions.IN, null);
        persistRecord(USER_ID, "Rent", "400.00", Transactions.OUT, Categories.FIXED_COSTS);
        persistRecord(USER_ID, "Cinema", "30.00", Transactions.OUT, Categories.PLEASURES);
        persistRecord(USER_ID, "Energy", "100.00", Transactions.OUT, Categories.FIXED_COSTS);
        persistRecord(OTHER_USER_ID, "Dinner", "70.00", Transactions.OUT, Categories.PLEASURES);
    }

    private void persistRecord(String userId, String description, String amount, Transactions transaction,
            Categories category) {
        Record record = new Record.Builder().userId(userId).amount(new BigDecimal(amount)).description(description)
                .transaction(transaction).category(category).build();
        QuarkusTransaction.requiringNew().run(() -> recordRepository.persist(record));
    }

    private Long persistRecord(String userId) {
        Record record = new Record.Builder().userId(userId).amount(new BigDecimal("50.00")).description("Mercado")
                .transaction(Transactions.OUT).category(Categories.FIXED_COSTS)
                .transactionDate(LocalDate.of(2024, 12, 31)).build();
        QuarkusTransaction.requiringNew().run(() -> recordRepository.persist(record));
        return record.getId();
    }

    private Record findById(Long id) {
        return QuarkusTransaction.requiringNew().call(() -> recordRepository.findById(id));
    }
}
