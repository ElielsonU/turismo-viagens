package br.com.turismo.dominio;

import java.time.LocalDate;
import java.time.Period;

public class Passageiro {

    private String nome;
    private String documento;
    private LocalDate dataNascimento;
    private LocalDate validadeDocumento;
    private String responsavel;
    private String reservaCodigo;

    public Passageiro(String nome, String documento, LocalDate dataNascimento,
                      LocalDate validadeDocumento, String responsavel) {
        this.nome = nome;
        this.documento = documento;
        this.dataNascimento = dataNascimento;
        this.validadeDocumento = validadeDocumento;
        this.responsavel = responsavel;
    }

    public String getReservaCodigo() {
        return reservaCodigo;
    }

    public void setReservaCodigo(String reservaCodigo) {
        this.reservaCodigo = reservaCodigo;
    }

    public boolean ehMenorDeIdade() {
        return dataNascimento != null && Period.between(dataNascimento, LocalDate.now()).getYears() < 18;
    }

    public boolean documentoValidoAte(LocalDate data) {
        return validadeDocumento != null && !validadeDocumento.isBefore(data);
    }

    public boolean temResponsavel() {
        return responsavel != null && !responsavel.isBlank();
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public LocalDate getValidadeDocumento() {
        return validadeDocumento;
    }

    public void setValidadeDocumento(LocalDate validadeDocumento) {
        this.validadeDocumento = validadeDocumento;
    }

    public String getResponsavel() {
        return responsavel;
    }

    public void setResponsavel(String responsavel) {
        this.responsavel = responsavel;
    }
}
