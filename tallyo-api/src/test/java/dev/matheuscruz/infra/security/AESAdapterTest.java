package dev.matheuscruz.infra.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.security.GeneralSecurityException;
import java.util.Base64;
import org.junit.jupiter.api.Test;

class AESAdapterTest {

    final AESAdapter adapter = new AESAdapter(Base64.getEncoder().encodeToString(new byte[16]));

    @Test
    void should_produceDifferentCiphertexts_when_valueIsTheSame() throws GeneralSecurityException {
        String first = adapter.encrypt("joão@email.com");
        String second = adapter.encrypt("joão@email.com");

        assertThat(first).isNotEqualTo(second);
        assertThat(adapter.decrypt(first)).isEqualTo("joão@email.com");
        assertThat(adapter.decrypt(second)).isEqualTo("joão@email.com");
    }

    @Test
    void should_fail_when_ciphertextWasTampered() throws GeneralSecurityException {
        byte[] encrypted = Base64.getDecoder().decode(adapter.encrypt("joao@email.com"));
        encrypted[encrypted.length - 1] ^= 1;

        assertThatThrownBy(() -> adapter.decrypt(Base64.getEncoder().encodeToString(encrypted)))
                .isInstanceOf(GeneralSecurityException.class);
    }
}
