package com.empresa.crm.cliente;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    boolean existsByCpf(String cpf);

    /** Usado na atualização: verifica se outro cliente, que não o próprio, já tem o CPF. */
    boolean existsByCpfAndIdNot(String cpf, Long id);
}
