package br.com.turismo.excecoes;

public class RegistroNaoEncontradoException extends RegraNegocioException {

    private static final long serialVersionUID = 1L;

    public RegistroNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
