package dev.matheuscruz.presentation.data;

import dev.matheuscruz.domain.Categories;
import dev.matheuscruz.domain.Transactions;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateRecordRequest(@NotNull @PositiveOrZero BigDecimal amount,
        @NotBlank @Size(max = 255) String description, @NotNull Transactions transaction, Categories category,
        LocalDate transactionDate) {
}
