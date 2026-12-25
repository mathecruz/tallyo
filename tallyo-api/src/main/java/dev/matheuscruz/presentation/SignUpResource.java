package dev.matheuscruz.presentation;

import dev.matheuscruz.domain.User;
import dev.matheuscruz.domain.UserRepository;
import dev.matheuscruz.infra.security.AttemptLimiter;
import dev.matheuscruz.infra.security.BCryptAdapter;
import dev.matheuscruz.presentation.data.PhoneNumber;
import dev.matheuscruz.presentation.data.ProblemResponse;
import io.quarkus.logging.Log;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.vertx.core.http.HttpServerRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@Path("/api/sign-up")
public class SignUpResource {

    final UserRepository userRepository;
    final AttemptLimiter limiter;
    final int limitPerIp;

    public SignUpResource(UserRepository userRepository, AttemptLimiter limiter,
            @ConfigProperty(name = "tallyo.rate-limit.sign-up-per-ip") int limitPerIp) {
        this.userRepository = userRepository;
        this.limiter = limiter;
        this.limitPerIp = limitPerIp;
    }

    @POST
    public Response signUp(@NotNull @Valid SignUpRequest req, @Context HttpServerRequest http) {
        // the 409 below tells whether an e-mail has an account, so it must not be cheap to probe
        if (!limiter.tryAcquire("sign-up:ip:" + http.remoteAddress().hostAddress(), limitPerIp)) {
            return Response.status(Response.Status.TOO_MANY_REQUESTS)
                    .header(HttpHeaders.RETRY_AFTER, limiter.window().toSeconds())
                    .entity(new ProblemResponse("Muitas tentativas. Aguarde alguns minutos e tente de novo.")).build();
        }

        Log.info("congratulations! we are creating a new user");

        boolean exists = this.userRepository.existsByEmail(req.email());
        if (exists) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(new ProblemResponse("Este nome de usuário já foi usado. Tente outro.")).build();
        }

        User user = User.create(req.email(), BCryptAdapter.encrypt(req.password()), req.firstName(), req.lastName(),
                PhoneNumber.normalize(req.phoneNumber()));

        QuarkusTransaction.requiringNew().run(() -> this.userRepository.persistAndFlush(user));

        return Response.status(Response.Status.CREATED).entity(new SignUpResponse(user.getId(), user.getEmail()))
                .build();
    }

    public record SignUpRequest(@NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(min = 8, max = 32) String password, @NotBlank @Size(max = 255) String firstName,
            @NotBlank @Size(max = 255) String lastName,
            @NotBlank @Pattern(regexp = PhoneNumber.PATTERN) String phoneNumber) {
    }

    public record SignUpResponse(String id, String email) {
    }
}
