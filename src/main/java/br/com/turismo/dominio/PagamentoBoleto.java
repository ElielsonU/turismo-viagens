package br.com.turismo.dominio;

import java.time.LocalDate;
import java.time.LocalDateTime;

import br.com.turismo.enums.StatusPagamento;

public class PagamentoBoleto extends Pagamento {

    private String linhaDigitavel;
    private LocalDate vencimento;
    private double jurosDiario;

    public PagamentoBoleto(int id, double valor, String linhaDigitavel,
                           LocalDate vencimento, double jurosDiario) {
        super(id, valor);
        this.linhaDigitavel = linhaDigitavel;
        this.vencimento = vencimento;
        this.jurosDiario = jurosDiario;
    }

    public boolean vencido(LocalDate hoje) {
        return hoje.isAfter(vencimento);
    }

    @Override
    public void processar() {
        LocalDate hoje = LocalDate.now();
        if (valor <= 0) {
            recusar("Valor do boleto deve ser positivo");
        }
        if (vencido(hoje)) {
            marcarExpirado("Boleto vencido em " + vencimento);
            throw new br.com.turismo.excecoes.PagamentoRecusadoException("Boleto vencido em " + vencimento);
        }
        this.status = StatusPagamento.APROVADO;
        this.dataPagamento = LocalDateTime.now();
    }

    @Override
    public String forma() {
        return "BOLETO";
    }

    @Override
    public double taxa() {
        return 0;
    }

    @Override
    public String descricao() {
        return "Boleto " + linhaDigitavel + " vencendo em " + vencimento;
    }

    public String getLinhaDigitavel() {
        return linhaDigitavel;
    }

    public LocalDate getVencimento() {
        return vencimento;
    }

    public double getJurosDiario() {
        return jurosDiario;
    }
}
