package br.com.turismo.dominio;

import java.util.Collections;
import java.util.Set;

import br.com.turismo.enums.Acao;
import br.com.turismo.enums.Perfil;
import br.com.turismo.excecoes.LoginInvalidoException;
import br.com.turismo.util.HashUtil;

public abstract class Usuario {

    protected final int id;
    protected String nome;
    protected String email;
    protected String senha;
    protected boolean ativo;
    private final Perfil perfil;
    private final String descricaoPerfil;
    private final Set<Acao> permissoes;

    protected Usuario(int id, String nome, String email, String senha, boolean ativo,
                      Perfil perfil, String descricaoPerfil, Set<Acao> permissoes) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.ativo = ativo;
        this.perfil = perfil;
        this.descricaoPerfil = descricaoPerfil;
        this.permissoes = Collections.unmodifiableSet(permissoes);
    }

    public void autenticar(String senhaInformada) {
        if (!ativo) {
            throw new LoginInvalidoException("Usuario inativo: " + nome);
        }
        if (!HashUtil.validar(senhaInformada, this.senha)) {
            throw new LoginInvalidoException("Senha incorreta para " + email);
        }
    }

    public final boolean podeExecutar(Acao acao) {
        return acao != null && permissoes.contains(acao);
    }

    public final Set<Acao> permissoes() {
        return permissoes;
    }

    public void alterarSenha(String novaSenha) {
        this.senha = HashUtil.gerarHash(novaSenha);
    }

    public void ativar() {
        this.ativo = true;
    }

    public void desativar() {
        this.ativo = false;
    }

    public Perfil perfil() {
        return perfil;
    }

    public String descricaoPerfil() {
        return descricaoPerfil;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    @Override
    public String toString() {
        return nome + " <" + email + ">";
    }
}
