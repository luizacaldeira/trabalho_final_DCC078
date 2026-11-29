package com.empresa.crm.venda.regra;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "venda")
public record RegrasVenda(
        int prazoExpiracaoDias,
        double descontoMaximoPercentual,
        double valorMinimo
) {}
