package dev.matheuscruz.presentation;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

import dev.matheuscruz.domain.User;
import dev.matheuscruz.domain.UserRepository;
import dev.matheuscruz.infra.security.AttemptLimiter;
import dev.matheuscruz.infra.security.BCryptAdapter;
import dev.matheuscruz.infra.security.SessionCookie;
import dev.matheuscruz.presentation.UserResource.UpdateUserRequest;
import dev.matheuscruz.presentation.data.SignInRequest;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@QuarkusTest
public class UserResourceTest {

    static final String EMAIL = "john@email.com";
    static final String PASSWORD = "password-1234";
    static final String PHONE = "5511999999999";

    @Inject
    UserRepository userRepository;

    @Inject
    AttemptLimiter limiter;

    @Inject
    EntityManager entityManager;

    User john;

    @BeforeEach
    void setUp() {
        limiter.resetAll();
        john = User.create(EMAIL, BCryptAdapter.encrypt(PASSWORD), "John", "Doe", PHONE);
        QuarkusTransaction.requiringNew().run(() -> {
            userRepository.deleteAll();
            userRepository.persist(john);
        });
    }

    @Test
    void should_notReturnPassword_when_userIsUpdated() {
        Response response = update("Johnny", "new@email.com", "+5511888888888");

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.asString()).doesNotContain("password").doesNotContain("$2a$");
        assertThat(response.jsonPath().getString("firstName")).isEqualTo("Johnny");
        assertThat(response.jsonPath().getString("phoneNumber")).isNull();
        assertThat(response.jsonPath().getString("pendingPhoneNumber")).isEqualTo("5511888888888");
        assertThat(userRepository.findByEmail("new@email.com")).isPresent();
        assertThat(userRepository.findByEmail(EMAIL)).isEmpty();
    }

    @ParameterizedTest
    @CsvSource(value = { "John,invalid,5511999999999", "John,'',5511999999999", "John,NULL,5511999999999",
            "John,john@email.com,abc", "John,john@email.com,NULL",
            "NULL,john@email.com,5511999999999" }, nullValues = "NULL")
    void should_returnBadRequest_when_fieldIsInvalid(String firstName, String email, String phoneNumber) {
        assertThat(update(firstName, email, phoneNumber).statusCode()).isEqualTo(400);
    }

    @Test
    void should_returnConflict_when_emailBelongsToAnotherUser() {
        QuarkusTransaction.requiringNew().run(
                () -> userRepository.persist(User.create("mary@email.com", "hash", "Mary", "Doe", "5511777777777")));

        assertThat(update("John", "mary@email.com", PHONE).statusCode()).isEqualTo(409);
    }

    @Test
    void should_storeOnlyEncryptedContacts_when_userIsPersisted() {
        Object[] row = (Object[]) entityManager
                .createNativeQuery("select email, email_hash, pending_phone_number from users").getSingleResult();

        assertThat(row).doesNotContainNull().doesNotContain(EMAIL, PHONE);
    }

    private Response update(String firstName, String email, String phoneNumber) {
        return authenticated().contentType("application/json")
                .body(new UpdateUserRequest(firstName, "Doe", email, phoneNumber, john.getId())).put("/api/users");
    }

    private RequestSpecification authenticated() {
        String token = given().contentType("application/json").body(new SignInRequest(EMAIL, PASSWORD))
                .post("/api/sign-in").cookie(SessionCookie.NAME);
        return given().cookie(SessionCookie.NAME, token).header("X-Requested-With", "tallyo");
    }
}
