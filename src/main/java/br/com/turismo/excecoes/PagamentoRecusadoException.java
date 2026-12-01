package br.com.turismo.excecoes;

public class PagamentoRecusadoException extends RegraNegocioException {

    private static final long serialVersionUID = 1L;

    public PagamentoRecusadoException(String mensagem) {
        super(mensagem);
    }
}
