package com.empresa.crm.venda.regra;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

@SpringBootTest
class RegrasVendaTest {

    @Autowired
    private RegrasVenda regras;

    @Autowired
    private ApplicationContext context;

    @Test
    void carregaValoresDoApplicationYml() {
        assertThat(regras.prazoExpiracaoDias()).isEqualTo(7);
        assertThat(regras.descontoMaximoPercentual()).isEqualTo(15.0);
        assertThat(regras.valorMinimo()).isEqualTo(50.0);
    }

    @Test
    void existeUmaUnicaInstanciaNoContexto() {
        assertThat(context.getBeansOfType(RegrasVenda.class)).hasSize(1);
        assertThat(context.getBean(RegrasVenda.class)).isSameAs(regras);
    }
}
