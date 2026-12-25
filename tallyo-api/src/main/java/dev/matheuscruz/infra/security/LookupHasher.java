package dev.matheuscruz.infra.security;

import jakarta.enterprise.context.ApplicationScoped;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Keyed hash for finding, and keeping unique, values that are stored encrypted. The encryption is randomized, so the
 * encrypted columns themselves cannot be compared.
 */
@ApplicationScoped
public class LookupHasher {

    private static final String ALGORITHM = "HmacSHA256";

    final SecretKeySpec key;

    public LookupHasher(@ConfigProperty(name = "security.sensible.secret") String secret) {
        // a derived key, so the AES key is never used directly for a second purpose
        byte[] derived = hmac(new SecretKeySpec(Base64.getDecoder().decode(secret), ALGORITHM), "tallyo-lookup-v1");
        this.key = new SecretKeySpec(derived, ALGORITHM);
    }

    public String hash(String value) {
        return value == null ? null : Base64.getEncoder().encodeToString(hmac(key, value));
    }

    private static byte[] hmac(SecretKeySpec key, String value) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(key);
            return mac.doFinal(value.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
