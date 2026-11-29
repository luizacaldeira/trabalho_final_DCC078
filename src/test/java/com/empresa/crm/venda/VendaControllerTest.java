package com.empresa.crm.venda;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.empresa.crm.comum.RecursoNaoEncontradoException;
import com.empresa.crm.venda.dto.VendaResponse;

@WebMvcTest(VendaController.class)
class VendaControllerTest {

    private static final String JSON_VALIDO = """
            {"clienteId": 10, "planoId": 20}
            """;

    private static final VendaResponse RESPOSTA =
            new VendaResponse(1L, 10L, 20L, 90.0, "ABERTA", LocalDateTime.of(2026, 11, 29, 10, 0));

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VendaService vendaService;

    @Test
    void criarRetorna201ComAVendaCriada() throws Exception {
        when(vendaService.criar(any())).thenReturn(RESPOSTA);

        mockMvc.perform(post("/vendas").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.valor").value(90.0))
                .andExpect(jsonPath("$.status").value("ABERTA"));
    }

    @Test
    void criarSemCamposObrigatoriosRetorna400ComErroPorCampo() throws Exception {
        mockMvc.perform(post("/vendas").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.clienteId").value("Cliente é obrigatório"))
                .andExpect(jsonPath("$.planoId").value("Plano é obrigatório"));
        verifyNoInteractions(vendaService);
    }

    @Test
    void criarComDescontoNegativoRetorna400() throws Exception {
        String json = """
                {"clienteId": 10, "planoId": 20, "descontoPercentual": -5}
                """;

        mockMvc.perform(post("/vendas").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.descontoPercentual").value("Desconto não pode ser negativo"));
        verifyNoInteractions(vendaService);
    }

    @Test
    void criarComDescontoAcimaDoMaximoRetorna409() throws Exception {
        when(vendaService.criar(any())).thenThrow(new IllegalStateException("Desconto de 20.0% acima do máximo de 15.0%"));
        String json = """
                {"clienteId": 10, "planoId": 20, "descontoPercentual": 20}
                """;

        mockMvc.perform(post("/vendas").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").value("Desconto de 20.0% acima do máximo de 15.0%"));
    }

    @Test
    void criarComValorAbaixoDoMinimoRetorna409() throws Exception {
        when(vendaService.criar(any())).thenThrow(new IllegalStateException("Valor da venda abaixo do mínimo"));

        mockMvc.perform(post("/vendas").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isConflict());
    }

    @Test
    void listarRetorna200() throws Exception {
        when(vendaService.listar()).thenReturn(List.of(RESPOSTA));

        mockMvc.perform(get("/vendas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void buscarRetorna200() throws Exception {
        when(vendaService.buscar(1L)).thenReturn(RESPOSTA);

        mockMvc.perform(get("/vendas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clienteId").value(10));
    }

    @Test
    void buscarInexistenteRetorna404() throws Exception {
        when(vendaService.buscar(99L)).thenThrow(new RecursoNaoEncontradoException("Venda não encontrada"));

        mockMvc.perform(get("/vendas/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Venda não encontrada"));
    }

    @Test
    void negociarRetorna200ComONovoStatus() throws Exception {
        when(vendaService.negociar(1L)).thenReturn(
                new VendaResponse(1L, 10L, 20L, 90.0, "EM_NEGOCIACAO", RESPOSTA.criadaEm()));

        mockMvc.perform(post("/vendas/1/negociar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("EM_NEGOCIACAO"));
    }

    @Test
    void fecharComTransicaoInvalidaRetorna409() throws Exception {
        when(vendaService.fechar(1L)).thenThrow(new IllegalStateException("Não é possível fechar uma venda aberta"));

        mockMvc.perform(post("/vendas/1/fechar"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").value("Não é possível fechar uma venda aberta"));
    }

    @Test
    void cancelarVendaExpiradaRetorna409() throws Exception {
        when(vendaService.cancelar(1L)).thenThrow(new IllegalStateException("Venda expirada"));

        mockMvc.perform(post("/vendas/1/cancelar"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").value("Venda expirada"));
    }

    @Test
    void fecharVendaInexistenteRetorna404() throws Exception {
        when(vendaService.fechar(99L)).thenThrow(new RecursoNaoEncontradoException("Venda não encontrada"));

        mockMvc.perform(post("/vendas/99/fechar"))
                .andExpect(status().isNotFound());
    }
}
