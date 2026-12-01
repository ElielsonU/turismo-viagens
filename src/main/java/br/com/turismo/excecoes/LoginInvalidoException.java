package br.com.turismo.excecoes;

public class LoginInvalidoException extends RegraNegocioException {

    private static final long serialVersionUID = 1L;

    public LoginInvalidoException(String mensagem) {
        super(mensagem);
    }
}
