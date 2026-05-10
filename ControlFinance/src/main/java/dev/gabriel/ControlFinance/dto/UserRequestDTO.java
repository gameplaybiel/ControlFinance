package dev.gabriel.ControlFinance.dto;

import jakarta.validation.constraints.NotBlank;

public record UserRequestDTO(

        @NotBlank(message = "Username é obrigatório")
        String username,

        @NotBlank(message = "A senha é obrigatória")
        String password
) {}
