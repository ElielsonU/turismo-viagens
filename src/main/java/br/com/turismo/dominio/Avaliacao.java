package br.com.turismo.dominio;

import java.time.LocalDate;

import br.com.turismo.excecoes.RegraNegocioException;

public class Avaliacao {

    private final int id;
    private Cliente cliente;
    private Viagem viagem;
    private int nota;
    private String comentario;
    private LocalDate data;

    public Avaliacao(int id, Cliente cliente, Viagem viagem, int nota, String comentario, LocalDate data) {
        this.id = id;
        this.cliente = cliente;
        this.viagem = viagem;
        this.nota = nota;
        this.comentario = comentario;
        this.data = data;
    }

    public void validar() {
        if (nota < 1 || nota > 5) {
            throw new RegraNegocioException("A nota deve estar entre 1 e 5: informada " + nota);
        }
        if (comentario == null || comentario.isBlank()) {
            throw new RegraNegocioException("A avaliacao exige comentario");
        }
    }

    public int getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Viagem getViagem() {
        return viagem;
    }

    public void setViagem(Viagem viagem) {
        this.viagem = viagem;
    }

    public int getNota() {
        return nota;
    }

    public void setNota(int nota) {
        this.nota = nota;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }
}
