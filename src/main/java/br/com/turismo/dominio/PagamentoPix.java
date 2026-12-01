package br.com.turismo.dominio;

import java.time.LocalDateTime;

import br.com.turismo.enums.StatusPagamento;

public class PagamentoPix extends Pagamento {

    private String chave;
    private LocalDateTime geradoEm;
    private int validadeMinutos;

    public PagamentoPix(int id, double valor, String chave, LocalDateTime geradoEm, int validadeMinutos) {
        super(id, valor);
        this.chave = chave;
        this.geradoEm = geradoEm;
        this.validadeMinutos = validadeMinutos;
    }

    public boolean expirado(LocalDateTime agora) {
        return geradoEm.plusMinutes(validadeMinutos).isBefore(agora);
    }

    @Override
    public void processar() {
        LocalDateTime agora = LocalDateTime.now();
        if (valor <= 0) {
            recusar("Valor do Pix deve ser positivo");
        }
        if (expirado(agora)) {
            marcarExpirado("Pix expirado apos " + validadeMinutos + " minutos");
            throw new br.com.turismo.excecoes.PagamentoRecusadoException(
                    "Pix expirado apos " + validadeMinutos + " minutos");
        }
        this.status = StatusPagamento.APROVADO;
        this.dataPagamento = agora;
    }

    @Override
    public String forma() {
        return "PIX";
    }

    @Override
    public double taxa() {
        return 0;
    }

    @Override
    public String descricao() {
        return "Pix para a chave " + chave;
    }

    public String getChave() {
        return chave;
    }

    public LocalDateTime getGeradoEm() {
        return geradoEm;
    }

    public int getValidadeMinutos() {
        return validadeMinutos;
    }
}
