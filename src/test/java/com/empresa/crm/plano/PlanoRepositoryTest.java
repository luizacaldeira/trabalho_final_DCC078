package com.empresa.crm.plano;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class PlanoRepositoryTest {

    @Autowired
    private PlanoRepository repository;

    @Test
    void salvaEBuscaPlano() {
        Plano salvo = repository.save(new Plano("Fibra 500", 500, 129.90));

        Plano encontrado = repository.findById(salvo.getId()).orElseThrow();
        assertThat(encontrado.getNome()).isEqualTo("Fibra 500");
        assertThat(encontrado.getVelocidadeMbps()).isEqualTo(500);
        assertThat(encontrado.getValor()).isEqualTo(129.90);
    }

    @Test
    void atualizaValorDoPlano() {
        Plano plano = repository.save(new Plano("Fibra 300", 300, 99.90));

        plano.setValor(89.90);
        repository.saveAndFlush(plano);

        assertThat(repository.findById(plano.getId()).orElseThrow().getValor()).isEqualTo(89.90);
    }
}
