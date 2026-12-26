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
import io.restassured.response.Response;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class SessionTest {

    static final String EMAIL = "john@email.com";
    static final String PASSWORD = "password-1234";

    @Inject
    UserRepository userRepository;

    @Inject
    AttemptLimiter limiter;

    @BeforeEach
    @Transactional
    void setUp() {
        limiter.resetAll();
        userRepository.deleteAll();
        userRepository.persist(User.create(EMAIL, BCryptAdapter.encrypt(PASSWORD), "John", "Doe", "5511999999999"));
    }

    @Test
    void should_acceptCookie_when_signedIn() {
        given().cookie(SessionCookie.NAME, session()).get("/api/records").then().statusCode(200);
        given().get("/api/records").then().statusCode(401);
    }

    @Test
    void should_rejectToken_when_signedOut() {
        String token = session();

        given().cookie(SessionCookie.NAME, token).header("X-Requested-With", "tallyo").post("/api/sign-out").then()
                .statusCode(204).cookie(SessionCookie.NAME, "");

        given().cookie(SessionCookie.NAME, token).get("/api/records").then().statusCode(401);
    }

    @Test
    void should_stillSignInAndOut_when_cookieIsStale() {
        var stale = given().cookie(SessionCookie.NAME, "not-a-token").header("X-Requested-With", "tallyo");

        stale.contentType("application/json").body(new SignInRequest(EMAIL, PASSWORD)).post("/api/sign-in").then()
                .statusCode(200);
        given().cookie(SessionCookie.NAME, "not-a-token").header("X-Requested-With", "tallyo").post("/api/sign-out")
                .then().statusCode(204);
    }

    @Test
    void should_returnForbidden_when_csrfHeaderIsMissing() {
        given().cookie(SessionCookie.NAME, session()).delete("/api/records/1").then().statusCode(403);
        given().cookie(SessionCookie.NAME, session()).header("X-Requested-With", "tallyo").delete("/api/records/1")
                .then().statusCode(204);
    }

    @Test
    void should_sendContentSecurityPolicy() {
        assertThat(given().get("/api/records").header("Content-Security-Policy")).contains("script-src 'self'");
    }

    private String session() {
        return signIn(EMAIL, PASSWORD).cookie(SessionCookie.NAME);
    }

    private Response signIn(String email, String password) {
        return given().contentType("application/json").body(new SignInRequest(email, password)).post("/api/sign-in");
    }
}
