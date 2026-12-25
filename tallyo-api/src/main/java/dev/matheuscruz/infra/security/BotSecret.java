package dev.matheuscruz.infra.security;

import jakarta.enterprise.context.ApplicationScoped;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Lives outside the filter because Quarkus creates filters during static init, before the runtime configuration is
 * available.
 */
@ApplicationScoped
public class BotSecret {

    final byte[] secret;

    public BotSecret(@ConfigProperty(name = "tallyo.bot.secret") String secret) {
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
    }

    public boolean matches(String candidate) {
        return candidate != null && MessageDigest.isEqual(secret, candidate.getBytes(StandardCharsets.UTF_8));
    }
}
