package br.com.turismo.repositorios;

import java.util.List;

/**
 * Contrato de persistencia usado pela aplicacao. A implementacao padrao e o
 * {@link RepositorioCSV}, mas servicos e testes podem depender apenas desta
 * interface.
 */
public interface Repositorio<T> {

    void carregar();

    void salvar();

    List<T> todos();

    void adicionar(T registro);

    void remover(T registro);

    void limpar();

    int quantidade();
}
