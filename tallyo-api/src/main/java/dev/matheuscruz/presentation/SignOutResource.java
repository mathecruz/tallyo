package dev.matheuscruz.presentation;

import dev.matheuscruz.domain.RevokedTokenRepository;
import dev.matheuscruz.infra.security.SessionCookie;
import io.smallrye.jwt.auth.principal.JWTParser;
import io.smallrye.jwt.auth.principal.ParseException;
import jakarta.annotation.security.PermitAll;
import jakarta.ws.rs.CookieParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;
import java.time.Instant;
import org.eclipse.microprofile.jwt.JsonWebToken;

@Path("/api/sign-out")
@PermitAll
public class SignOutResource {

    final JWTParser jwtParser;
    final RevokedTokenRepository revokedTokenRepository;
    final SessionCookie sessionCookie;

    public SignOutResource(JWTParser jwtParser, RevokedTokenRepository revokedTokenRepository,
            SessionCookie sessionCookie) {
        this.jwtParser = jwtParser;
        this.revokedTokenRepository = revokedTokenRepository;
        this.sessionCookie = sessionCookie;
    }

    @POST
    public Response signOut(@CookieParam(SessionCookie.NAME) String token) {
        if (token != null && !token.isBlank()) {
            revoke(token);
        }
        return Response.noContent().cookie(sessionCookie.expired()).build();
    }

    private void revoke(String token) {
        try {
            JsonWebToken jwt = jwtParser.parse(token);
            revokedTokenRepository.revoke(jwt.getTokenID(), Instant.ofEpochSecond(jwt.getExpirationTime()));
        } catch (ParseException e) {
            // an expired or invalid token already gives no access: clearing the cookie is enough
        }
    }
}
