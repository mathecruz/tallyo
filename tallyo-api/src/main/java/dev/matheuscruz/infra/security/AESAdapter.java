package dev.matheuscruz.infra.security;

import jakarta.enterprise.context.ApplicationScoped;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * AES-GCM with a random IV per value. The output is Base64 of the IV followed by the ciphertext and its tag.
 */
@ApplicationScoped
public class AESAdapter {

    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int IV_BYTES = 12;
    private static final int TAG_BITS = 128;

    final SecretKeySpec key;
    final SecureRandom random = new SecureRandom();

    public AESAdapter(@ConfigProperty(name = "security.sensible.secret") String secret) {
        this.key = new SecretKeySpec(Base64.getDecoder().decode(secret), "AES");
    }

    public String encrypt(String data) throws GeneralSecurityException {
        byte[] iv = new byte[IV_BYTES];
        random.nextBytes(iv);

        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, this.key, new GCMParameterSpec(TAG_BITS, iv));
        byte[] encrypted = cipher.doFinal(data.getBytes(StandardCharsets.UTF_8));

        byte[] output = new byte[IV_BYTES + encrypted.length];
        System.arraycopy(iv, 0, output, 0, IV_BYTES);
        System.arraycopy(encrypted, 0, output, IV_BYTES, encrypted.length);
        return Base64.getEncoder().encodeToString(output);
    }

    public String decrypt(String encryptedData) throws GeneralSecurityException {
        byte[] input = Base64.getDecoder().decode(encryptedData);

        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.DECRYPT_MODE, this.key, new GCMParameterSpec(TAG_BITS, input, 0, IV_BYTES));
        byte[] original = cipher.doFinal(input, IV_BYTES, input.length - IV_BYTES);
        return new String(original, StandardCharsets.UTF_8);
    }
}
