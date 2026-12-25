package dev.matheuscruz.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import dev.matheuscruz.infra.persistence.UserLookupHashListener;
import dev.matheuscruz.infra.persistence.converters.SecretAttributeConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import java.util.function.UnaryOperator;

/**
 * {@code phoneNumber} only ever holds a number whose owner confirmed it from WhatsApp. A number that was just typed in
 * stays in {@code pendingPhoneNumber} and never receives anyone's messages.
 */
@Entity
@Table(name = "users", indexes = @Index(columnList = "pending_phone_number_hash"))
@EntityListeners(UserLookupHashListener.class)
public class User {

    @Id
    private String id;

    @Column(length = 1024)
    @Convert(converter = SecretAttributeConverter.class)
    private String email;

    @Column(name = "email_hash", unique = true)
    private String emailHash;

    @JsonIgnore
    private String password;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Convert(converter = SecretAttributeConverter.class)
    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "phone_number_hash", unique = true)
    private String phoneNumberHash;

    @Convert(converter = SecretAttributeConverter.class)
    @Column(name = "pending_phone_number")
    private String pendingPhoneNumber;

    @Column(name = "pending_phone_number_hash")
    private String pendingPhoneNumberHash;

    @Column(name = "phone_verification_code")
    private String phoneVerificationCode;

    @Column(name = "phone_verification_expires_at")
    private Instant phoneVerificationExpiresAt;

    public static User create(String email, String password, String firstName, String lastName, String phoneNumber) {
        return new User(Objects.requireNonNull(email), Objects.requireNonNull(password),
                Objects.requireNonNull(firstName), Objects.requireNonNull(lastName),
                Objects.requireNonNull(phoneNumber));
    }

    public void update(String firstName, String lastName, String email, String phoneNumber) {
        this.firstName = Objects.requireNonNull(firstName);
        this.lastName = Objects.requireNonNull(lastName);
        this.email = Objects.requireNonNull(email);
        requestPhoneNumber(Objects.requireNonNull(phoneNumber));
    }

    protected User() {
    }

    private User(String email, String password, String firstName, String lastName, String phoneNumber) {
        this.id = UUID.randomUUID().toString();
        this.email = email;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.pendingPhoneNumber = phoneNumber;
    }

    private void requestPhoneNumber(String phoneNumber) {
        if (phoneNumber.equals(this.phoneNumber)) {
            clearPendingPhoneNumber();
        } else if (!phoneNumber.equals(this.pendingPhoneNumber)) {
            clearPendingPhoneNumber();
            this.pendingPhoneNumber = phoneNumber;
        }
    }

    private void clearPendingPhoneNumber() {
        this.pendingPhoneNumber = null;
        this.phoneVerificationCode = null;
        this.phoneVerificationExpiresAt = null;
    }

    public void startPhoneVerification(String code, Duration validity) {
        if (pendingPhoneNumber == null) {
            throw new IllegalStateException("There is no phone number waiting for verification");
        }
        this.phoneVerificationCode = Objects.requireNonNull(code);
        this.phoneVerificationExpiresAt = Instant.now().plus(validity);
    }

    public boolean acceptsPhoneVerificationCode(String code) {
        return phoneVerificationCode != null && phoneVerificationCode.equals(code)
                && Instant.now().isBefore(phoneVerificationExpiresAt);
    }

    public void confirmPendingPhoneNumber() {
        this.phoneNumber = Objects.requireNonNull(pendingPhoneNumber);
        clearPendingPhoneNumber();
    }

    public void releasePhoneNumber() {
        this.phoneNumber = null;
    }

    public void refreshLookupHashes(UnaryOperator<String> hash) {
        this.emailHash = hash.apply(email);
        this.phoneNumberHash = hash.apply(phoneNumber);
        this.pendingPhoneNumberHash = hash.apply(pendingPhoneNumber);
    }

    public String getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getPendingPhoneNumber() {
        return pendingPhoneNumber;
    }

    public Instant getPhoneVerificationExpiresAt() {
        return phoneVerificationExpiresAt;
    }

    public String fullName() {
        return "%s %s".formatted(firstName, lastName);
    }
}
