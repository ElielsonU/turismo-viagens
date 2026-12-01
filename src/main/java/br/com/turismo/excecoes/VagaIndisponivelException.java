package br.com.turismo.excecoes;

public class VagaIndisponivelException extends RegraNegocioException {

    private static final long serialVersionUID = 1L;

    private final int vagasSolicitadas;
    private final int vagasDisponiveis;

    public VagaIndisponivelException(int solicitadas, int disponiveis) {
        super("Vaga insuficiente: solicitadas=" + solicitadas + ", disponiveis=" + disponiveis);
        this.vagasSolicitadas = solicitadas;
        this.vagasDisponiveis = disponiveis;
    }

    public int getVagasSolicitadas() {
        return vagasSolicitadas;
    }

    public int getVagasDisponiveis() {
        return vagasDisponiveis;
    }
}
