package com.empresa.crm.venda.status;

public final class EstadoAberta extends EstadoVenda {

    public static final EstadoAberta INSTANCIA = new EstadoAberta();

    private EstadoAberta() {
    }

    @Override
    public EstadoVenda negociar() {
        return EstadoEmNegociacao.INSTANCIA;
    }

    @Override
    public EstadoVenda cancelar() {
        return EstadoCancelada.INSTANCIA;
    }

    @Override
    public String getCodigo() {
        return "ABERTA";
    }

    @Override
    protected String getNome() {
        return "aberta";
    }
}
