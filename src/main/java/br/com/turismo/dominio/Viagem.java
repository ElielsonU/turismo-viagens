package br.com.turismo.dominio;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import br.com.turismo.enums.EstadoViagem;
import br.com.turismo.excecoes.TransicaoEstadoInvalidaException;
import br.com.turismo.excecoes.VagaIndisponivelException;

public class Viagem {

    private final String codigo;
    private String titulo;
    private Destino destino;
    private Pacote pacote;
    private LocalDate dataPartida;
    private LocalDate dataRetorno;
    private double precoBase;
    private int capacidade;
    private int vagasOcupadas;
    private EstadoViagem estado;
    private Integer agenteResponsavelId;
    private String observacoes;

    public Viagem(String codigo, String titulo, Destino destino, Pacote pacote,
                  LocalDate dataPartida, LocalDate dataRetorno, double precoBase,
                  int capacidade, EstadoViagem estado, Integer agenteResponsavelId, String observacoes) {
        this.codigo = codigo;
        this.titulo = titulo;
        this.destino = destino;
        this.pacote = pacote;
        this.dataPartida = dataPartida;
        this.dataRetorno = dataRetorno;
        this.precoBase = precoBase;
        this.capacidade = capacidade;
        this.vagasOcupadas = 0;
        this.estado = estado;
        this.agenteResponsavelId = agenteResponsavelId;
        this.observacoes = observacoes;
    }

    public void abrir() {
        transicionarPara(EstadoViagem.ABERTA);
    }

    public void disponibilizarVendas() {
        transicionarPara(EstadoViagem.EM_VENDAS);
    }

    public void confirmar() {
        transicionarPara(EstadoViagem.CONFIRMADA);
    }

    public void iniciar() {
        transicionarPara(EstadoViagem.EM_ANDAMENTO);
    }

    public void concluir() {
        transicionarPara(EstadoViagem.CONCLUIDA);
    }

    public void cancelar() {
        transicionarPara(EstadoViagem.CANCELADA);
    }

    public void transicionarPara(EstadoViagem novoEstado) {
        if (!podeTransicionarPara(novoEstado)) {
            throw new TransicaoEstadoInvalidaException(
                    "Transicao invalida de " + estado + " para " + novoEstado + " na viagem " + codigo);
        }
        this.estado = novoEstado;
    }

    public boolean podeTransicionarPara(EstadoViagem novoEstado) {
        switch (estado) {
            case RASCUNHO:
                return novoEstado == EstadoViagem.ABERTA || novoEstado == EstadoViagem.CANCELADA;
            case ABERTA:
            case EM_VENDAS:
            case CONFIRMADA:
                return novoEstado == EstadoViagem.CANCELADA
                        || (estado == EstadoViagem.ABERTA && novoEstado == EstadoViagem.EM_VENDAS)
                        || (estado == EstadoViagem.EM_VENDAS && novoEstado == EstadoViagem.CONFIRMADA)
                        || (estado == EstadoViagem.CONFIRMADA && novoEstado == EstadoViagem.EM_ANDAMENTO);
            case EM_ANDAMENTO:
                return novoEstado == EstadoViagem.CONCLUIDA;
            default:
                return false;
        }
    }

    public boolean estaVendendo() {
        return estado == EstadoViagem.EM_VENDAS;
    }

    public int vagasDisponiveis() {
        return Math.max(0, capacidade - vagasOcupadas);
    }

    public synchronized void reservarVaga(int quantidade) {
        if (quantidade <= 0) {
            throw new VagaIndisponivelException(quantidade, vagasDisponiveis());
        }
        if (quantidade > vagasDisponiveis()) {
            throw new VagaIndisponivelException(quantidade, vagasDisponiveis());
        }
        this.vagasOcupadas += quantidade;
    }

    public synchronized void liberarVaga(int quantidade) {
        this.vagasOcupadas = Math.max(0, vagasOcupadas - quantidade);
    }

    public double calcularPreco(int quantidade, CupomDesconto cupom) {
        double subtotal = precoBase * quantidade;
        if (cupom == null) {
            return subtotal;
        }
        return subtotal - cupom.calcularDesconto(subtotal);
    }

    public int diasAtePartida(LocalDate referencia) {
        return (int) ChronoUnit.DAYS.between(referencia, dataPartida);
    }

    public void reagendar(LocalDate novaPartida, LocalDate novoRetorno) {
        if (estado != EstadoViagem.ABERTA && estado != EstadoViagem.EM_VENDAS) {
            throw new TransicaoEstadoInvalidaException(
                    "Somente viagens abertas ou em vendas podem ser reagendadas: " + codigo);
        }
        this.dataPartida = novaPartida;
        this.dataRetorno = novoRetorno;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public Destino getDestino() {
        return destino;
    }

    public void setDestino(Destino destino) {
        this.destino = destino;
    }

    public Pacote getPacote() {
        return pacote;
    }

    public void setPacote(Pacote pacote) {
        this.pacote = pacote;
    }

    public LocalDate getDataPartida() {
        return dataPartida;
    }

    public LocalDate getDataRetorno() {
        return dataRetorno;
    }

    public void setDataPartida(LocalDate dataPartida) {
        this.dataPartida = dataPartida;
    }

    public void setDataRetorno(LocalDate dataRetorno) {
        this.dataRetorno = dataRetorno;
    }

    public double getPrecoBase() {
        return precoBase;
    }

    public void setPrecoBase(double precoBase) {
        this.precoBase = precoBase;
    }

    public int getCapacidade() {
        return capacidade;
    }

    public void setCapacidade(int capacidade) {
        this.capacidade = capacidade;
    }

    public int getVagasOcupadas() {
        return vagasOcupadas;
    }

    public void setVagasOcupadas(int vagasOcupadas) {
        this.vagasOcupadas = vagasOcupadas;
    }

    public EstadoViagem getEstado() {
        return estado;
    }

    public void setEstado(EstadoViagem estado) {
        this.estado = estado;
    }

    public Integer getAgenteResponsavelId() {
        return agenteResponsavelId;
    }

    public void setAgenteResponsavelId(Integer agenteResponsavelId) {
        this.agenteResponsavelId = agenteResponsavelId;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }
}
