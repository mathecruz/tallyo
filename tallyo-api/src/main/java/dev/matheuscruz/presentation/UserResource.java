package dev.matheuscruz.presentation;

import dev.matheuscruz.domain.User;
import dev.matheuscruz.domain.UserRepository;
import dev.matheuscruz.infra.phone.PhoneVerification;
import dev.matheuscruz.presentation.data.PhoneNumber;
import dev.matheuscruz.presentation.data.ProblemResponse;
import io.quarkus.security.Authenticated;
import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;
import java.time.Instant;
import org.eclipse.microprofile.jwt.Claim;
import org.eclipse.microprofile.jwt.Claims;

@Path("/api/users")
@RequestScoped
@Authenticated
public class UserResource {

    @Claim(standard = Claims.upn)
    String upn;

    final UserRepository userRepository;
    final PhoneVerification phoneVerification;

    public UserResource(UserRepository userRepository, PhoneVerification phoneVerification) {
        this.userRepository = userRepository;
        this.phoneVerification = phoneVerification;
    }

    @PUT
    @Transactional
    public Response update(@NotNull @Valid UpdateUserRequest req) {

        if (!upn.equals(req.id())) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        User user = this.userRepository.findByUserId(upn).orElseThrow(NotFoundException::new);

        boolean emailTaken = this.userRepository.findByEmail(req.email())
                .filter(other -> !other.getId().equals(user.getId())).isPresent();
        if (emailTaken) {
            return Response.status(Response.Status.CONFLICT).entity(new ProblemResponse("Este e-mail já está em uso."))
                    .build();
        }

        user.update(req.firstName(), req.lastName(), req.email(), PhoneNumber.normalize(req.phoneNumber()));

        this.userRepository.persistAndFlush(user);

        return Response.ok(UserInfoResponse.of(user)).build();
    }

    @POST
    @Path("/phone-verification")
    @Transactional
    public Response startPhoneVerification() {
        User user = this.userRepository.findByUserId(upn).orElseThrow(NotFoundException::new);

        if (user.getPendingPhoneNumber() == null) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(new ProblemResponse("Não há telefone para confirmar.")).build();
        }

        String message = phoneVerification.start(user);
        return Response.ok(new PhoneVerificationResponse(message, user.getPhoneVerificationExpiresAt())).build();
    }

    @GET
    @Path("/{id}")
    public Response getUserInfo(@PathParam("id") String userId) {

        if (!upn.equals(userId)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        User user = this.userRepository.findByUserId(userId).orElseThrow(ForbiddenException::new);

        return Response.ok(UserInfoResponse.of(user)).build();
    }

    public record UpdateUserRequest(@NotBlank @Size(max = 255) String firstName,
            @NotBlank @Size(max = 255) String lastName, @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Pattern(regexp = PhoneNumber.PATTERN) String phoneNumber, String id) {
    }

    public record UserInfoResponse(String id, String email, String phoneNumber, String pendingPhoneNumber,
            String firstName, String lastName, Boolean hasPhoneNumber) {

        static UserInfoResponse of(User user) {
            return new UserInfoResponse(user.getId(), user.getEmail(), user.getPhoneNumber(),
                    user.getPendingPhoneNumber(), user.getFirstName(), user.getLastName(),
                    user.getPhoneNumber() != null);
        }
    }

    public record PhoneVerificationResponse(String message, Instant expiresAt) {
    }
}
