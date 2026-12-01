package br.com.turismo.dominio;

import java.util.EnumSet;
import java.util.Set;

import br.com.turismo.enums.Acao;
import br.com.turismo.enums.Perfil;

public class Administrador extends Usuario {

    private static final Set<Acao> PERMISSOES = EnumSet.allOf(Acao.class);

    private String codigoInterno;
    private int nivelAcesso;

    public Administrador(int id, String nome, String email, String senha, boolean ativo,
                         String codigoInterno, int nivelAcesso) {
        super(id, nome, email, senha, ativo, Perfil.ADMINISTRADOR,
                "Administrador - acesso total, gerencia usuarios e aprova vendas acima da alcada",
                PERMISSOES);
        this.codigoInterno = codigoInterno;
        this.nivelAcesso = nivelAcesso;
    }

    public boolean podeAprovarVendaAcimaDe(double valor, double limiteDoAgente) {
        return valor > limiteDoAgente && nivelAcesso >= 2;
    }

    public boolean podeGerenciarUsuarios() {
        return nivelAcesso >= 2;
    }

    public String getCodigoInterno() {
        return codigoInterno;
    }

    public void setCodigoInterno(String codigoInterno) {
        this.codigoInterno = codigoInterno;
    }

    public int getNivelAcesso() {
        return nivelAcesso;
    }

    public void setNivelAcesso(int nivelAcesso) {
        this.nivelAcesso = nivelAcesso;
    }
}
