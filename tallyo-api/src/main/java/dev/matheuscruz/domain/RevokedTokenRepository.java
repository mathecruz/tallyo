package dev.matheuscruz.domain;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.time.Instant;

@ApplicationScoped
public class RevokedTokenRepository implements PanacheRepositoryBase<RevokedToken, String> {

    @Transactional
    public void revoke(String tokenId, Instant expiresAt) {
        delete("expiresAt < ?1", Instant.now());
        getEntityManager().merge(new RevokedToken(tokenId, expiresAt));
    }

    @Transactional
    public boolean isRevoked(String tokenId) {
        return findByIdOptional(tokenId).isPresent();
    }
}
