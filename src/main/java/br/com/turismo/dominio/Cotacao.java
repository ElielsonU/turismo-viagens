package br.com.turismo.dominio;

import java.time.LocalDate;
import java.time.LocalDateTime;

import br.com.turismo.enums.StatusCotacao;
import br.com.turismo.excecoes.TransicaoEstadoInvalidaException;

public class Cotacao {

    private final String codigo;
    private Cliente cliente;
    private Destino destino;
    private LocalDate dataPartida;
    private LocalDate dataRetorno;
    private int pessoas;
    private double orcamentoMaximo;
    private double valorEstimado;
    private StatusCotacao status;
    private LocalDate validade;
    private String observacoes;

    public Cotacao(String codigo, Cliente cliente, Destino destino, LocalDate dataPartida,
                   LocalDate dataRetorno, int pessoas, double orcamentoMaximo, double valorEstimado,
                   StatusCotacao status, LocalDate validade, String observacoes) {
        this.codigo = codigo;
        this.cliente = cliente;
        this.destino = destino;
        this.dataPartida = dataPartida;
        this.dataRetorno = dataRetorno;
        this.pessoas = pessoas;
        this.orcamentoMaximo = orcamentoMaximo;
        this.valorEstimado = valorEstimado;
        this.status = status;
        this.validade = validade;
        this.observacoes = observacoes;
    }

    public void iniciarAnalise() {
        transicionarPara(StatusCotacao.EM_ANALISE);
    }

    public void enviarAoCliente() {
        transicionarPara(StatusCotacao.ENVIADA);
    }

    public void aprovar() {
        transicionarPara(StatusCotacao.APROVADA);
    }

    public void recusar() {
        transicionarPara(StatusCotacao.RECUSADA);
    }

    public void converter() {
        transicionarPara(StatusCotacao.CONVERTIDA);
    }

    public void transicionarPara(StatusCotacao novoStatus) {
        if (!podeTransicionarPara(novoStatus)) {
            throw new TransicaoEstadoInvalidaException(
                    "Transicao invalida de " + status + " para " + novoStatus + " na cotacao " + codigo);
        }
        this.status = novoStatus;
    }

    public boolean podeTransicionarPara(StatusCotacao novoStatus) {
        if (novoStatus == null) {
            return false;
        }
        switch (status) {
            case SOLICITADA:
                return novoStatus == StatusCotacao.EM_ANALISE
                        || novoStatus == StatusCotacao.RECUSADA;
            case EM_ANALISE:
                return novoStatus == StatusCotacao.ENVIADA
                        || novoStatus == StatusCotacao.RECUSADA;
            case ENVIADA:
                return novoStatus == StatusCotacao.APROVADA
                        || novoStatus == StatusCotacao.RECUSADA;
            case APROVADA:
                return novoStatus == StatusCotacao.CONVERTIDA;
            default:
                return false;
        }
    }

    public boolean dentroDoOrcamento() {
        return valorEstimado <= orcamentoMaximo;
    }

    public boolean vencida(LocalDate hoje) {
        return validade != null && hoje.isAfter(validade);
    }

    public int diasAtePartida(LocalDate referencia) {
        return (int) java.time.temporal.ChronoUnit.DAYS.between(referencia, dataPartida);
    }

    public LocalDateTime criadoEm() {
        return LocalDateTime.now();
    }

    public String getCodigo() {
        return codigo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Destino getDestino() {
        return destino;
    }

    public void setDestino(Destino destino) {
        this.destino = destino;
    }

    public LocalDate getDataPartida() {
        return dataPartida;
    }

    public void setDataPartida(LocalDate dataPartida) {
        this.dataPartida = dataPartida;
    }

    public LocalDate getDataRetorno() {
        return dataRetorno;
    }

    public void setDataRetorno(LocalDate dataRetorno) {
        this.dataRetorno = dataRetorno;
    }

    public int getPessoas() {
        return pessoas;
    }

    public void setPessoas(int pessoas) {
        this.pessoas = pessoas;
    }

    public double getOrcamentoMaximo() {
        return orcamentoMaximo;
    }

    public void setOrcamentoMaximo(double orcamentoMaximo) {
        this.orcamentoMaximo = orcamentoMaximo;
    }

    public double getValorEstimado() {
        return valorEstimado;
    }

    public void setValorEstimado(double valorEstimado) {
        this.valorEstimado = valorEstimado;
    }

    public StatusCotacao getStatus() {
        return status;
    }

    public LocalDate getValidade() {
        return validade;
    }

    public void setValidade(LocalDate validade) {
        this.validade = validade;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }
}
