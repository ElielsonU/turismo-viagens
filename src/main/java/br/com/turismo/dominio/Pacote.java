package br.com.turismo.dominio;

import java.util.ArrayList;
import java.util.List;

public class Pacote {

    private final int id;
    private String nome;
    private String descricao;
    private double precoBase;
    private int dias;
    private boolean seguroViagem;
    private List<Voo> voos = new ArrayList<>();
    private List<Hospedagem> hospedagens = new ArrayList<>();
    private List<Atividade> atividades = new ArrayList<>();

    public Pacote(int id, String nome, String descricao, double precoBase, int dias, boolean seguroViagem) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.precoBase = precoBase;
        this.dias = dias;
        this.seguroViagem = seguroViagem;
    }

    public void adicionar(Voo voo) {
        this.voos.add(voo);
    }

    public void adicionar(Hospedagem hospedagem) {
        this.hospedagens.add(hospedagem);
    }

    public void adicionar(Atividade atividade) {
        this.atividades.add(atividade);
    }

    public double custoComponentes() {
        double total = 0;
        for (Voo voo : voos) {
            total += voo.getPreco();
        }
        for (Hospedagem hospedagem : hospedagens) {
            total += hospedagem.custoTotal(dias);
        }
        for (Atividade atividade : atividades) {
            total += atividade.custoPorPessoa();
        }
        return total;
    }

    public double margem() {
        return precoBase - custoComponentes();
    }

    public boolean temVoo() {
        return !voos.isEmpty();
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

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public double getPrecoBase() {
        return precoBase;
    }

    public void setPrecoBase(double precoBase) {
        this.precoBase = precoBase;
    }

    public int getDias() {
        return dias;
    }

    public void setDias(int dias) {
        this.dias = dias;
    }

    public boolean isSeguroViagem() {
        return seguroViagem;
    }

    public void setSeguroViagem(boolean seguroViagem) {
        this.seguroViagem = seguroViagem;
    }

    public List<Voo> getVoos() {
        return voos;
    }

    public List<Hospedagem> getHospedagens() {
        return hospedagens;
    }

    public List<Atividade> getAtividades() {
        return atividades;
    }
}
