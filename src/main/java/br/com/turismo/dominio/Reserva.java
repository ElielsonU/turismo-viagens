package br.com.turismo.dominio;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import br.com.turismo.enums.StatusReserva;
import br.com.turismo.excecoes.TransicaoEstadoInvalidaException;

public class Reserva {

    private final String codigo;
    private Cliente cliente;
    private Viagem viagem;
    private final List<Passageiro> passageiros = new ArrayList<>();
    private int quantidade;
    private double valorUnitario;
    private double valorTotal;
    private double desconto;
    private StatusReserva status;
    private Pagamento pagamento;
    private CupomDesconto cupom;
    private LocalDateTime dataCriacao;
    private LocalDateTime dataLimitePagamento;
    private final List<TransacaoReserva> transacoes = new ArrayList<>();

    public Reserva(String codigo, Cliente cliente, Viagem viagem, int quantidade,
                   double valorUnitario, double valorTotal, double desconto,
                   StatusReserva status, LocalDateTime dataCriacao, LocalDateTime dataLimitePagamento) {
        this.codigo = codigo;
        this.cliente = cliente;
        this.viagem = viagem;
        this.quantidade = quantidade;
        this.valorUnitario = valorUnitario;
        this.valorTotal = valorTotal;
        this.desconto = desconto;
        this.status = status;
        this.dataCriacao = dataCriacao;
        this.dataLimitePagamento = dataLimitePagamento;
    }

    public void adicionarPassageiro(Passageiro passageiro) {
        this.passageiros.add(passageiro);
    }

    public void registrarTransacao(String descricao, String responsavel) {
        registrarTransacao(descricao, responsavel, status, status);
    }

    public void registrarTransacao(String descricao, String responsavel,
                                   StatusReserva estadoAnterior, StatusReserva estadoAtual) {
        this.transacoes.add(new TransacaoReserva(transacoes.size() + 1, codigo, descricao,
                estadoAnterior == null ? "" : estadoAnterior.name(),
                estadoAtual == null ? "" : estadoAtual.name(),
                LocalDateTime.now(), responsavel));
    }

    public void pagar() {
        transicionarPara(StatusReserva.PAGA);
    }

    public void cancelar() {
        transicionarPara(StatusReserva.CANCELADA);
    }

    public void reembolsar() {
        transicionarPara(StatusReserva.REEMBOLSADA);
    }

    public void expirar() {
        transicionarPara(StatusReserva.EXPIRADA);
    }

    public void transicionarPara(StatusReserva novoStatus) {
        if (!podeTransicionarPara(novoStatus)) {
            throw new TransicaoEstadoInvalidaException(
                    "Transicao invalida de " + status + " para " + novoStatus + " na reserva " + codigo);
        }
        this.status = novoStatus;
    }

    public boolean podeTransicionarPara(StatusReserva novoStatus) {
        switch (status) {
            case PENDENTE_PAGAMENTO:
                return novoStatus == StatusReserva.PAGA
                        || novoStatus == StatusReserva.CANCELADA
                        || novoStatus == StatusReserva.EXPIRADA;
            case PAGA:
                return novoStatus == StatusReserva.CANCELADA
                        || novoStatus == StatusReserva.REEMBOLSADA;
            default:
                return false;
        }
    }

    public boolean expirada(LocalDateTime agora) {
        return status == StatusReserva.PENDENTE_PAGAMENTO
                && dataLimitePagamento != null
                && agora.isAfter(dataLimitePagamento);
    }

    public void registrarPagamento(Pagamento pagamento) {
        this.pagamento = pagamento;
    }

    public double valorReembolso(PoliticaCancelamento politica, LocalDate referencia) {
        if (status != StatusReserva.PAGA) {
            return 0;
        }
        int dias = viagem.diasAtePartida(referencia);
        return politica.calcularReembolso(valorTotal, dias);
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

    public Viagem getViagem() {
        return viagem;
    }

    public void setViagem(Viagem viagem) {
        this.viagem = viagem;
    }

    public List<Passageiro> getPassageiros() {
        return passageiros;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public double getValorUnitario() {
        return valorUnitario;
    }

    public void setValorUnitario(double valorUnitario) {
        this.valorUnitario = valorUnitario;
    }

    public double getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(double valorTotal) {
        this.valorTotal = valorTotal;
    }

    public double getDesconto() {
        return desconto;
    }

    public void setDesconto(double desconto) {
        this.desconto = desconto;
    }

    public StatusReserva getStatus() {
        return status;
    }

    public Pagamento getPagamento() {
        return pagamento;
    }

    public CupomDesconto getCupom() {
        return cupom;
    }

    public void setCupom(CupomDesconto cupom) {
        this.cupom = cupom;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public LocalDateTime getDataLimitePagamento() {
        return dataLimitePagamento;
    }

    public void setDataLimitePagamento(LocalDateTime dataLimitePagamento) {
        this.dataLimitePagamento = dataLimitePagamento;
    }

    public List<TransacaoReserva> getTransacoes() {
        return transacoes;
    }
}
