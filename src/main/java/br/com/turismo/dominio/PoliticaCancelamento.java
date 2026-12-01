package br.com.turismo.dominio;

public abstract class PoliticaCancelamento {

    private final String nome;

    protected PoliticaCancelamento(String nome) {
        this.nome = nome;
    }

    public abstract double calcularReembolso(double valorTotal, int diasAtePartida);

    public abstract String descricao();

    public String getNome() {
        return nome;
    }
}
