package dev.matheuscruz.presentation;

import dev.matheuscruz.domain.AmountAndTypeOnly;
import dev.matheuscruz.domain.Categories;
import dev.matheuscruz.domain.Record;
import dev.matheuscruz.domain.RecordRepository;
import dev.matheuscruz.domain.Transactions;
import dev.matheuscruz.presentation.data.CreateRecordRequest;
import dev.matheuscruz.presentation.data.PageRecord;
import dev.matheuscruz.presentation.data.RecordItemResponse;
import dev.matheuscruz.presentation.data.UpdateRecordRequest;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.panache.common.Page;
import io.quarkus.panache.common.Parameters;
import io.quarkus.security.Authenticated;
import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;
import java.math.BigDecimal;
import java.net.URI;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import org.eclipse.microprofile.jwt.Claim;
import org.eclipse.microprofile.jwt.Claims;
import org.jboss.resteasy.reactive.RestQuery;

@RequestScoped
@Path("/api/records")
@Authenticated
public class RecordResource {

    private static final String NEWEST_FIRST = " ORDER BY COALESCE(transactionDate, CAST(createdAt AS LocalDate)) DESC, createdAt DESC, id DESC";

    static final int MAX_LIMIT = 100;

    /**
     * The offset of a page is {@code page * limit}, which has to fit in an int.
     */
    static final int MAX_PAGE = Integer.MAX_VALUE / MAX_LIMIT;

    static DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Claim(standard = Claims.upn)
    String upn;

    RecordRepository recordRepository;

    public RecordResource(RecordRepository recordRepository) {
        this.recordRepository = recordRepository;
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        QuarkusTransaction.requiringNew().run(() -> recordRepository.delete("id = :id AND userId = :userId",
                Parameters.with("id", id).and("userId", upn)));
        return Response.status(Response.Status.NO_CONTENT).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response update(@PathParam("id") Long id, @Valid UpdateRecordRequest req) {
        Record record = recordRepository
                .find("id = :id AND userId = :userId", Parameters.with("id", id).and("userId", upn))
                .firstResultOptional().orElseThrow(NotFoundException::new);

        record.update(req.amount(), req.description(), req.transaction(), req.category(), req.transactionDate());

        return Response.status(Response.Status.NO_CONTENT).build();
    }

    @POST
    public Response createRecord(@Valid CreateRecordRequest req) {
        Record record = new Record.Builder().userId(upn).amount(req.amount()).description(req.description())
                .transaction(req.transaction()).category(req.category()).transactionDate(req.transactionDate()).build();

        QuarkusTransaction.requiringNew().run(() -> this.recordRepository.persist(record));
        return Response.created(URI.create("/api/records/" + record.getId())).build();
    }

    @GET
    public Response getRecords(@RestQuery @DefaultValue("0") @PositiveOrZero @Max(MAX_PAGE) int page,
            @RestQuery @DefaultValue("10") @Positive @Max(MAX_LIMIT) int limit, @RestQuery Categories category) {

        String query = "userId = :userId";
        Parameters parameters = Parameters.with("userId", upn);
        if (category != null) {
            query += " AND category = :category AND transaction = :transaction";
            parameters.and("category", category).and("transaction", Transactions.OUT);
        }

        // TODO: https://github.com/mathecruz/tallyo/issues/125
        long totalRecords = recordRepository.count(query, parameters);

        // pagination
        List<RecordItemResponse> output = recordRepository.find(query + NEWEST_FIRST, parameters)
                .page(Page.of(page, limit)).list().stream().map(record -> {
                    String format = record.getCreatedAt().atZone(Record.ZONE).toLocalDate().format(formatter);
                    return new RecordItemResponse(record.getId(), record.getAmount(), record.getDescription(),
                            record.getTransaction().name(), format, record.getCategory().name(),
                            record.getTransactionDate());
                }).toList();

        // calculate total expenses and total in
        List<AmountAndTypeOnly> amountAndType = recordRepository.getRecordsWithAmountAndTypeOnlyByUser(upn);
        Optional<BigDecimal> totalExpenses = amountAndType.stream()
                .filter(item -> item.getTransaction().equals(Transactions.OUT)).map(AmountAndTypeOnly::getAmount)
                .reduce(BigDecimal::add);

        Optional<BigDecimal> totalIn = amountAndType.stream()
                .filter(item -> item.getTransaction().equals(Transactions.IN)).map(AmountAndTypeOnly::getAmount)
                .reduce(BigDecimal::add);

        return Response.ok(new PageRecord(output, totalRecords, totalExpenses.orElse(BigDecimal.ZERO),
                totalIn.orElse(BigDecimal.ZERO), recordRepository.getExpensesByCategory(upn))).build();
    }
}
