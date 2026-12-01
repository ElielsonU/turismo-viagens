package br.com.turismo.console;

public class FimDeEntradaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public FimDeEntradaException() {
        super("Entrada do usuario encerrada");
    }
}
