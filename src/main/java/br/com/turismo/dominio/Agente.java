package br.com.turismo.dominio;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Set;

import br.com.turismo.enums.Acao;
import br.com.turismo.enums.Perfil;

public class Agente extends Usuario {

    private static final Set<Acao> PERMISSOES = EnumSet.of(
            Acao.GERIR_DESTINOS,
            Acao.GERIR_PACOTES,
            Acao.GERIR_VIAGENS,
            Acao.GERIR_CUPONS,
            Acao.GERIR_COTACOES,
            Acao.CRIAR_RESERVA,
            Acao.CONSULTAR_RESERVAS,
            Acao.REGISTRAR_PAGAMENTO,
            Acao.CANCELAR_RESERVA,
            Acao.EMITIR_PASSAGENS,
            Acao.CONSULTAR_PROPRIAS_VIAGENS,
            Acao.VER_RELATORIOS);

    private String matricula;
    private double percentualComissao;
    private LocalDate dataAdmissao;
    private double limiteVenda;

    public Agente(int id, String nome, String email, String senha, boolean ativo,
                  String matricula, double percentualComissao, LocalDate dataAdmissao, double limiteVenda) {
        super(id, nome, email, senha, ativo, Perfil.AGENTE,
                "Agente - cadastra viagens, atende cotacoes e registra reservas", PERMISSOES);
        this.matricula = matricula;
        this.percentualComissao = percentualComissao;
        this.dataAdmissao = dataAdmissao;
        this.limiteVenda = limiteVenda;
    }

    public double comissaoDe(double valor) {
        return valor * percentualComissao / 100.0;
    }

    public boolean podeVender(double valor) {
        return valor <= limiteVenda;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public double getPercentualComissao() {
        return percentualComissao;
    }

    public void setPercentualComissao(double percentualComissao) {
        this.percentualComissao = percentualComissao;
    }

    public LocalDate getDataAdmissao() {
        return dataAdmissao;
    }

    public void setDataAdmissao(LocalDate dataAdmissao) {
        this.dataAdmissao = dataAdmissao;
    }

    public double getLimiteVenda() {
        return limiteVenda;
    }

    public void setLimiteVenda(double limiteVenda) {
        this.limiteVenda = limiteVenda;
    }
}
