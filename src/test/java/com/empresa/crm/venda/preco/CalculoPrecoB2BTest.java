package com.empresa.crm.venda.preco;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class CalculoPrecoB2BTest {

    private final CalculoPreco calculo = new CalculoPrecoB2B();

    @Test
    void aplicaDezPorCentoDeDesconto() {
        assertThat(calculo.calcular(100.0)).isCloseTo(90.0, within(1e-9));
    }

    @Test
    void aplicaDescontoSobreValorComCentavos() {
        assertThat(calculo.calcular(129.90)).isCloseTo(116.91, within(1e-9));
    }

    @Test
    void valorBaseZeroResultaEmZero() {
        assertThat(calculo.calcular(0.0)).isZero();
    }
}
