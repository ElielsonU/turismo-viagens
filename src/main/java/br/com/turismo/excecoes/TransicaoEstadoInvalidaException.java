package br.com.turismo.excecoes;

public class TransicaoEstadoInvalidaException extends RegraNegocioException {

    private static final long serialVersionUID = 1L;

    public TransicaoEstadoInvalidaException(String mensagem) {
        super(mensagem);
    }
}
