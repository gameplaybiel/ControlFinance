package dev.gabriel.ControlFinance.dto;

import java.time.LocalDate;

public record UserResponseDTO(
        Long id,
        String username,
        LocalDate createdAt
) {}
