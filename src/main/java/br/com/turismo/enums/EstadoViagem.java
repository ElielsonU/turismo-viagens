package br.com.turismo.enums;

public enum EstadoViagem {
    RASCUNHO,
    ABERTA,
    EM_VENDAS,
    CONFIRMADA,
    EM_ANDAMENTO,
    CONCLUIDA,
    CANCELADA;

    public boolean isEncerrado() {
        return this == CONCLUIDA || this == CANCELADA;
    }
}
