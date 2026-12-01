package br.com.turismo.dominio;

/**
 * Estrategia de calculo de reembolso. Nao possui estado: cada implementacao
 * representa uma politica diferente e pode ser trocada em tempo de execucao.
 */
public interface PoliticaCancelamento {

    double calcularReembolso(double valorTotal, int diasAtePartida);

    String descricao();

    String getNome();
}
