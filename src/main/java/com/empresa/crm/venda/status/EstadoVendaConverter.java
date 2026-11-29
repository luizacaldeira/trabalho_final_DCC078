package com.empresa.crm.venda.status;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Grava o código do estado (por exemplo "FECHADA") na coluna e, ao ler, devolve a
 * instância correspondente. É o único lugar que liga o texto do banco às classes de estado.
 */
@Converter
public class EstadoVendaConverter implements AttributeConverter<EstadoVenda, String> {

    private static final Map<String, EstadoVenda> ESTADOS = Stream.of(
                    EstadoAberta.INSTANCIA,
                    EstadoEmNegociacao.INSTANCIA,
                    EstadoFechada.INSTANCIA,
                    EstadoCancelada.INSTANCIA)
            .collect(Collectors.toUnmodifiableMap(EstadoVenda::getCodigo, Function.identity()));

    @Override
    public String convertToDatabaseColumn(EstadoVenda estado) {
        return estado == null ? null : estado.getCodigo();
    }

    @Override
    public EstadoVenda convertToEntityAttribute(String codigo) {
        if (codigo == null) {
            return null;
        }
        EstadoVenda estado = ESTADOS.get(codigo);
        if (estado == null) {
            throw new IllegalArgumentException("Status desconhecido: " + codigo);
        }
        return estado;
    }
}
