package br.com.turismo.dominio;

import java.time.LocalDate;
import java.time.LocalDateTime;

import br.com.turismo.enums.StatusCotacao;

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
        this.status = StatusCotacao.EM_ANALISE;
    }

    public void enviarAoCliente() {
        this.status = StatusCotacao.ENVIADA;
    }

    public void aprovar() {
        this.status = StatusCotacao.APROVADA;
    }

    public void recusar() {
        this.status = StatusCotacao.RECUSADA;
    }

    public void converter() {
        this.status = StatusCotacao.CONVERTIDA;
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

    public void setStatus(StatusCotacao status) {
        this.status = status;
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
