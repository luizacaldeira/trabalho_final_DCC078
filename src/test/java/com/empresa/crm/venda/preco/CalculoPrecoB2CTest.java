package com.empresa.crm.venda.preco;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CalculoPrecoB2CTest {

    private final CalculoPreco calculo = new CalculoPrecoB2C();

    @Test
    void retornaOValorBase() {
        assertThat(calculo.calcular(129.90)).isEqualTo(129.90);
    }

    @Test
    void valorBaseZeroResultaEmZero() {
        assertThat(calculo.calcular(0.0)).isZero();
    }
}
