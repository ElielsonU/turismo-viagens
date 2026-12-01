package br.com.turismo.dominio;

import java.time.LocalDate;
import java.time.Period;
import java.util.EnumSet;
import java.util.Set;

import br.com.turismo.enums.Acao;
import br.com.turismo.enums.Perfil;
import br.com.turismo.enums.TipoDocumento;

public class Cliente extends Usuario {

    private static final Set<Acao> PERMISSOES = EnumSet.of(
            Acao.CRIAR_RESERVA,
            Acao.CONSULTAR_RESERVAS,
            Acao.REGISTRAR_PAGAMENTO,
            Acao.CANCELAR_RESERVA,
            Acao.CONSULTAR_PROPRIAS_VIAGENS,
            Acao.AVALIAR_VIAGEM,
            Acao.SOLICITAR_COTACAO);

    private String cpf;
    private String telefone;
    private TipoDocumento documentoTipo;
    private String documentoNumero;
    private LocalDate dataNascimento;
    private int limiteReservas;

    public Cliente(int id, String nome, String email, String senha, boolean ativo,
                   String cpf, String telefone, TipoDocumento documentoTipo, String documentoNumero,
                   LocalDate dataNascimento, int limiteReservas) {
        super(id, nome, email, senha, ativo, Perfil.CLIENTE,
                "Cliente - reserva, paga, cancela e avalia as proprias viagens", PERMISSOES);
        this.cpf = cpf;
        this.telefone = telefone;
        this.documentoTipo = documentoTipo;
        this.documentoNumero = documentoNumero;
        this.dataNascimento = dataNascimento;
        this.limiteReservas = limiteReservas;
    }

    public boolean ehMenorDeIdade() {
        return dataNascimento != null && Period.between(dataNascimento, LocalDate.now()).getYears() < 18;
    }

    public boolean podeReservar(int quantidade) {
        return quantidade > 0 && quantidade <= limiteReservas;
    }

    public int idade() {
        return dataNascimento == null ? 0 : Period.between(dataNascimento, LocalDate.now()).getYears();
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public TipoDocumento getDocumentoTipo() {
        return documentoTipo;
    }

    public void setDocumentoTipo(TipoDocumento documentoTipo) {
        this.documentoTipo = documentoTipo;
    }

    public String getDocumentoNumero() {
        return documentoNumero;
    }

    public void setDocumentoNumero(String documentoNumero) {
        this.documentoNumero = documentoNumero;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public int getLimiteReservas() {
        return limiteReservas;
    }

    public void setLimiteReservas(int limiteReservas) {
        this.limiteReservas = limiteReservas;
    }
}
