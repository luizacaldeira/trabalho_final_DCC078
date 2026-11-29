package com.empresa.crm.venda.dto;

import java.time.LocalDateTime;

import com.empresa.crm.venda.Venda;

public record VendaResponse(
        Long id,
        Long clienteId,
        Long planoId,
        double valor,
        String status,
        LocalDateTime criadaEm
) {

    public static VendaResponse de(Venda venda) {
        return new VendaResponse(
                venda.getId(),
                venda.getCliente().getId(),
                venda.getPlano().getId(),
                venda.getValor(),
                venda.getEstado().getCodigo(),
                venda.getCriadaEm());
    }
}
