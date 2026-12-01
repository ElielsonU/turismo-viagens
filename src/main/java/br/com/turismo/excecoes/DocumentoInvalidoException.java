package br.com.turismo.excecoes;

public class DocumentoInvalidoException extends RegraNegocioException {

    private static final long serialVersionUID = 1L;

    public DocumentoInvalidoException(String mensagem) {
        super(mensagem);
    }
}
