package br.com.turismo.dominio;

public class PoliticaReembolsoIntegral extends PoliticaCancelamento {

    public PoliticaReembolsoIntegral() {
        super("REEMBOLSO_INTEGRAL");
    }

    @Override
    public double calcularReembolso(double valorTotal, int diasAtePartida) {
        if (diasAtePartida >= 30) {
            return valorTotal;
        }
        return 0;
    }

    @Override
    public String descricao() {
        return "Reembolso integral para cancelamento com 30 dias ou mais de antecedencia";
    }
}
