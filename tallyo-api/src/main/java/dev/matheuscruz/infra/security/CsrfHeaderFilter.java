package dev.matheuscruz.infra.security;

import jakarta.annotation.Priority;
import jakarta.ws.rs.HttpMethod;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import java.util.Set;

/**
 * Requires a custom header on every state-changing request that carries the session cookie. Another origin cannot send
 * that header without a CORS preflight, which this API never approves.
 */
@Provider
@Priority(Priorities.AUTHENTICATION)
public class CsrfHeaderFilter implements ContainerRequestFilter {

    public static final String HEADER = "X-Requested-With";

    private static final Set<String> SAFE_METHODS = Set.of(HttpMethod.GET, HttpMethod.HEAD, HttpMethod.OPTIONS);

    @Override
    public void filter(ContainerRequestContext context) {
        boolean changesState = !SAFE_METHODS.contains(context.getMethod());
        if (changesState && context.getCookies().containsKey(SessionCookie.NAME)
                && context.getHeaderString(HEADER) == null) {
            context.abortWith(Response.status(Response.Status.FORBIDDEN).build());
        }
    }
}
