package com.empresa.crm.venda.status;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class EstadoVendaConverterTest {

    private final EstadoVendaConverter converter = new EstadoVendaConverter();

    static Stream<EstadoVenda> estados() {
        return Stream.of(EstadoAberta.INSTANCIA, EstadoEmNegociacao.INSTANCIA,
                EstadoFechada.INSTANCIA, EstadoCancelada.INSTANCIA);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("estados")
    void gravaOCodigoELeDeVoltaAMesmaInstancia(EstadoVenda estado) {
        String codigo = converter.convertToDatabaseColumn(estado);

        assertThat(codigo).isEqualTo(estado.getCodigo());
        assertThat(converter.convertToEntityAttribute(codigo)).isSameAs(estado);
    }

    @Test
    void codigoDesconhecidoLancaExcecao() {
        assertThatThrownBy(() -> converter.convertToEntityAttribute("PAUSADA"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Status desconhecido: PAUSADA");
    }

    @Test
    void nuloContinuaNulo() {
        assertThat(converter.convertToDatabaseColumn(null)).isNull();
        assertThat(converter.convertToEntityAttribute(null)).isNull();
    }
}
