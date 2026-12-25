package dev.matheuscruz.infra.security;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.Set;
import org.eclipse.microprofile.config.spi.ConfigSource;

/**
 * Supplies random SECURITY_KEY and BOT_API_SECRET values for tests, so none needs to be committed. Real environment
 * variables still win because of the low ordinal.
 */
public class RandomSecurityKeyConfigSource implements ConfigSource {

    private static final Map<String, String> VALUES = Map.of("SECURITY_KEY", generate(), "BOT_API_SECRET", generate());

    private static String generate() {
        byte[] key = new byte[16];
        new SecureRandom().nextBytes(key);
        return Base64.getEncoder().encodeToString(key);
    }

    @Override
    public Set<String> getPropertyNames() {
        return VALUES.keySet();
    }

    @Override
    public Map<String, String> getProperties() {
        return VALUES;
    }

    @Override
    public String getValue(String propertyName) {
        return VALUES.get(propertyName);
    }

    @Override
    public String getName() {
        return RandomSecurityKeyConfigSource.class.getSimpleName();
    }

    @Override
    public int getOrdinal() {
        return 50;
    }
}
