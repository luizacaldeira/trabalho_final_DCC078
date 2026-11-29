package com.empresa.crm.venda;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.empresa.crm.cliente.Cliente;
import com.empresa.crm.cliente.ClienteRepository;
import com.empresa.crm.cliente.Segmento;
import com.empresa.crm.comum.RecursoNaoEncontradoException;
import com.empresa.crm.plano.Plano;
import com.empresa.crm.plano.PlanoRepository;
import com.empresa.crm.venda.dto.VendaRequest;
import com.empresa.crm.venda.dto.VendaResponse;
import com.empresa.crm.venda.preco.CalculoPrecoB2B;
import com.empresa.crm.venda.preco.CalculoPrecoB2C;
import com.empresa.crm.venda.regra.RegrasVenda;
import com.empresa.crm.venda.status.EstadoAberta;

@ExtendWith(MockitoExtension.class)
class VendaServiceTest {

    @Mock
    private VendaRepository vendaRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private PlanoRepository planoRepository;

    private VendaService service;

    private final Cliente clienteB2C = new Cliente("Ana", "12345678909", "ana@email.com", Segmento.B2C);
    private final Cliente clienteB2B = new Cliente("Empresa X", "98765432100", "x@empresa.com", Segmento.B2B);
    private final Plano plano = new Plano("Fibra 500", 500, 100.0);
    private final VendaRequest request = new VendaRequest(1L, 2L, null);

    @BeforeEach
    void setUp() {
        service = new VendaService(
                vendaRepository,
                clienteRepository,
                planoRepository,
                Map.of("B2C", new CalculoPrecoB2C(), "B2B", new CalculoPrecoB2B()),
                new RegrasVenda(7, 15.0, 50.0));
    }

    @Test
    void criarParaClienteB2CUsaOValorDoPlano() {
        prepararCriacao(clienteB2C, plano);

        VendaResponse resposta = service.criar(request);

        assertThat(resposta.valor()).isEqualTo(100.0);
        assertThat(resposta.status()).isEqualTo("ABERTA");
    }

    @Test
    void criarParaClienteB2BAplicaODescontoCorporativo() {
        prepararCriacao(clienteB2B, plano);

        assertThat(service.criar(request).valor()).isCloseTo(90.0, within(1e-9));
    }

    @Test
    void criarComDescontoAplicaSobreOValorDaEstrategia() {
        prepararCriacao(clienteB2B, plano);

        VendaResponse resposta = service.criar(new VendaRequest(1L, 2L, 10.0));

        assertThat(resposta.valor()).isCloseTo(81.0, within(1e-9));
    }

    @Test
    void criarComDescontoIgualAoMaximoEPermitido() {
        prepararCriacao(clienteB2C, plano);

        VendaResponse resposta = service.criar(new VendaRequest(1L, 2L, 15.0));

        assertThat(resposta.valor()).isCloseTo(85.0, within(1e-9));
    }

    @Test
    void criarComDescontoAcimaDoMaximoLancaExcecaoENaoSalva() {
        assertThatThrownBy(() -> service.criar(new VendaRequest(1L, 2L, 20.0)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Desconto de 20.0% acima do máximo de 15.0%");
        verifyNoInteractions(vendaRepository);
    }

    @Test
    void criarComDescontoQueDeixaAbaixoDoMinimoLancaExcecao() {
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteB2C));
        when(planoRepository.findById(2L)).thenReturn(Optional.of(new Plano("Básico", 50, 55.0)));

        assertThatThrownBy(() -> service.criar(new VendaRequest(1L, 2L, 10.0)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("abaixo do mínimo");
        verify(vendaRepository, never()).save(any());
    }

    @Test
    void criarComValorAbaixoDoMinimoLancaExcecaoENaoSalva() {
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteB2B));
        when(planoRepository.findById(2L)).thenReturn(Optional.of(new Plano("Básico", 50, 55.0)));

        assertThatThrownBy(() -> service.criar(request))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("abaixo do mínimo");
        verify(vendaRepository, never()).save(any());
    }

    @Test
    void criarComValorIgualAoMinimoEPermitido() {
        prepararCriacao(clienteB2C, new Plano("Básico", 50, 50.0));

        assertThat(service.criar(request).valor()).isEqualTo(50.0);
    }

    @Test
    void criarComClienteInexistenteLancaNaoEncontrado() {
        when(clienteRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.criar(request))
                .isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessage("Cliente não encontrado");
        verify(vendaRepository, never()).save(any());
    }

    @Test
    void criarComPlanoInexistenteLancaNaoEncontrado() {
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteB2C));
        when(planoRepository.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.criar(request))
                .isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessage("Plano não encontrado");
        verify(vendaRepository, never()).save(any());
    }

    @Test
    void vendaAbertaHaMaisDoQueOPrazoEstaExpirada() {
        assertThat(service.estaExpirada(vendaCriadaHaDias(8))).isTrue();
    }

    @Test
    void vendaDentroDoPrazoNaoEstaExpirada() {
        assertThat(service.estaExpirada(vendaCriadaHaDias(6))).isFalse();
    }

    @Test
    void negociarVendaAbertaMudaOStatus() {
        when(vendaRepository.findById(5L)).thenReturn(Optional.of(vendaCriadaHaDias(0)));

        assertThat(service.negociar(5L).status()).isEqualTo("EM_NEGOCIACAO");
    }

    @Test
    void fecharVendaAbertaERejeitadoPeloEstado() {
        when(vendaRepository.findById(5L)).thenReturn(Optional.of(vendaCriadaHaDias(0)));

        assertThatThrownBy(() -> service.fechar(5L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Não é possível fechar uma venda aberta");
    }

    @Test
    void fecharVendaExpiradaLancaExcecaoSemMudarOEstado() {
        Venda venda = vendaCriadaHaDias(8);
        when(vendaRepository.findById(5L)).thenReturn(Optional.of(venda));

        assertThatThrownBy(() -> service.fechar(5L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Venda expirada");
        assertThat(venda.getEstado()).isSameAs(EstadoAberta.INSTANCIA);
    }

    @Test
    void cancelarVendaExpiradaLancaExcecaoSemMudarOEstado() {
        Venda venda = vendaCriadaHaDias(8);
        when(vendaRepository.findById(5L)).thenReturn(Optional.of(venda));

        assertThatThrownBy(() -> service.cancelar(5L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Venda expirada");
        assertThat(venda.getEstado()).isSameAs(EstadoAberta.INSTANCIA);
    }

    @Test
    void listarRetornaTodasAsVendas() {
        when(vendaRepository.findAll()).thenReturn(List.of(vendaCriadaHaDias(8), vendaCriadaHaDias(1)));

        assertThat(service.listar()).hasSize(2);
    }

    @Test
    void buscarVendaInexistenteLancaNaoEncontrado() {
        when(vendaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscar(99L))
                .isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessage("Venda não encontrada");
    }

    private void prepararCriacao(Cliente cliente, Plano planoDaVenda) {
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(planoRepository.findById(2L)).thenReturn(Optional.of(planoDaVenda));
        when(vendaRepository.save(any(Venda.class))).thenAnswer(invocacao -> invocacao.getArgument(0));
    }

    private Venda vendaCriadaHaDias(int dias) {
        Venda venda = new Venda(clienteB2C, plano, 100.0);
        ReflectionTestUtils.setField(venda, "criadaEm", LocalDateTime.now().minusDays(dias));
        return venda;
    }
}
