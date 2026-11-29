package com.empresa.crm.cliente;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.empresa.crm.cliente.dto.ClienteRequest;
import com.empresa.crm.cliente.dto.ClienteResponse;
import com.empresa.crm.comum.RecursoNaoEncontradoException;

@WebMvcTest(ClienteController.class)
class ClienteControllerTest {

    private static final String JSON_VALIDO = """
            {"nome": "Maria", "cpf": "529.982.247-25", "email": "maria@email.com", "segmento": "B2B"}
            """;

    private static final ClienteResponse RESPOSTA =
            new ClienteResponse(1L, "Maria", "52998224725", "maria@email.com", Segmento.B2B);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClienteService clienteService;

    @Test
    void criarRetorna201ComOClienteCriado() throws Exception {
        when(clienteService.criar(any())).thenReturn(RESPOSTA);

        mockMvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.segmento").value("B2B"));
    }

    @Test
    void criarComDadosInvalidosRetorna400ComErroPorCampo() throws Exception {
        String json = """
                {"nome": "", "cpf": "123.456.789-00", "email": "nao-e-email"}
                """;

        mockMvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.nome").value("Nome é obrigatório"))
                .andExpect(jsonPath("$.cpf").value("CPF inválido"))
                .andExpect(jsonPath("$.email").value("E-mail inválido"))
                .andExpect(jsonPath("$.segmento").value("Segmento é obrigatório"));

        verifyNoInteractions(clienteService);
    }

    @Test
    void criarComCpfDuplicadoRetorna409() throws Exception {
        when(clienteService.criar(any())).thenThrow(new IllegalStateException("Já existe um cliente com este CPF"));

        mockMvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").value("Já existe um cliente com este CPF"));
    }

    @Test
    void listarRetorna200() throws Exception {
        when(clienteService.listar()).thenReturn(List.of(RESPOSTA));

        mockMvc.perform(get("/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Maria"));
    }

    @Test
    void buscarInexistenteRetorna404() throws Exception {
        when(clienteService.buscar(99L)).thenThrow(new RecursoNaoEncontradoException("Cliente não encontrado"));

        mockMvc.perform(get("/clientes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Cliente não encontrado"));
    }

    @Test
    void atualizarRetorna200() throws Exception {
        when(clienteService.atualizar(eq(1L), any(ClienteRequest.class))).thenReturn(RESPOSTA);

        mockMvc.perform(put("/clientes/1").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void removerRetorna204() throws Exception {
        mockMvc.perform(delete("/clientes/1"))
                .andExpect(status().isNoContent());

        verify(clienteService).remover(1L);
    }

    @Test
    void removerInexistenteRetorna404() throws Exception {
        doThrow(new RecursoNaoEncontradoException("Cliente não encontrado")).when(clienteService).remover(99L);

        mockMvc.perform(delete("/clientes/99"))
                .andExpect(status().isNotFound());
    }
}
