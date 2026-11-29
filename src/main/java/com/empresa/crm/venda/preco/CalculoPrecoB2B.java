package com.empresa.crm.venda.preco;

import org.springframework.stereotype.Component;

@Component("B2B")
public class CalculoPrecoB2B implements CalculoPreco {

    private static final double FATOR_DESCONTO_CORPORATIVO = 0.90;

    @Override
    public double calcular(double valorBase) {
        return valorBase * FATOR_DESCONTO_CORPORATIVO;
    }
}
