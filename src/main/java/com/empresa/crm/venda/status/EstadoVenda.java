package com.empresa.crm.venda.status;

/**
 * Estado de uma venda (padrão State). Cada subclasse sabe quais transições aceita
 * e para qual estado cada uma leva; as transições não aceitas lançam
 * {@link IllegalStateException}, respondida com 409 pela API.
 */
public abstract class EstadoVenda {

    public EstadoVenda negociar() {
        throw naoPermitido("negociar");
    }

    public EstadoVenda fechar() {
        throw naoPermitido("fechar");
    }

    public EstadoVenda cancelar() {
        throw naoPermitido("cancelar");
    }

    /** Código gravado no banco e exposto na API, por exemplo "ABERTA". */
    public abstract String getCodigo();

    /** Nome usado nas mensagens de erro, por exemplo "aberta". */
    protected abstract String getNome();

    private IllegalStateException naoPermitido(String acao) {
        return new IllegalStateException("Não é possível " + acao + " uma venda " + getNome());
    }

    @Override
    public String toString() {
        return getCodigo();
    }
}
