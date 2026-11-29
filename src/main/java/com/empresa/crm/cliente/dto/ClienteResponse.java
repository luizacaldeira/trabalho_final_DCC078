package com.empresa.crm.cliente.dto;

import com.empresa.crm.cliente.Cliente;
import com.empresa.crm.cliente.Segmento;

public record ClienteResponse(
        Long id,
        String nome,
        String cpf,
        String email,
        Segmento segmento
) {

    public static ClienteResponse de(Cliente cliente) {
        return new ClienteResponse(
                cliente.getId(),
                cliente.getNome(),
                cliente.getCpf(),
                cliente.getEmail(),
                cliente.getSegmento());
    }
}
