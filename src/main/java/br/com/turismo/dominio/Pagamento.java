package br.com.turismo.dominio;

import java.time.LocalDateTime;

import br.com.turismo.enums.StatusPagamento;
import br.com.turismo.excecoes.PagamentoRecusadoException;

public abstract class Pagamento {

    protected final int id;
    protected double valor;
    protected StatusPagamento status;
    protected LocalDateTime dataPagamento;
    protected String observacao;

    protected Pagamento(int id, double valor) {
        this.id = id;
        this.valor = valor;
        this.status = StatusPagamento.PENDENTE;
        this.observacao = "";
    }

    public abstract void processar();

    public abstract String forma();

    public abstract double taxa();

    public abstract String descricao();

    public boolean aprovado() {
        return status == StatusPagamento.APROVADO;
    }

    public void recusar(String motivo) {
        this.status = StatusPagamento.RECUSADO;
        this.observacao = motivo;
        throw new PagamentoRecusadoException(motivo);
    }

    public void marcarExpirado(String motivo) {
        this.status = StatusPagamento.EXPIRADO;
        this.observacao = motivo;
    }

    public void reembolsar() {
        if (status != StatusPagamento.APROVADO) {
            throw new PagamentoRecusadoException("Somente pagamento aprovado pode ser reembolsado");
        }
        this.status = StatusPagamento.REEMBOLSADO;
    }

    public int getId() {
        return id;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    public StatusPagamento getStatus() {
        return status;
    }

    public void setStatus(StatusPagamento status) {
        this.status = status;
    }

    public LocalDateTime getDataPagamento() {
        return dataPagamento;
    }

    public void setDataPagamento(LocalDateTime dataPagamento) {
        this.dataPagamento = dataPagamento;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }
}
