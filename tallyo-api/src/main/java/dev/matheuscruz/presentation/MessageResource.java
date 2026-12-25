package dev.matheuscruz.presentation;

import dev.langchain4j.data.image.Image;
import dev.matheuscruz.domain.Record;
import dev.matheuscruz.domain.RecordRepository;
import dev.matheuscruz.domain.User;
import dev.matheuscruz.domain.UserRepository;
import dev.matheuscruz.infra.ai.ImageAiService;
import dev.matheuscruz.infra.ai.data.RecognizedTransaction;
import dev.matheuscruz.infra.security.BotOnly;
import dev.matheuscruz.presentation.data.ImageRequest;
import io.quarkus.narayana.jta.QuarkusTransaction;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Receives images from the WhatsApp bot. Text and audio arrive through SQS instead.
 */
@Path("/api/messages")
@BotOnly
public class MessageResource {

    final UserRepository userRepository;
    final ImageAiService imageAiService;
    final RecordRepository recordRepository;

    public MessageResource(ImageAiService imageAiService, RecordRepository recordRepository,
            UserRepository userRepository) {
        this.imageAiService = imageAiService;
        this.recordRepository = recordRepository;
        this.userRepository = userRepository;
    }

    @POST
    @Path("/image")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public Response image(@NotNull @Valid ImageRequest req) {

        User user = userRepository.findByPhoneNumber(req.from()).orElseThrow(NotFoundException::new);
        RecognizedTransaction recognizedTransaction = imageAiService.handleTransactionImage(
                Image.builder().base64Data(req.base64()).mimeType(req.mimeType()).build(), req.text());

        if (recognizedTransaction.withError()) {
            return Response.status(Response.Status.BAD_REQUEST).entity(recognizedTransaction).build();
        }

        QuarkusTransaction.requiringNew().run(() -> {

            Record record = new Record.Builder().userId(user.getId()).amount(recognizedTransaction.amount())
                    .description(recognizedTransaction.description()).transaction(recognizedTransaction.type())
                    .category(recognizedTransaction.category()).build();

            this.recordRepository.persist(record);
        });

        return Response.status(Response.Status.CREATED).entity(recognizedTransaction).build();
    }
}
