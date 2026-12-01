package br.com.turismo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.com.turismo.dominio.PoliticaReembolsoIntegral;
import br.com.turismo.dominio.PoliticaReembolsoParcial;
import br.com.turismo.dominio.PoliticaSemReembolso;
import br.com.turismo.excecoes.PagamentoRecusadoException;

@DisplayName("Politicas de cancelamento e formas de pagamento")
class PagamentoEPoliticaTest {

    @Test
    @DisplayName("Politica integral reembolsa 100% com 30 dias ou mais")
    void integralComAntecedencia() {
        PoliticaReembolsoIntegral politica = new PoliticaReembolsoIntegral();
        assertEquals(1000, politica.calcularReembolso(1000, 30));
        assertEquals(1000, politica.calcularReembolso(1000, 90));
        assertEquals(0, politica.calcularReembolso(1000, 29));
    }

    @Test
    @DisplayName("Politica parcial reembolsa 75% e 50% conforme a antecedencia")
    void parcialPorFaixa() {
        PoliticaReembolsoParcial politica = new PoliticaReembolsoParcial();
        assertEquals(750, politica.calcularReembolso(1000, 45));
        assertEquals(500, politica.calcularReembolso(1000, 20));
        assertEquals(0, politica.calcularReembolso(1000, 10));
    }

    @Test
    @DisplayName("Politica sem reembolso nunca devolve dinheiro")
    void semReembolso() {
        PoliticaSemReembolso politica = new PoliticaSemReembolso();
        assertEquals(0, politica.calcularReembolso(1000, 60));
        assertEquals(0, politica.calcularReembolso(1000, 1));
    }

    @Test
    @DisplayName("Cartao recusa mais de 12 parcelas")
    void cartoRecusaParcelasInvalidas() {
        br.com.turismo.dominio.PagamentoCartao cartao =
                new br.com.turismo.dominio.PagamentoCartao(1, 100, "VISA", "****1234", 13, 2);
        assertThrows(PagamentoRecusadoException.class, cartao::processar);
    }

    @Test
    @DisplayName("Cartao recusa valor superior a 5000 com mais de 6 parcelas")
    void cartoRecusaAcimaDoLimite() {
        br.com.turismo.dominio.PagamentoCartao cartao =
                new br.com.turismo.dominio.PagamentoCartao(1, 8000, "VISA", "****1234", 8, 2);
        assertThrows(PagamentoRecusadoException.class, cartao::processar);
    }

    @Test
    @DisplayName("Cartao valido e aprovado")
    void cartoAprovado() {
        br.com.turismo.dominio.PagamentoCartao cartao =
                new br.com.turismo.dominio.PagamentoCartao(1, 1000, "MASTER", "****4321", 3, 1.5);
        cartao.processar();
        assertTrue(cartao.aprovado());
        assertEquals(3.0, cartao.taxa());
    }

    @Test
    @DisplayName("Pix expirado e recusado")
    void pixExpirado() {
        br.com.turismo.dominio.PagamentoPix pix = new br.com.turismo.dominio.PagamentoPix(
                1, 500, "email@turismo.com", java.time.LocalDateTime.now().minusHours(2), 30);
        assertThrows(PagamentoRecusadoException.class, pix::processar);
    }

    @Test
    @DisplayName("Boleto vencido e recusado")
    void boletoVencido() {
        br.com.turismo.dominio.PagamentoBoleto boleto = new br.com.turismo.dominio.PagamentoBoleto(
                1, 500, "000", java.time.LocalDate.now().minusDays(1), 0.5);
        assertThrows(PagamentoRecusadoException.class, boleto::processar);
    }

    @Test
    @DisplayName("Dinheiro insuficiente e recusado")
    void dinheiroInsuficiente() {
        br.com.turismo.dominio.PagamentoDinheiro dinheiro =
                new br.com.turismo.dominio.PagamentoDinheiro(1, 500, 100, 1);
        assertThrows(PagamentoRecusadoException.class, dinheiro::processar);
    }

    @Test
    @DisplayName("Dinheiro parcelado em 3 parcelas e aprovado")
    void dinheiroParcelado() {
        br.com.turismo.dominio.PagamentoDinheiro dinheiro =
                new br.com.turismo.dominio.PagamentoDinheiro(1, 500, 200, 3);
        dinheiro.processar();
        assertTrue(dinheiro.aprovado());
    }

    private static void assertTrue(boolean condicao) {
        org.junit.jupiter.api.Assertions.assertTrue(condicao);
    }
}
