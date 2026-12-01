package br.com.turismo.dominio;

public class PoliticaReembolsoIntegral implements PoliticaCancelamento {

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

    @Override
    public String getNome() {
        return "REEMBOLSO_INTEGRAL";
    }
}
