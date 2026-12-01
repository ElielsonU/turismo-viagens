package br.com.turismo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.com.turismo.dominio.Destino;
import br.com.turismo.dominio.Pacote;
import br.com.turismo.dominio.Viagem;
import br.com.turismo.enums.EstadoViagem;
import br.com.turismo.excecoes.TransicaoEstadoInvalidaException;
import br.com.turismo.excecoes.VagaIndisponivelException;

@DisplayName("Maquina de estados da Viagem")
class ViagemTest {

    private Viagem viagem;

    @BeforeEach
    void setUp() {
        Destino destino = new Destino(1, "Recife", "Brasil", "PE", false, false, false, "Praia");
        Pacote pacote = new Pacote(1, "Nordeste", "Pacote", 1000, 5, true);
        viagem = new Viagem("V-001", "Nordeste", destino, pacote,
                LocalDate.now().plusDays(60), LocalDate.now().plusDays(65),
                1000, 10, EstadoViagem.RASCUNHO, 2, "Teste");
    }

    @Test
    @DisplayName("Rascunho abre e vai para em vendas")
    void transicaoValidaAteConfirmacao() {
        viagem.abrir();
        assertEquals(EstadoViagem.ABERTA, viagem.getEstado());

        viagem.disponibilizarVendas();
        assertEquals(EstadoViagem.EM_VENDAS, viagem.getEstado());

        viagem.confirmar();
        assertEquals(EstadoViagem.CONFIRMADA, viagem.getEstado());

        viagem.iniciar();
        viagem.concluir();
        assertEquals(EstadoViagem.CONCLUIDA, viagem.getEstado());
    }

    @Test
    @DisplayName("Rascunho nao pode ir direto para concluida")
    void transicaoInvalidaLancaExcecao() {
        assertThrows(TransicaoEstadoInvalidaException.class, viagem::concluir);
        assertThrows(TransicaoEstadoInvalidaException.class, viagem::iniciar);
        assertEquals(EstadoViagem.RASCUNHO, viagem.getEstado());
    }

    @Test
    @DisplayName("Viagem em vendas nao pode iniciar sem confirmacao")
    void emVendasNaoPulaParaEmAndamento() {
        viagem.abrir();
        viagem.disponibilizarVendas();
        assertThrows(TransicaoEstadoInvalidaException.class, viagem::iniciar);
    }

    @Test
    @DisplayName("Viagem encerrada nao aceita novas transicoes")
    void encerradaNaoMudaDeEstado() {
        viagem.abrir();
        viagem.cancelar();
        assertThrows(TransicaoEstadoInvalidaException.class, viagem::disponibilizarVendas);
        assertEquals(EstadoViagem.CANCELADA, viagem.getEstado());
    }

    @Test
    @DisplayName("Reservar mais vagas que a capacidade lanca excecao")
    void controleDeVagas() {
        viagem.reservarVaga(8);
        assertEquals(2, viagem.vagasDisponiveis());
        assertThrows(VagaIndisponivelException.class, () -> viagem.reservarVaga(3));
    }

    @Test
    @DisplayName("Liberar vaga devolve capacidade")
    void liberarVaga() {
        viagem.reservarVaga(6);
        assertEquals(4, viagem.vagasDisponiveis());
        viagem.liberarVaga(2);
        assertEquals(6, viagem.vagasDisponiveis());
        assertTrue(viagem.vagasDisponiveis() <= viagem.getCapacidade());
    }
}
