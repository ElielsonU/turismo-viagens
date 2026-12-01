package br.com.turismo.excecoes;

public class OperacaoNaoPermitidaException extends RegraNegocioException {

    private static final long serialVersionUID = 1L;

    public OperacaoNaoPermitidaException(String mensagem) {
        super(mensagem);
    }
}
