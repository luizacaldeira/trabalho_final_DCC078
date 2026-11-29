package com.empresa.crm.venda.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record VendaRequest(
        @NotNull(message = "Cliente é obrigatório")
        Long clienteId,

        @NotNull(message = "Plano é obrigatório")
        Long planoId,

        @PositiveOrZero(message = "Desconto não pode ser negativo")
        Double descontoPercentual
) {}
