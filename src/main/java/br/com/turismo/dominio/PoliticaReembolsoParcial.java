package br.com.turismo.dominio;

public class PoliticaReembolsoParcial implements PoliticaCancelamento {

    @Override
    public double calcularReembolso(double valorTotal, int diasAtePartida) {
        if (diasAtePartida >= 30) {
            return valorTotal * 0.75;
        }
        if (diasAtePartida >= 15) {
            return valorTotal * 0.50;
        }
        return 0;
    }

    @Override
    public String descricao() {
        return "Reembolso de 75% com 30 dias ou mais, 50% entre 15 e 29 dias";
    }

    @Override
    public String getNome() {
        return "REEMBOLSO_PARCIAL";
    }
}
