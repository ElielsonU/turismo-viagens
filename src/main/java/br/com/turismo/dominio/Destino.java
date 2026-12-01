package br.com.turismo.dominio;

import java.util.ArrayList;
import java.util.List;

import br.com.turismo.enums.TipoDocumento;

public class Destino {

    private final int id;
    private String nome;
    private String pais;
    private String estado;
    private boolean internacional;
    private boolean exigirVisto;
    private boolean alertaSeguranca;
    private String descricao;

    public Destino(int id, String nome, String pais, String estado, boolean internacional,
                   boolean exigirVisto, boolean alertaSeguranca, String descricao) {
        this.id = id;
        this.nome = nome;
        this.pais = pais;
        this.estado = estado;
        this.internacional = internacional;
        this.exigirVisto = exigirVisto;
        this.alertaSeguranca = alertaSeguranca;
        this.descricao = descricao;
    }

    public List<TipoDocumento> documentosExigidos() {
        List<TipoDocumento> exigidos = new ArrayList<>();
        if (internacional) {
            exigidos.add(TipoDocumento.PASSAPORTE);
        } else {
            exigidos.add(TipoDocumento.CPF);
            exigidos.add(TipoDocumento.RG);
        }
        return exigidos;
    }

    public boolean aceitaDocumento(TipoDocumento tipo) {
        return documentosExigidos().contains(tipo);
    }

    public String rotulo() {
        return nome + " - " + (estado == null || estado.isEmpty() ? pais : estado + "/" + pais);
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

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public boolean isInternacional() {
        return internacional;
    }

    public void setInternacional(boolean internacional) {
        this.internacional = internacional;
    }

    public boolean isExigirVisto() {
        return exigirVisto;
    }

    public void setExigirVisto(boolean exigirVisto) {
        this.exigirVisto = exigirVisto;
    }

    public boolean isAlertaSeguranca() {
        return alertaSeguranca;
    }

    public void setAlertaSeguranca(boolean alertaSeguranca) {
        this.alertaSeguranca = alertaSeguranca;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
}
