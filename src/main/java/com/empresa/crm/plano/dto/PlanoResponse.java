package com.empresa.crm.plano.dto;

import com.empresa.crm.plano.Plano;

public record PlanoResponse(
        Long id,
        String nome,
        int velocidadeMbps,
        double valor
) {

    public static PlanoResponse de(Plano plano) {
        return new PlanoResponse(plano.getId(), plano.getNome(), plano.getVelocidadeMbps(), plano.getValor());
    }
}
