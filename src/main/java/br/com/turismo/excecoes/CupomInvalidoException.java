package br.com.turismo.excecoes;

public class CupomInvalidoException extends RegraNegocioException {

    private static final long serialVersionUID = 1L;

    public CupomInvalidoException(String mensagem) {
        super(mensagem);
    }
}
