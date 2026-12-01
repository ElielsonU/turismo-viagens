package br.com.turismo.dominio;

public class PoliticaSemReembolso implements PoliticaCancelamento {

    @Override
    public double calcularReembolso(double valorTotal, int diasAtePartida) {
        return 0;
    }

    @Override
    public String descricao() {
        return "Sem reembolso em dinheiro; o valor fica como credito para proxima viagem";
    }

    @Override
    public String getNome() {
        return "SEM_REEMBOLSO";
    }
}
