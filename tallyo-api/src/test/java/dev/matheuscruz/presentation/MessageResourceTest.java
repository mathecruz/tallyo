package dev.matheuscruz.presentation;

import static io.restassured.RestAssured.given;

import dev.matheuscruz.infra.security.BotSecretFilter;
import dev.matheuscruz.presentation.data.ImageRequest;
import io.quarkus.test.junit.QuarkusTest;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class MessageResourceTest {

    static final ImageRequest REQUEST = new ImageRequest("5500000000000", "aW1hZ2U=", "", "image/jpeg");

    @ConfigProperty(name = "tallyo.bot.secret")
    String secret;

    @Test
    void should_returnUnauthorized_when_secretIsMissingOrWrong() {
        given().contentType("application/json").body(REQUEST).post("/api/messages/image").then().statusCode(401);
        given().contentType("application/json").header(BotSecretFilter.HEADER, "wrong").body(REQUEST)
                .post("/api/messages/image").then().statusCode(401);
    }

    @Test
    void should_reachTheResource_when_secretIsRight() {
        given().contentType("application/json").header(BotSecretFilter.HEADER, secret).body(REQUEST)
                .post("/api/messages/image").then().statusCode(404);
    }
}
