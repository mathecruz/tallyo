package dev.matheuscruz.infra.security;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

@Provider
@BotOnly
@Priority(Priorities.AUTHENTICATION)
public class BotSecretFilter implements ContainerRequestFilter {

    public static final String HEADER = "X-Tallyo-Bot-Secret";

    final BotSecret botSecret;

    public BotSecretFilter(BotSecret botSecret) {
        this.botSecret = botSecret;
    }

    @Override
    public void filter(ContainerRequestContext context) {
        if (!botSecret.matches(context.getHeaderString(HEADER))) {
            context.abortWith(Response.status(Response.Status.UNAUTHORIZED).build());
        }
    }
}
