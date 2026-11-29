package com.empresa.crm.plano;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import com.empresa.crm.cliente.Cliente;
import com.empresa.crm.cliente.ClienteRepository;
import com.empresa.crm.cliente.Segmento;
import com.empresa.crm.venda.Venda;
import com.empresa.crm.venda.VendaRepository;

@SpringBootTest
@AutoConfigureMockMvc
class PlanoRemocaoIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private PlanoRepository planoRepository;

    @Autowired
    private VendaRepository vendaRepository;

    @AfterEach
    void limpar() {
        vendaRepository.deleteAll();
        planoRepository.deleteAll();
        clienteRepository.deleteAll();
    }

    @Test
    void removerPlanoSemVendasRetorna204() throws Exception {
        Plano plano = planoRepository.save(new Plano("Fibra 500", 500, 129.90));

        mockMvc.perform(delete("/planos/" + plano.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void removerPlanoComVendaRetorna409() throws Exception {
        Cliente cliente = clienteRepository.save(new Cliente("Maria", "52998224725", null, Segmento.B2C));
        Plano plano = planoRepository.save(new Plano("Fibra 500", 500, 129.90));
        vendaRepository.save(new Venda(cliente, plano, 129.90));

        mockMvc.perform(delete("/planos/" + plano.getId()))
                .andExpect(status().isConflict());
    }
}
