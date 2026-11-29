package com.empresa.crm.cliente.dto;

import org.hibernate.validator.constraints.br.CPF;

import com.empresa.crm.cliente.Segmento;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ClienteRequest(
        @NotBlank(message = "Nome é obrigatório")
        String nome,

        @NotBlank(message = "CPF é obrigatório")
        @CPF(message = "CPF inválido")
        String cpf,

        @Email(message = "E-mail inválido")
        String email,

        @NotNull(message = "Segmento é obrigatório")
        Segmento segmento
) {}
