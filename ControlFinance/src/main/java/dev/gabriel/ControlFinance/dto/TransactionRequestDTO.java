package dev.gabriel.ControlFinance.dto;

import dev.gabriel.ControlFinance.model.TransactionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionRequestDTO(

        @NotBlank(message = "Descrição é obrigatória")
        String description,

        @NotNull(message = "Valor deve ser obrigatório")
        @Positive(message = "Valor é obrigatório")
        BigDecimal amount,

        @NotNull(message = "Data é obrigatória")
        LocalDate date,

        @NotNull(message = "Tipo é obrigatório")
        TransactionType type,

        @NotNull(message = "Categoria é obrigatória")
        Long categoryId
) {}
