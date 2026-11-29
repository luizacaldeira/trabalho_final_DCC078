package com.empresa.crm.plano;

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

import com.empresa.crm.comum.RecursoNaoEncontradoException;
import com.empresa.crm.plano.dto.PlanoRequest;
import com.empresa.crm.plano.dto.PlanoResponse;

@WebMvcTest(PlanoController.class)
class PlanoControllerTest {

    private static final String JSON_VALIDO = """
            {"nome": "Fibra 500", "velocidadeMbps": 500, "valor": 129.90}
            """;

    private static final PlanoResponse RESPOSTA = new PlanoResponse(1L, "Fibra 500", 500, 129.90);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PlanoService planoService;

    @Test
    void criarRetorna201ComOPlanoCriado() throws Exception {
        when(planoService.criar(any())).thenReturn(RESPOSTA);

        mockMvc.perform(post("/planos").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.valor").value(129.90));
    }

    @Test
    void criarComDadosInvalidosRetorna400ComErroPorCampo() throws Exception {
        String json = """
                {"nome": " ", "velocidadeMbps": 0, "valor": -10}
                """;

        mockMvc.perform(post("/planos").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.nome").value("Nome é obrigatório"))
                .andExpect(jsonPath("$.velocidadeMbps").value("Velocidade deve ser maior que zero"))
                .andExpect(jsonPath("$.valor").value("Valor deve ser maior que zero"));

        verifyNoInteractions(planoService);
    }

    @Test
    void criarSemCamposObrigatoriosRetorna400() throws Exception {
        mockMvc.perform(post("/planos").contentType(MediaType.APPLICATION_JSON).content("{\"nome\": \"Fibra\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.velocidadeMbps").value("Velocidade é obrigatória"))
                .andExpect(jsonPath("$.valor").value("Valor é obrigatório"));
    }

    @Test
    void listarRetorna200() throws Exception {
        when(planoService.listar()).thenReturn(List.of(RESPOSTA));

        mockMvc.perform(get("/planos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Fibra 500"));
    }

    @Test
    void buscarInexistenteRetorna404() throws Exception {
        when(planoService.buscar(99L)).thenThrow(new RecursoNaoEncontradoException("Plano não encontrado"));

        mockMvc.perform(get("/planos/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Plano não encontrado"));
    }

    @Test
    void atualizarRetorna200() throws Exception {
        when(planoService.atualizar(eq(1L), any(PlanoRequest.class))).thenReturn(RESPOSTA);

        mockMvc.perform(put("/planos/1").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void removerRetorna204() throws Exception {
        mockMvc.perform(delete("/planos/1"))
                .andExpect(status().isNoContent());

        verify(planoService).remover(1L);
    }

    @Test
    void removerInexistenteRetorna404() throws Exception {
        doThrow(new RecursoNaoEncontradoException("Plano não encontrado")).when(planoService).remover(99L);

        mockMvc.perform(delete("/planos/99"))
                .andExpect(status().isNotFound());
    }
}
