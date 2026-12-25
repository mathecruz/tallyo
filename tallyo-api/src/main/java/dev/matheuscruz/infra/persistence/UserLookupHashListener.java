package dev.matheuscruz.infra.persistence;

import dev.matheuscruz.domain.User;
import dev.matheuscruz.infra.security.LookupHasher;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

@ApplicationScoped
public class UserLookupHashListener {

    final LookupHasher hasher;

    public UserLookupHashListener(LookupHasher hasher) {
        this.hasher = hasher;
    }

    @PrePersist
    @PreUpdate
    public void refresh(User user) {
        user.refreshLookupHashes(hasher::hash);
    }
}
