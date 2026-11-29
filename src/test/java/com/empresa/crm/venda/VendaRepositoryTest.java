package com.empresa.crm.venda;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import com.empresa.crm.cliente.Cliente;
import com.empresa.crm.cliente.Segmento;
import com.empresa.crm.plano.Plano;
import com.empresa.crm.venda.status.EstadoAberta;
import com.empresa.crm.venda.status.EstadoCancelada;
import com.empresa.crm.venda.status.EstadoFechada;

@DataJpaTest
class VendaRepositoryTest {

    @Autowired
    private VendaRepository repository;

    @Autowired
    private TestEntityManager em;

    private Cliente cliente;
    private Plano plano;

    @BeforeEach
    void setUp() {
        cliente = em.persist(new Cliente("Maria", "52998224725", "maria@email.com", Segmento.B2C));
        plano = em.persist(new Plano("Fibra 500", 500, 129.90));
    }

    @Test
    void novaVendaComecaAbertaComDataDeCriacao() {
        Venda venda = repository.saveAndFlush(new Venda(cliente, plano, 129.90));
        em.clear();

        Venda lida = repository.findById(venda.getId()).orElseThrow();
        assertThat(lida.getEstado()).isSameAs(EstadoAberta.INSTANCIA);
        assertThat(lida.getCriadaEm()).isNotNull();
        assertThat(lida.getValor()).isEqualTo(129.90);
        assertThat(lida.getCliente().getId()).isEqualTo(cliente.getId());
        assertThat(lida.getPlano().getId()).isEqualTo(plano.getId());
    }

    @Test
    void gravaOCodigoDoEstadoNaColunaStatusELeDeVoltaAInstancia() {
        Venda venda = new Venda(cliente, plano, 129.90);
        venda.negociar();
        venda.fechar();
        repository.saveAndFlush(venda);
        em.clear();

        Object status = em.getEntityManager()
                .createNativeQuery("select status from venda where id = :id")
                .setParameter("id", venda.getId())
                .getSingleResult();
        assertThat(status).isEqualTo("FECHADA");
        assertThat(repository.findById(venda.getId()).orElseThrow().getEstado())
                .isSameAs(EstadoFechada.INSTANCIA);
    }

    @Test
    void transicaoDaEntidadeDelegaParaOEstadoAtual() {
        Venda venda = new Venda(cliente, plano, 129.90);

        venda.cancelar();

        assertThat(venda.getEstado()).isSameAs(EstadoCancelada.INSTANCIA);
        assertThatThrownBy(venda::negociar)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Não é possível negociar uma venda cancelada");
    }
}
