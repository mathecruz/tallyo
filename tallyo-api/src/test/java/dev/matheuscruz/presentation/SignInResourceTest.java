package dev.matheuscruz.presentation;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

import dev.matheuscruz.domain.User;
import dev.matheuscruz.domain.UserRepository;
import dev.matheuscruz.infra.security.AttemptLimiter;
import dev.matheuscruz.infra.security.BCryptAdapter;
import dev.matheuscruz.infra.security.SessionCookie;
import dev.matheuscruz.presentation.data.SignInRequest;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.Cookie;
import io.restassured.response.Response;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.Duration;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@QuarkusTest
public class SignInResourceTest {

    static final String EMAIL = "john@email.com";
    static final String PASSWORD = "password-1234";
    static final String TOO_MANY_ATTEMPTS = "Muitas tentativas. Aguarde alguns minutos e tente de novo.";

    @Inject
    UserRepository userRepository;

    @Inject
    AttemptLimiter limiter;

    @ConfigProperty(name = "tallyo.rate-limit.sign-in-per-account")
    int limitPerAccount;

    @ConfigProperty(name = "tallyo.rate-limit.sign-in-per-ip")
    int limitPerIp;

    User john;

    @BeforeEach
    @Transactional
    void setUp() {
        limiter.resetAll();
        userRepository.deleteAll();
        john = User.create(EMAIL, BCryptAdapter.encrypt(PASSWORD), "John", "Doe", "5511999999999");
        userRepository.persist(john);
    }

    @Test
    void should_returnUser_when_credentialsAreValid() {
        Response response = signIn(EMAIL, PASSWORD);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getString("id")).isEqualTo(john.getId());
        assertThat(response.jsonPath().getString("name")).isEqualTo("John Doe");
        assertThat(response.jsonPath().getString("email")).isEqualTo(EMAIL);
    }

    @Test
    void should_keepTokenOutOfBody_when_signedIn() {
        Response response = signIn(EMAIL, PASSWORD);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getMap("")).containsOnlyKeys("id", "name", "email");
        Cookie cookie = response.detailedCookie(SessionCookie.NAME);
        assertThat(cookie.getValue()).isNotBlank();
        assertThat(cookie.isHttpOnly()).isTrue();
        assertThat(cookie.isSecured()).isTrue();
        assertThat(cookie.getSameSite()).isEqualToIgnoringCase("Strict");
        assertThat(cookie.getPath()).isEqualTo("/api");
        assertThat(cookie.getMaxAge()).isEqualTo(Duration.ofDays(1).toSeconds());
    }

    @Test
    void should_giveSameAnswer_when_emailIsUnknownOrPasswordIsWrong() {
        Response wrongPassword = signIn(EMAIL, "wrong-password");
        Response unknownEmail = signIn("nobody@email.com", PASSWORD);

        assertThat(wrongPassword.statusCode()).isEqualTo(401);
        assertThat(unknownEmail.statusCode()).isEqualTo(401);
        assertThat(unknownEmail.asString()).isEqualTo(wrongPassword.asString());
        assertThat(wrongPassword.cookie(SessionCookie.NAME)).isNull();
        assertThat(unknownEmail.cookie(SessionCookie.NAME)).isNull();
    }

    @ParameterizedTest
    @CsvSource(value = { "invalid-email.com,password-1234,signIn.req.email", "'',password-1234,signIn.req.email",
            "NULL,password-1234,signIn.req.email", "john@email.com,'',signIn.req.password",
            "john@email.com,1234567,signIn.req.password",
            "john@email.com,123456789012345678901234567890123,signIn.req.password",
            "john@email.com,NULL,signIn.req.password" }, nullValues = "NULL")
    void should_returnBadRequest_when_fieldIsInvalid(String email, String password, String invalidField) {
        Response response = signIn(email, password);

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getList("violations.field", String.class)).isNotEmpty()
                .containsOnly(invalidField);
        assertThat(response.cookie(SessionCookie.NAME)).isNull();
    }

    @Test
    void should_returnBadRequest_when_bodyIsMissing() {
        Response response = given().contentType("application/json").post("/api/sign-in");

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.cookie(SessionCookie.NAME)).isNull();
    }

    @Test
    void should_returnTooManyRequests_when_accountLimitIsExceeded() {
        for (int i = 0; i < limitPerAccount; i++) {
            assertThat(signIn(EMAIL, "wrong-password").statusCode()).isEqualTo(401);
        }

        Response blocked = signIn(EMAIL, PASSWORD);

        assertThat(blocked.statusCode()).isEqualTo(429);
        assertThat(blocked.header("Retry-After")).isEqualTo(String.valueOf(limiter.window().toSeconds()));
        assertThat(blocked.jsonPath().getString("message")).isEqualTo(TOO_MANY_ATTEMPTS);
        assertThat(blocked.cookie(SessionCookie.NAME)).isNull();
    }

    @Test
    void should_returnTooManyRequests_when_ipLimitIsExceeded() {
        for (int i = 0; i < limitPerIp; i++) {
            assertThat(signIn("nobody-%d@email.com".formatted(i), PASSWORD).statusCode()).isEqualTo(401);
        }

        Response blocked = signIn(EMAIL, PASSWORD);

        assertThat(blocked.statusCode()).isEqualTo(429);
        assertThat(blocked.header("Retry-After")).isEqualTo(String.valueOf(limiter.window().toSeconds()));
        assertThat(blocked.jsonPath().getString("message")).isEqualTo(TOO_MANY_ATTEMPTS);
    }

    @Test
    void should_forgetFailedAttempts_when_signInSucceeds() {
        for (int i = 0; i < limitPerAccount - 1; i++) {
            assertThat(signIn(EMAIL, "wrong-password").statusCode()).isEqualTo(401);
        }
        assertThat(signIn(EMAIL, PASSWORD).statusCode()).isEqualTo(200);

        assertThat(signIn(EMAIL, "wrong-password").statusCode()).isEqualTo(401);
    }

    @Test
    void should_notCountAgainstIp_when_signInSucceeds() {
        for (int i = 0; i <= limitPerIp; i++) {
            assertThat(signIn(EMAIL, PASSWORD).statusCode()).isEqualTo(200);
        }
    }

    private Response signIn(String email, String password) {
        return given().contentType("application/json").body(new SignInRequest(email, password)).post("/api/sign-in");
    }
}
