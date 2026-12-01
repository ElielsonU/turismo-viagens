package br.com.turismo.dominio;

import java.time.LocalDateTime;

import br.com.turismo.enums.StatusPagamento;

public class PagamentoCartao extends Pagamento {

    private String bandeira;
    private String numeroMascarado;
    private int parcelas;
    private double jurosPorParcela;

    public PagamentoCartao(int id, double valor, String bandeira, String numeroMascarado,
                           int parcelas, double jurosPorParcela) {
        super(id, valor);
        this.bandeira = bandeira;
        this.numeroMascarado = numeroMascarado;
        this.parcelas = parcelas;
        this.jurosPorParcela = jurosPorParcela;
    }

    @Override
    public void processar() {
        if (valor <= 0) {
            recusar("Valor do cartao deve ser positivo");
        }
        if (parcelas < 1 || parcelas > 12) {
            recusar("Numero de parcelas invalido: " + parcelas);
        }
        if (parcelas > 6 && valor > 5000) {
            recusar("Operacao acima de 5000 nao permite mais de 6 parcelas");
        }
        this.status = StatusPagamento.APROVADO;
        this.dataPagamento = LocalDateTime.now();
    }

    @Override
    public String forma() {
        return "CARTAO";
    }

    @Override
    public double taxa() {
        return jurosPorParcela * Math.max(0, parcelas - 1);
    }

    @Override
    public String descricao() {
        return "Cartao " + bandeira + " " + numeroMascarado + " em " + parcelas + "x";
    }

    public String getBandeira() {
        return bandeira;
    }

    public String getNumeroMascarado() {
        return numeroMascarado;
    }

    public int getParcelas() {
        return parcelas;
    }

    public void setParcelas(int parcelas) {
        this.parcelas = parcelas;
    }

    public double getJurosPorParcela() {
        return jurosPorParcela;
    }
}
