package com.empresa.crm.cliente;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

@DataJpaTest
class ClienteRepositoryTest {

    @Autowired
    private ClienteRepository repository;

    @Test
    void salvaClienteComSegmento() {
        Cliente salvo = repository.save(new Cliente("Maria", "52998224725", "maria@email.com", Segmento.B2B));

        Cliente encontrado = repository.findById(salvo.getId()).orElseThrow();
        assertThat(encontrado.getNome()).isEqualTo("Maria");
        assertThat(encontrado.getSegmento()).isEqualTo(Segmento.B2B);
    }

    @Test
    void existsByCpfIndicaSeCpfJaEstaCadastrado() {
        repository.save(new Cliente("Maria", "52998224725", null, Segmento.B2C));

        assertThat(repository.existsByCpf("52998224725")).isTrue();
        assertThat(repository.existsByCpf("11144477735")).isFalse();
    }

    @Test
    void naoPermiteCpfDuplicado() {
        repository.saveAndFlush(new Cliente("Maria", "52998224725", null, Segmento.B2C));

        assertThatThrownBy(() -> repository.saveAndFlush(
                new Cliente("João", "52998224725", null, Segmento.B2B)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
