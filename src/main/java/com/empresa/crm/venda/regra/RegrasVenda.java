package com.empresa.crm.venda.regra;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Regras comerciais únicas para todas as vendas.
 *
 * <p>Singleton: o Spring cria um único bean a partir das propriedades {@code venda.*}
 * do {@code application.yml}. Por ser um {@code record}, é imutável.
 */
@ConfigurationProperties(prefix = "venda")
public record RegrasVenda(
        int prazoExpiracaoDias,
        double descontoMaximoPercentual,
        double valorMinimo
) {}
