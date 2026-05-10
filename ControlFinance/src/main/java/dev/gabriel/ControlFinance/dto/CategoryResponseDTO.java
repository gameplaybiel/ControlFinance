package dev.gabriel.ControlFinance.dto;

import dev.gabriel.ControlFinance.model.TransactionType;

public record CategoryResponseDTO(
        Long id,
        String name,
        TransactionType type
) {}
