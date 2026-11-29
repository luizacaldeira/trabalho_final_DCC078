package com.empresa.crm.venda.preco;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.empresa.crm.cliente.Segmento;

@SpringBootTest
class CalculoPrecoBeansTest {

    @Autowired
    private Map<String, CalculoPreco> calculos;

    @Test
    void existeUmaEstrategiaPorSegmentoComOMesmoNome() {
        String[] segmentos = Arrays.stream(Segmento.values()).map(Segmento::name).toArray(String[]::new);

        assertThat(calculos).containsOnlyKeys(segmentos);
    }

    @Test
    void cadaSegmentoUsaSuaEstrategia() {
        assertThat(calculos.get(Segmento.B2C.name())).isInstanceOf(CalculoPrecoB2C.class);
        assertThat(calculos.get(Segmento.B2B.name())).isInstanceOf(CalculoPrecoB2B.class);
    }
}
