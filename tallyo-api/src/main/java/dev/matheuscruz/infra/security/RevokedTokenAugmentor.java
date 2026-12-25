package dev.matheuscruz.infra.security;

import dev.matheuscruz.domain.RevokedTokenRepository;
import io.quarkus.security.AuthenticationFailedException;
import io.quarkus.security.identity.AuthenticationRequestContext;
import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.identity.SecurityIdentityAugmentor;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.jwt.JsonWebToken;

@ApplicationScoped
public class RevokedTokenAugmentor implements SecurityIdentityAugmentor {

    final RevokedTokenRepository revokedTokenRepository;

    public RevokedTokenAugmentor(RevokedTokenRepository revokedTokenRepository) {
        this.revokedTokenRepository = revokedTokenRepository;
    }

    @Override
    public Uni<SecurityIdentity> augment(SecurityIdentity identity, AuthenticationRequestContext context) {
        if (!(identity.getPrincipal() instanceof JsonWebToken token)) {
            return Uni.createFrom().item(identity);
        }
        return context.runBlocking(() -> {
            if (revokedTokenRepository.isRevoked(token.getTokenID())) {
                throw new AuthenticationFailedException("The session was signed out");
            }
            return identity;
        });
    }
}
