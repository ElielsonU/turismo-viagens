package br.com.turismo.dominio;

import java.time.LocalDateTime;

public class TransacaoReserva {

    private final int id;
    private final String codigoReserva;
    private final String descricao;
    private final String estadoAnterior;
    private final String estadoAtual;
    private final LocalDateTime dataHora;
    private final String responsavel;

    public TransacaoReserva(int id, String codigoReserva, String descricao,
                            String estadoAnterior, String estadoAtual,
                            LocalDateTime dataHora, String responsavel) {
        this.id = id;
        this.codigoReserva = codigoReserva;
        this.descricao = descricao;
        this.estadoAnterior = estadoAnterior;
        this.estadoAtual = estadoAtual;
        this.dataHora = dataHora;
        this.responsavel = responsavel;
    }

    public int getId() {
        return id;
    }

    public String getCodigoReserva() {
        return codigoReserva;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getEstadoAnterior() {
        return estadoAnterior;
    }

    public String getEstadoAtual() {
        return estadoAtual;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public String getResponsavel() {
        return responsavel;
    }
}
