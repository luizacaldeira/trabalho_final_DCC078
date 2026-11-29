package com.empresa.crm.venda.status;

public final class EstadoCancelada extends EstadoVenda {

    public static final EstadoCancelada INSTANCIA = new EstadoCancelada();

    private EstadoCancelada() {
    }

    @Override
    public String getCodigo() {
        return "CANCELADA";
    }

    @Override
    protected String getNome() {
        return "cancelada";
    }
}
