package dev.matheuscruz.presentation;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.matheuscruz.domain.Categories;
import dev.matheuscruz.domain.Record;
import dev.matheuscruz.domain.RecordRepository;
import dev.matheuscruz.domain.Transactions;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.quarkus.test.security.jwt.Claim;
import io.quarkus.test.security.jwt.JwtSecurity;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@QuarkusTest
@TestSecurity(user = "user-1")
@JwtSecurity(claims = @Claim(key = "upn", value = "user-1"))
public class RecordResourceTest {

    @Inject
    RecordRepository recordRepository;

    @BeforeEach
    @Transactional
    void setUp() {
        recordRepository.deleteAll();
        persist("user-1", "Salary", "1000.00", Transactions.IN, null);
        persist("user-1", "Rent", "400.00", Transactions.OUT, Categories.FIXED_COSTS);
        persist("user-1", "Cinema", "30.00", Transactions.OUT, Categories.PLEASURES);
        persist("user-1", "Energy", "100.00", Transactions.OUT, Categories.FIXED_COSTS);
        persist("user-2", "Dinner", "70.00", Transactions.OUT, Categories.PLEASURES);
    }

    @Test
    @DisplayName("should return expenses by category when user has records")
    void should_returnExpensesByCategory_when_userHasRecords() {
        var response = getRecords("");

        assertThat(response.expensesByCategory()).extracting(Total::category, total -> total.total().intValue())
                .containsExactly(tuple("FIXED_COSTS", 500), tuple("PLEASURES", 30));
    }

    @Test
    @DisplayName("should return newest records first when user has records")
    void should_returnNewestRecordsFirst_when_userHasRecords() {
        var response = getRecords("");

        assertThat(response.items()).extracting(Item::description).containsExactly("Energy", "Cinema", "Rent",
                "Salary");
    }

    @Test
    @DisplayName("should return only the category records when category is provided")
    void should_returnOnlyCategoryRecords_when_categoryIsProvided() {
        var response = getRecords("&category=FIXED_COSTS");

        assertThat(response.items()).extracting(Item::description).containsExactly("Energy", "Rent");
        assertThat(response.totalRecords()).isEqualTo(2);
        assertThat(response.totalExpenses()).isEqualByComparingTo("530");
    }

    private PageResponse getRecords(String filter) {
        return given().when().get("/api/records?page=0&limit=10" + filter).then().log().ifValidationFails()
                .statusCode(200).extract().as(PageResponse.class);
    }

    private void persist(String userId, String description, String amount, Transactions transaction,
            Categories category) {
        recordRepository.persist(new Record.Builder().userId(userId).description(description)
                .amount(new BigDecimal(amount)).transaction(transaction).category(category).build());
    }

    public record Item(Long id, BigDecimal amount, String description, String transaction, String createdAt,
            String category) {
    }

    public record Total(String category, BigDecimal total) {
    }

    public record PageResponse(List<Item> items, Long totalRecords, BigDecimal totalExpenses, BigDecimal totalIn,
            List<Total> expensesByCategory) {
    }
}
