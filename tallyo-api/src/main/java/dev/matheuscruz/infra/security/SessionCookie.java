package dev.matheuscruz.infra.security;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.NewCookie;
import java.time.Duration;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
public class SessionCookie {

    public static final String NAME = "tallyo_session";

    final boolean secure;

    public SessionCookie(@ConfigProperty(name = "tallyo.session.secure-cookie") boolean secure) {
        this.secure = secure;
    }

    public NewCookie create(String token, Duration validity) {
        return build(token, (int) validity.toSeconds());
    }

    public NewCookie expired() {
        return build("", 0);
    }

    private NewCookie build(String value, int maxAge) {
        return new NewCookie.Builder(NAME).value(value).path("/api").maxAge(maxAge).httpOnly(true).secure(secure)
                .sameSite(NewCookie.SameSite.STRICT).build();
    }
}
