package dev.matheuscruz.presentation;

import dev.matheuscruz.presentation.data.ProblemResponse;
import jakarta.ws.rs.core.Response;
import org.hibernate.exception.ConstraintViolationException;
import org.hibernate.exception.ConstraintViolationException.ConstraintKind;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

/**
 * Two requests can pass the duplicate check at the same time. The unique constraint then stops the second one.
 */
public class DuplicateValueMapper {

    @ServerExceptionMapper
    public Response map(ConstraintViolationException e) {
        if (e.getKind() != ConstraintKind.UNIQUE) {
            throw e;
        }
        return Response.status(Response.Status.CONFLICT)
                .entity(new ProblemResponse("Este e-mail ou telefone já está em uso.")).build();
    }
}
