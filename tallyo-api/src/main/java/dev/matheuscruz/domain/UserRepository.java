package dev.matheuscruz.domain;

import dev.matheuscruz.infra.security.LookupHasher;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Parameters;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class UserRepository implements PanacheRepository<User> {

    final LookupHasher hasher;

    public UserRepository(LookupHasher hasher) {
        this.hasher = hasher;
    }

    public boolean existsByEmail(String email) {
        return findByEmail(email).isPresent();
    }

    public Optional<User> findByUserId(String userId) {
        return find("id = :id", Parameters.with("id", userId)).firstResultOptional();
    }

    public Optional<User> findByEmail(String email) {
        return find("emailHash = :hash", Parameters.with("hash", hasher.hash(email))).firstResultOptional();
    }

    public Optional<User> findByPhoneNumber(String phoneNumber) {
        return find("phoneNumberHash = :hash", Parameters.with("hash", hasher.hash(phoneNumber))).firstResultOptional();
    }

    public List<User> findByPendingPhoneNumber(String phoneNumber) {
        return list("pendingPhoneNumberHash = :hash", Parameters.with("hash", hasher.hash(phoneNumber)));
    }
}
