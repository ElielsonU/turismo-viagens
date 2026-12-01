package br.com.turismo.dominio;

import java.time.Duration;
import java.time.LocalDateTime;

public class Voo {

    private final int id;
    private int pacoteId;
    private String companhia;
    private String numeroVoo;
    private String origem;
    private String destinoAeroporto;
    private LocalDateTime saida;
    private LocalDateTime chegada;
    private String classe;
    private double preco;

    public Voo(int id, String companhia, String numeroVoo, String origem, String destinoAeroporto,
               LocalDateTime saida, LocalDateTime chegada, String classe, double preco) {
        this.id = id;
        this.companhia = companhia;
        this.numeroVoo = numeroVoo;
        this.origem = origem;
        this.destinoAeroporto = destinoAeroporto;
        this.saida = saida;
        this.chegada = chegada;
        this.classe = classe;
        this.preco = preco;
    }

    public long duracaoMinutos() {
        return Duration.between(saida, chegada).toMinutes();
    }

    public boolean chegaAntesDe(LocalDateTime momento) {
        return chegada.isBefore(momento);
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

    public String getCompanhia() {
        return companhia;
    }

    public void setCompanhia(String companhia) {
        this.companhia = companhia;
    }

    public String getNumeroVoo() {
        return numeroVoo;
    }

    public void setNumeroVoo(String numeroVoo) {
        this.numeroVoo = numeroVoo;
    }

    public String getOrigem() {
        return origem;
    }

    public void setOrigem(String origem) {
        this.origem = origem;
    }

    public String getDestinoAeroporto() {
        return destinoAeroporto;
    }

    public void setDestinoAeroporto(String destinoAeroporto) {
        this.destinoAeroporto = destinoAeroporto;
    }

    public LocalDateTime getSaida() {
        return saida;
    }

    public void setSaida(LocalDateTime saida) {
        this.saida = saida;
    }

    public LocalDateTime getChegada() {
        return chegada;
    }

    public void setChegada(LocalDateTime chegada) {
        this.chegada = chegada;
    }

    public String getClasse() {
        return classe;
    }

    public void setClasse(String classe) {
        this.classe = classe;
    }

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) {
        this.preco = preco;
    }
}
