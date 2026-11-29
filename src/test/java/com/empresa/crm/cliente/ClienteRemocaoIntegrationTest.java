package com.empresa.crm.cliente;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import com.empresa.crm.plano.Plano;
import com.empresa.crm.plano.PlanoRepository;
import com.empresa.crm.venda.Venda;
import com.empresa.crm.venda.VendaRepository;

@SpringBootTest
@AutoConfigureMockMvc
class ClienteRemocaoIntegrationTest {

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
    void removerClienteSemVendasRetorna204() throws Exception {
        Cliente cliente = clienteRepository.save(new Cliente("Maria", "52998224725", null, Segmento.B2C));

        mockMvc.perform(delete("/clientes/" + cliente.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void removerClienteComVendaRetorna409() throws Exception {
        Cliente cliente = clienteRepository.save(new Cliente("Maria", "52998224725", null, Segmento.B2C));
        Plano plano = planoRepository.save(new Plano("Fibra 500", 500, 129.90));
        vendaRepository.save(new Venda(cliente, plano, 129.90));

        mockMvc.perform(delete("/clientes/" + cliente.getId()))
                .andExpect(status().isConflict());
    }
}
