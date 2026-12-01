package br.com.turismo.dominio;

import java.time.LocalDate;

import br.com.turismo.enums.TipoDesconto;
import br.com.turismo.excecoes.CupomInvalidoException;

public class CupomDesconto {

    private final String codigo;
    private TipoDesconto tipo;
    private double valor;
    private double valorMinimo;
    private LocalDate validoDe;
    private LocalDate validoAte;
    private boolean ativo;
    private int maxPassageiros;

    public CupomDesconto(String codigo, TipoDesconto tipo, double valor, double valorMinimo,
                         LocalDate validoDe, LocalDate validoAte, boolean ativo, int maxPassageiros) {
        this.codigo = codigo;
        this.tipo = tipo;
        this.valor = valor;
        this.valorMinimo = valorMinimo;
        this.validoDe = validoDe;
        this.validoAte = validoAte;
        this.ativo = ativo;
        this.maxPassageiros = maxPassageiros;
    }

    public void validar(LocalDate hoje, double subtotal, int quantidade) {
        if (!ativo) {
            throw new CupomInvalidoException("Cupom " + codigo + " esta inativo");
        }
        if (hoje.isBefore(validoDe) || hoje.isAfter(validoAte)) {
            throw new CupomInvalidoException("Cupom " + codigo + " fora do periodo de validade");
        }
        if (subtotal < valorMinimo) {
            throw new CupomInvalidoException("Cupom " + codigo + " exige valor minimo de " + valorMinimo);
        }
        if (quantidade > maxPassageiros) {
            throw new CupomInvalidoException("Cupom " + codigo + " valido ate " + maxPassageiros + " passageiros");
        }
    }

    public double calcularDesconto(double subtotal) {
        if (tipo == TipoDesconto.PERCENTUAL) {
            return subtotal * valor / 100.0;
        }
        return Math.min(valor, subtotal);
    }

    public String getCodigo() {
        return codigo;
    }

    public TipoDesconto getTipo() {
        return tipo;
    }

    public void setTipo(TipoDesconto tipo) {
        this.tipo = tipo;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    public double getValorMinimo() {
        return valorMinimo;
    }

    public void setValorMinimo(double valorMinimo) {
        this.valorMinimo = valorMinimo;
    }

    public LocalDate getValidoDe() {
        return validoDe;
    }

    public void setValidoDe(LocalDate validoDe) {
        this.validoDe = validoDe;
    }

    public LocalDate getValidoAte() {
        return validoAte;
    }

    public void setValidoAte(LocalDate validoAte) {
        this.validoAte = validoAte;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public int getMaxPassageiros() {
        return maxPassageiros;
    }

    public void setMaxPassageiros(int maxPassageiros) {
        this.maxPassageiros = maxPassageiros;
    }
}
