package com.empresa.crm.plano.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PlanoRequest(
        @NotBlank(message = "Nome é obrigatório")
        String nome,

        @NotNull(message = "Velocidade é obrigatória")
        @Positive(message = "Velocidade deve ser maior que zero")
        Integer velocidadeMbps,

        @NotNull(message = "Valor é obrigatório")
        @Positive(message = "Valor deve ser maior que zero")
        Double valor
) {}
