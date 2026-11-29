package com.empresa.crm.venda.status;

public final class EstadoFechada extends EstadoVenda {

    public static final EstadoFechada INSTANCIA = new EstadoFechada();

    private EstadoFechada() {
    }

    @Override
    public String getCodigo() {
        return "FECHADA";
    }

    @Override
    protected String getNome() {
        return "fechada";
    }
}
