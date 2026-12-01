package br.com.turismo.dominio;

import java.time.LocalTime;

public class Atividade {

    private final int id;
    private int pacoteId;
    private String nome;
    private String descricao;
    private int dia;
    private LocalTime horario;
    private int duracaoHoras;
    private String local;
    private double preco;

    public Atividade(int id, String nome, String descricao, int dia, LocalTime horario,
                     int duracaoHoras, String local, double preco) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.dia = dia;
        this.horario = horario;
        this.duracaoHoras = duracaoHoras;
        this.local = local;
        this.preco = preco;
    }

    public double custoPorPessoa() {
        return preco;
    }

    public LocalTime termino() {
        return horario == null ? null : horario.plusHours(duracaoHoras);
    }

    public int getId() {
        return id;
    }

    public int getPacoteId() {
        return pacoteId;
    }

    public void setPacoteId(int pacoteId) {
        this.pacoteId = pacoteId;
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

    public int getDia() {
        return dia;
    }

    public void setDia(int dia) {
        this.dia = dia;
    }

    public LocalTime getHorario() {
        return horario;
    }

    public void setHorario(LocalTime horario) {
        this.horario = horario;
    }

    public int getDuracaoHoras() {
        return duracaoHoras;
    }

    public void setDuracaoHoras(int duracaoHoras) {
        this.duracaoHoras = duracaoHoras;
    }

    public String getLocal() {
        return local;
    }

    public void setLocal(String local) {
        this.local = local;
    }

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) {
        this.preco = preco;
    }
}
