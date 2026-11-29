package com.empresa.crm.cliente;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.empresa.crm.cliente.dto.ClienteRequest;
import com.empresa.crm.cliente.dto.ClienteResponse;
import com.empresa.crm.comum.RecursoNaoEncontradoException;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository repository;

    @InjectMocks
    private ClienteService service;

    private final ClienteRequest request =
            new ClienteRequest("Maria", "529.982.247-25", "maria@email.com", Segmento.B2B);

    @Test
    void criarGuardaOCpfSoComDigitos() {
        when(repository.existsByCpf("52998224725")).thenReturn(false);
        when(repository.save(any(Cliente.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        ClienteResponse resposta = service.criar(request);

        ArgumentCaptor<Cliente> salvo = ArgumentCaptor.forClass(Cliente.class);
        verify(repository).save(salvo.capture());
        assertThat(salvo.getValue().getCpf()).isEqualTo("52998224725");
        assertThat(resposta.segmento()).isEqualTo(Segmento.B2B);
    }

    @Test
    void criarComCpfJaCadastradoLancaConflito() {
        when(repository.existsByCpf("52998224725")).thenReturn(true);

        assertThatThrownBy(() -> service.criar(request))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Já existe um cliente com este CPF");
        verify(repository, never()).save(any());
    }

    @Test
    void atualizarAlteraOsDadosDoCliente() {
        Cliente existente = new Cliente("Antigo", "11144477735", null, Segmento.B2C);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.existsByCpfAndIdNot("52998224725", 1L)).thenReturn(false);

        service.atualizar(1L, request);

        assertThat(existente.getNome()).isEqualTo("Maria");
        assertThat(existente.getCpf()).isEqualTo("52998224725");
        assertThat(existente.getSegmento()).isEqualTo(Segmento.B2B);
    }

    @Test
    void atualizarComCpfDeOutroClienteLancaConflito() {
        when(repository.findById(1L)).thenReturn(Optional.of(new Cliente("Antigo", "11144477735", null, Segmento.B2C)));
        when(repository.existsByCpfAndIdNot("52998224725", 1L)).thenReturn(true);

        assertThatThrownBy(() -> service.atualizar(1L, request))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void buscarInexistenteLancaNaoEncontrado() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscar(99L))
                .isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessage("Cliente não encontrado");
    }
}
