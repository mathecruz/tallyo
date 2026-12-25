package dev.matheuscruz.infra.persistence.converters;

import dev.matheuscruz.infra.security.AESAdapter;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.AttributeConverter;
import java.security.GeneralSecurityException;

@ApplicationScoped
public class SecretAttributeConverter implements AttributeConverter<String, String> {

    final AESAdapter secretAdapter;

    public SecretAttributeConverter(AESAdapter aesAdapter) {
        this.secretAdapter = aesAdapter;
    }

    @Override
    public String convertToDatabaseColumn(String attribute) {
        try {
            return attribute == null ? null : this.secretAdapter.encrypt(attribute);
        } catch (GeneralSecurityException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String convertToEntityAttribute(String dbData) {
        try {
            return dbData == null ? null : this.secretAdapter.decrypt(dbData);
        } catch (GeneralSecurityException e) {
            throw new RuntimeException(e);
        }
    }
}
