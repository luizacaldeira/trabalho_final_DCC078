package com.empresa.crm.plano;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.empresa.crm.comum.RecursoNaoEncontradoException;
import com.empresa.crm.plano.dto.PlanoRequest;
import com.empresa.crm.plano.dto.PlanoResponse;

@ExtendWith(MockitoExtension.class)
class PlanoServiceTest {

    @Mock
    private PlanoRepository repository;

    @InjectMocks
    private PlanoService service;

    private final PlanoRequest request = new PlanoRequest("Fibra 500", 500, 129.90);

    @Test
    void criarSalvaOPlano() {
        when(repository.save(any(Plano.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        PlanoResponse resposta = service.criar(request);

        assertThat(resposta.nome()).isEqualTo("Fibra 500");
        assertThat(resposta.velocidadeMbps()).isEqualTo(500);
        assertThat(resposta.valor()).isEqualTo(129.90);
    }

    @Test
    void atualizarAlteraOsDadosDoPlano() {
        Plano existente = new Plano("Fibra 300", 300, 99.90);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));

        service.atualizar(1L, request);

        assertThat(existente.getNome()).isEqualTo("Fibra 500");
        assertThat(existente.getVelocidadeMbps()).isEqualTo(500);
        assertThat(existente.getValor()).isEqualTo(129.90);
    }

    @Test
    void buscarInexistenteLancaNaoEncontrado() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscar(99L))
                .isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessage("Plano não encontrado");
    }

    @Test
    void removerInexistenteNaoApagaNada() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.remover(99L))
                .isInstanceOf(RecursoNaoEncontradoException.class);
        verify(repository, never()).delete(any());
    }
}
