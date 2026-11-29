package com.empresa.crm.venda.status;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.function.UnaryOperator;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class EstadoVendaTest {

    // Transições válidas

    @Test
    void abertaPodeSerNegociada() {
        assertThat(EstadoAberta.INSTANCIA.negociar()).isSameAs(EstadoEmNegociacao.INSTANCIA);
    }

    @Test
    void abertaPodeSerCancelada() {
        assertThat(EstadoAberta.INSTANCIA.cancelar()).isSameAs(EstadoCancelada.INSTANCIA);
    }

    @Test
    void emNegociacaoPodeSerFechada() {
        assertThat(EstadoEmNegociacao.INSTANCIA.fechar()).isSameAs(EstadoFechada.INSTANCIA);
    }

    @Test
    void emNegociacaoPodeSerCancelada() {
        assertThat(EstadoEmNegociacao.INSTANCIA.cancelar()).isSameAs(EstadoCancelada.INSTANCIA);
    }

    // Transições não permitidas

    static Stream<Arguments> transicoesNaoPermitidas() {
        UnaryOperator<EstadoVenda> negociar = EstadoVenda::negociar;
        UnaryOperator<EstadoVenda> fechar = EstadoVenda::fechar;
        UnaryOperator<EstadoVenda> cancelar = EstadoVenda::cancelar;
        return Stream.of(
                Arguments.of(EstadoAberta.INSTANCIA, "fechar", fechar, "Não é possível fechar uma venda aberta"),
                Arguments.of(EstadoEmNegociacao.INSTANCIA, "negociar", negociar,
                        "Não é possível negociar uma venda em negociação"),
                Arguments.of(EstadoFechada.INSTANCIA, "negociar", negociar, "Não é possível negociar uma venda fechada"),
                Arguments.of(EstadoFechada.INSTANCIA, "fechar", fechar, "Não é possível fechar uma venda fechada"),
                Arguments.of(EstadoFechada.INSTANCIA, "cancelar", cancelar, "Não é possível cancelar uma venda fechada"),
                Arguments.of(EstadoCancelada.INSTANCIA, "negociar", negociar,
                        "Não é possível negociar uma venda cancelada"),
                Arguments.of(EstadoCancelada.INSTANCIA, "fechar", fechar, "Não é possível fechar uma venda cancelada"),
                Arguments.of(EstadoCancelada.INSTANCIA, "cancelar", cancelar,
                        "Não é possível cancelar uma venda cancelada"));
    }

    @ParameterizedTest(name = "{0} não aceita {1}")
    @MethodSource("transicoesNaoPermitidas")
    void transicaoNaoPermitidaLancaExcecao(EstadoVenda estado, String acao,
                                           UnaryOperator<EstadoVenda> transicao, String mensagem) {
        assertThatThrownBy(() -> transicao.apply(estado))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage(mensagem);
    }

    @Test
    void cadaEstadoTemCodigoProprio() {
        assertThat(EstadoAberta.INSTANCIA.getCodigo()).isEqualTo("ABERTA");
        assertThat(EstadoEmNegociacao.INSTANCIA.getCodigo()).isEqualTo("EM_NEGOCIACAO");
        assertThat(EstadoFechada.INSTANCIA.getCodigo()).isEqualTo("FECHADA");
        assertThat(EstadoCancelada.INSTANCIA.getCodigo()).isEqualTo("CANCELADA");
    }
}
