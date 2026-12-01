package br.com.turismo.dominio;

import java.time.LocalDateTime;

import br.com.turismo.enums.StatusPagamento;

public class PagamentoDinheiro extends Pagamento {

    private double valorRecebido;
    private int parcelas;

    public PagamentoDinheiro(int id, double valor, double valorRecebido, int parcelas) {
        super(id, valor);
        this.valorRecebido = valorRecebido;
        this.parcelas = parcelas;
    }

    public double troco() {
        return Math.max(0, valorRecebido - valor);
    }

    @Override
    public void processar() {
        if (valor <= 0) {
            recusar("Valor em dinheiro deve ser positivo");
        }
        if (parcelas < 1 || parcelas > 3) {
            recusar("Dinheiro permite no maximo 3 parcelas");
        }
        if (valorRecebido < valor && parcelas == 1) {
            recusar("Valor recebido insuficiente: " + valorRecebido + " para um total de " + valor);
        }
        this.status = StatusPagamento.APROVADO;
        this.dataPagamento = LocalDateTime.now();
    }

    @Override
    public String forma() {
        return "DINHEIRO";
    }

    @Override
    public double taxa() {
        return 0;
    }

    @Override
    public String descricao() {
        return "Dinheiro em " + parcelas + " parcela(s), troco de R$ " + String.format("%.2f", troco());
    }

    public double getValorRecebido() {
        return valorRecebido;
    }

    public void setValorRecebido(double valorRecebido) {
        this.valorRecebido = valorRecebido;
    }

    public int getParcelas() {
        return parcelas;
    }

    public void setParcelas(int parcelas) {
        this.parcelas = parcelas;
    }
}
