package com.empresa.crm.venda.status;

public final class EstadoEmNegociacao extends EstadoVenda {

    public static final EstadoEmNegociacao INSTANCIA = new EstadoEmNegociacao();

    private EstadoEmNegociacao() {
    }

    @Override
    public EstadoVenda fechar() {
        return EstadoFechada.INSTANCIA;
    }

    @Override
    public EstadoVenda cancelar() {
        return EstadoCancelada.INSTANCIA;
    }

    @Override
    public String getCodigo() {
        return "EM_NEGOCIACAO";
    }

    @Override
    protected String getNome() {
        return "em negociação";
    }
}
