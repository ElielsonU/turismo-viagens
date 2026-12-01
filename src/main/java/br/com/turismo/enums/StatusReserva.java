package br.com.turismo.enums;

public enum StatusReserva {
    PENDENTE_PAGAMENTO,
    PAGA,
    CANCELADA,
    REEMBOLSADA,
    EXPIRADA;

    public boolean isEncerrada() {
        return this == CANCELADA || this == REEMBOLSADA || this == EXPIRADA;
    }
}
