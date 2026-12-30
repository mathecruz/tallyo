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
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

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
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should return Not Found when the record to update does not exist")
    void should_returnNotFound_when_recordToUpdateDoesNotExist() {
        var request = new UpdateRecordRequest(new BigDecimal("99.90"), "Mercado", Transactions.OUT,
                Categories.FIXED_COSTS, LocalDate.of(2025, 1, 15));

        given().contentType("application/json").body(request).when().put("/api/records/" + Long.MAX_VALUE).then().log()
                .ifValidationFails().statusCode(404);
    }

    @Test
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should use the general category when an expense is updated without category")
    void should_useGeneralCategory_when_expenseIsUpdatedWithoutCategory() {
        Long id = persistRecord(USER_ID);
        var request = new UpdateRecordRequest(new BigDecimal("50.00"), "Mercado", Transactions.OUT, null,
                LocalDate.of(2025, 1, 15));

        given().contentType("application/json").body(request).when().put("/api/records/" + id).then().log()
                .ifValidationFails().statusCode(204);

        assertThat(findById(id).getCategory()).isEqualTo(Categories.GENERAL);
    }

    @ParameterizedTest(name = "amount={0}, description={1}, transaction={2}")
    @CsvSource(value = { "NULL,Hacked,OUT", "-0.01,Hacked,OUT", "10.00,NULL,OUT", "10.00,'',OUT", "10.00,'   ',OUT",
            "10.00,Hacked,NULL" }, nullValues = "NULL")
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should return Bad Request and keep the record when a field is invalid on update")
    void should_returnBadRequestAndKeepRecord_when_fieldIsInvalidOnUpdate(BigDecimal amount, String description,
            Transactions transaction) {
        Long id = persistRecord(USER_ID);
        var request = new UpdateRecordRequest(amount, description, transaction, Categories.KNOWLEDGE,
                LocalDate.of(2025, 1, 15));

        given().contentType("application/json").body(request).when().put("/api/records/" + id).then().log()
                .ifValidationFails().statusCode(400);

        Record kept = findById(id);
        assertThat(kept.getAmount()).isEqualByComparingTo("50.00");
        assertThat(kept.getDescription()).isEqualTo("Mercado");
        assertThat(kept.getCategory()).isEqualTo(Categories.FIXED_COSTS);
        assertThat(kept.getTransactionDate()).isEqualTo(LocalDate.of(2024, 12, 31));
    }

    @Test
    @DisplayName("should return Unauthorized when user is not authenticated")
    void should_returnUnauthorized_when_userIsNotAuthenticated() {
        var request = new UpdateRecordRequest(new BigDecimal("99.90"), "Mercado", Transactions.OUT,
                Categories.FIXED_COSTS, LocalDate.of(2025, 1, 15));

        given().contentType("application/json").body(request).when().put("/api/records/1").then().log()
                .ifValidationFails().statusCode(401);
    }

    @ParameterizedTest(name = "{0} {1}")
    @CsvSource({ "GET,/api/records", "POST,/api/records", "DELETE,/api/records/1" })
    @DisplayName("should return Unauthorized when the request has no session")
    void should_returnUnauthorized_when_requestHasNoSession(String method, String path) {
        given().contentType("application/json").when().request(method, path).then().log().ifValidationFails()
                .statusCode(401);
    }

    @Test
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should return every field of the record when records are listed")
    void should_returnEveryField_when_recordsAreListed() {
        Long id = persistRecord(USER_ID);

        RecordItemResponse item = getRecords("").items().getFirst();

        assertThat(item.id()).isEqualTo(id);
        assertThat(item.amount()).isEqualByComparingTo("50.00");
        assertThat(item.description()).isEqualTo("Mercado");
        assertThat(item.transaction()).isEqualTo("OUT");
        assertThat(item.category()).isEqualTo("FIXED_COSTS");
        assertThat(item.createdAt()).isEqualTo(
                findById(id).getCreatedAt().atZone(Record.ZONE).format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
    }

    @Test
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should return an empty page when only another user has records")
    void should_returnEmptyPage_when_onlyAnotherUserHasRecords() {
        persistRecord(OTHER_USER_ID);

        var response = getRecords("");

        assertThat(response.items()).isEmpty();
        assertThat(response.totalRecords()).isZero();
        assertThat(response.totalExpenses()).isEqualByComparingTo("0");
        assertThat(response.totalIn()).isEqualByComparingTo("0");
        assertThat(response.expensesByCategory()).isEmpty();
    }

    @Test
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should return the totals of the signed-in user when another user has records")
    void should_returnTotalsOfSignedInUser_when_anotherUserHasRecords() {
        persistSample();

        var response = getRecords("");

        assertThat(response.totalRecords()).isEqualTo(4);
        assertThat(response.totalIn()).isEqualByComparingTo("1000");
        assertThat(response.totalExpenses()).isEqualByComparingTo("530");
    }

    @Test
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should return the requested page when page and limit are provided")
    void should_returnRequestedPage_when_pageAndLimitAreProvided() {
        persistSample();

        var first = getPage(0, 2);
        var second = getPage(1, 2);
        var beyondTheEnd = getPage(2, 2);

        assertThat(first.items()).extracting(RecordItemResponse::description).containsExactly("Energy", "Cinema");
        assertThat(second.items()).extracting(RecordItemResponse::description).containsExactly("Rent", "Salary");
        assertThat(beyondTheEnd.items()).isEmpty();
        assertThat(List.of(first, second, beyondTheEnd)).extracting(PageRecord::totalRecords).containsOnly(4L);
        assertThat(List.of(first, second, beyondTheEnd)).extracting(page -> page.totalExpenses().intValue())
                .containsOnly(530);
    }

    @Test
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should return the first ten records when page and limit are missing")
    void should_returnFirstTenRecords_when_pageAndLimitAreMissing() {
        IntStream.rangeClosed(1, 11)
                .forEach(i -> persistRecord(USER_ID, "Record " + i, "1.00", Transactions.OUT, Categories.FIXED_COSTS));

        var response = given().when().get("/api/records").then().log().ifValidationFails().statusCode(200).extract()
                .as(PageRecord.class);

        assertThat(response.items()).hasSize(10);
        assertThat(response.items().getFirst().description()).isEqualTo("Record 11");
        assertThat(response.totalRecords()).isEqualTo(11);
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({ "page=-1,getRecords.page", "page=21474837,getRecords.page", "page=2147483647,getRecords.page",
            "limit=0,getRecords.limit", "limit=-1,getRecords.limit", "limit=101,getRecords.limit",
            "limit=2147483647,getRecords.limit" })
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should return Bad Request when page or limit is out of range")
    void should_returnBadRequest_when_pageOrLimitIsOutOfRange(String query, String invalidField) {
        var response = given().when().get("/api/records?" + query);

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getList("violations.field", String.class)).containsExactly(invalidField);
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = { "page=abc", "page=1.5", "limit=abc", "limit=99999999999" })
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should return Not Found when page or limit is not an integer")
    void should_returnNotFound_when_pageOrLimitIsNotAnInteger(String query) {
        given().when().get("/api/records?" + query).then().log().ifValidationFails().statusCode(404);
    }

    @Test
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should return the first ten records when page and limit are empty")
    void should_returnFirstTenRecords_when_pageAndLimitAreEmpty() {
        IntStream.rangeClosed(1, 11)
                .forEach(i -> persistRecord(USER_ID, "Record " + i, "1.00", Transactions.OUT, Categories.FIXED_COSTS));

        var response = given().when().get("/api/records?page=&limit=").then().log().ifValidationFails().statusCode(200)
                .extract().as(PageRecord.class);

        assertThat(response.items()).hasSize(10);
        assertThat(response.items().getFirst().description()).isEqualTo("Record 11");
    }

    @Test
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should return an empty page when page and limit are the largest allowed")
    void should_returnEmptyPage_when_pageAndLimitAreTheLargestAllowed() {
        persistSample();

        var response = getPage(21474836, 100);

        assertThat(response.items()).isEmpty();
        assertThat(response.totalRecords()).isEqualTo(4);
    }

    @Test
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should return no records when the category has no expenses")
    void should_returnNoRecords_when_categoryHasNoExpenses() {
        persistSample();

        var response = getRecords("&category=KNOWLEDGE");

        assertThat(response.items()).isEmpty();
        assertThat(response.totalRecords()).isZero();
    }

    @Test
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should leave income out when category is provided")
    void should_leaveIncomeOut_when_categoryIsProvided() {
        persistSample();

        var response = getRecords("&category=NONE");

        assertThat(response.items()).isEmpty();
        assertThat(response.totalRecords()).isZero();
        assertThat(response.totalIn()).isEqualByComparingTo("1000");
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

    @Test
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should return the location of the record when it is created")
    void should_returnLocationOfRecord_when_itIsCreated() {
        var request = new CreateRecordRequest(new BigDecimal("45.90"), "Feira", Transactions.OUT, Categories.COMFORT,
                LocalDate.of(2025, 1, 15));

        String location = given().contentType("application/json").body(request).when().post("/api/records").then().log()
                .ifValidationFails().statusCode(201).extract().header("Location");

        assertThat(location).endsWith("/api/records/" + allRecords().getFirst().getId());
    }

    @Test
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should use the general category when an expense is created without category")
    void should_useGeneralCategory_when_expenseIsCreatedWithoutCategory() {
        var request = new CreateRecordRequest(new BigDecimal("45.90"), "Feira", Transactions.OUT, null, null);

        given().contentType("application/json").body(request).when().post("/api/records").then().log()
                .ifValidationFails().statusCode(201);

        assertThat(allRecords().getFirst().getCategory()).isEqualTo(Categories.GENERAL);
    }

    @Test
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should ignore the category when an income is created with one")
    void should_ignoreCategory_when_incomeIsCreatedWithOne() {
        var request = new CreateRecordRequest(new BigDecimal("1000.00"), "Salário", Transactions.IN, Categories.COMFORT,
                null);

        given().contentType("application/json").body(request).when().post("/api/records").then().log()
                .ifValidationFails().statusCode(201);

        assertThat(allRecords().getFirst().getCategory()).isEqualTo(Categories.NONE);
    }

    @ParameterizedTest(name = "amount={0}, description={1}, transaction={2}")
    @CsvSource(value = { "-0.01,Feira,OUT", "10.00,NULL,OUT", "10.00,'',OUT", "10.00,'   ',OUT",
            "10.00,Feira,NULL" }, nullValues = "NULL")
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should return Bad Request and create nothing when a field is invalid on creation")
    void should_returnBadRequestAndCreateNothing_when_fieldIsInvalidOnCreation(BigDecimal amount, String description,
            Transactions transaction) {
        var request = new CreateRecordRequest(amount, description, transaction, Categories.COMFORT, null);

        given().contentType("application/json").body(request).when().post("/api/records").then().log()
                .ifValidationFails().statusCode(400);

        assertThat(allRecords()).isEmpty();
    }

    @Test
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should return Bad Request when description is longer than 255 characters")
    void should_returnBadRequest_when_descriptionIsLongerThan255Characters() {
        var request = new CreateRecordRequest(new BigDecimal("45.90"), "a".repeat(256), Transactions.OUT,
                Categories.COMFORT, null);

        given().contentType("application/json").body(request).when().post("/api/records").then().log()
                .ifValidationFails().statusCode(400);

        assertThat(allRecords()).isEmpty();
    }

    @Test
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should return Bad Request when transaction is unknown")
    void should_returnBadRequest_when_transactionIsUnknown() {
        String request = """
                {"amount": 45.90, "description": "Feira", "transaction": "TRANSFER"}
                """;

        given().contentType("application/json").body(request).when().post("/api/records").then().log()
                .ifValidationFails().statusCode(400);

        assertThat(allRecords()).isEmpty();
    }

    @Test
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should delete the record when it belongs to the signed-in user")
    void should_deleteRecord_when_itBelongsToSignedInUser() {
        Long id = persistRecord(USER_ID);
        Long kept = persistRecord(USER_ID);

        given().when().delete("/api/records/" + id).then().log().ifValidationFails().statusCode(204);

        assertThat(allRecords()).extracting(Record::getId).containsExactly(kept);
    }

    @Test
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should keep the record when it belongs to another user")
    void should_keepRecord_when_itBelongsToAnotherUser() {
        Long id = persistRecord(OTHER_USER_ID);

        given().when().delete("/api/records/" + id).then().log().ifValidationFails().statusCode(204);

        assertThat(findById(id)).isNotNull();
    }

    @Test
    @TestSecurity(user = USER_ID)
    @JwtSecurity(claims = @Claim(key = "upn", value = USER_ID))
    @DisplayName("should return No Content when the record to delete does not exist")
    void should_returnNoContent_when_recordToDeleteDoesNotExist() {
        Long kept = persistRecord(USER_ID);

        given().when().delete("/api/records/" + Long.MAX_VALUE).then().log().ifValidationFails().statusCode(204);

        assertThat(findById(kept)).isNotNull();
    }

    private PageRecord getRecords(String filter) {
        return given().when().get("/api/records?page=0&limit=10" + filter).then().log().ifValidationFails()
                .statusCode(200).extract().as(PageRecord.class);
    }

    private PageRecord getPage(int page, int limit) {
        return given().queryParam("page", page).queryParam("limit", limit).when().get("/api/records").then().log()
                .ifValidationFails().statusCode(200).extract().as(PageRecord.class);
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

    private List<Record> allRecords() {
        return QuarkusTransaction.requiringNew().call(() -> recordRepository.listAll());
    }
}
