package dev.matheuscruz.presentation;

import dev.matheuscruz.domain.User;
import dev.matheuscruz.domain.UserRepository;
import dev.matheuscruz.infra.security.AttemptLimiter;
import dev.matheuscruz.infra.security.BCryptAdapter;
import dev.matheuscruz.infra.security.Groups;
import dev.matheuscruz.infra.security.SessionCookie;
import dev.matheuscruz.presentation.data.ProblemResponse;
import dev.matheuscruz.presentation.data.SignInRequest;
import dev.matheuscruz.presentation.data.SignInResponse;
import io.smallrye.jwt.build.Jwt;
import io.vertx.core.http.HttpServerRequest;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import java.time.Duration;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.jwt.Claims;

@Path("/api/sign-in")
@PermitAll
public class SignInResource {

    private static final Duration SESSION_VALIDITY = Duration.ofDays(1);

    // checked when the e-mail has no account, so both failures take the same time
    private static final String UNKNOWN_USER_HASH = BCryptAdapter.encrypt(UUID.randomUUID().toString());

    final UserRepository userRepository;
    final AttemptLimiter limiter;
    final SessionCookie sessionCookie;
    final int limitPerAccount;
    final int limitPerIp;

    public SignInResource(UserRepository userRepository, AttemptLimiter limiter, SessionCookie sessionCookie,
            @ConfigProperty(name = "tallyo.rate-limit.sign-in-per-account") int limitPerAccount,
            @ConfigProperty(name = "tallyo.rate-limit.sign-in-per-ip") int limitPerIp) {
        this.userRepository = userRepository;
        this.limiter = limiter;
        this.sessionCookie = sessionCookie;
        this.limitPerAccount = limitPerAccount;
        this.limitPerIp = limitPerIp;
    }

    @POST
    public Response signIn(@NotNull @Valid SignInRequest req, @Context HttpServerRequest http) {
        String ipKey = "sign-in:ip:" + http.remoteAddress().hostAddress();
        String accountKey = "sign-in:account:" + req.email();

        if (!limiter.tryAcquire(ipKey, limitPerIp) || !limiter.tryAcquire(accountKey, limitPerAccount)) {
            return Response.status(Response.Status.TOO_MANY_REQUESTS)
                    .header(HttpHeaders.RETRY_AFTER, limiter.window().toSeconds())
                    .entity(new ProblemResponse("Muitas tentativas. Aguarde alguns minutos e tente de novo.")).build();
        }

        Optional<User> found = userRepository.findByEmail(req.email());
        boolean matches = BCryptAdapter.checkPassword(req.password(),
                found.map(User::getPassword).orElse(UNKNOWN_USER_HASH));

        if (found.isEmpty() || !matches) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }

        limiter.release(ipKey);
        limiter.reset(accountKey);

        User user = found.get();
        String token = Jwt.upn(user.getId()).groups(Set.of(Groups.USER.groupName()))
                .claim(Claims.jti, UUID.randomUUID().toString()).expiresIn(SESSION_VALIDITY).sign();

        return Response.ok(new SignInResponse(user.getId(), user.fullName(), user.getEmail()))
                .cookie(sessionCookie.create(token, SESSION_VALIDITY)).build();
    }

}
