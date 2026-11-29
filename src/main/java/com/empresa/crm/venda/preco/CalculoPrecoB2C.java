package com.empresa.crm.venda.preco;

import org.springframework.stereotype.Component;

@Component("B2C")
public class CalculoPrecoB2C implements CalculoPreco {

    @Override
    public double calcular(double valorBase) {
        return valorBase;
    }
}
