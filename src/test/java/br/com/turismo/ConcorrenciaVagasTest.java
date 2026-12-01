package br.com.turismo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.com.turismo.dominio.Destino;
import br.com.turismo.dominio.Pacote;
import br.com.turismo.dominio.Viagem;
import br.com.turismo.enums.EstadoViagem;
import br.com.turismo.excecoes.VagaIndisponivelException;

@DisplayName("Controle de vagas sob acesso concorrente")
class ConcorrenciaVagasTest {

    private Viagem viagemComCapacidade(int capacidade) {
        Destino destino = new Destino(1, "Recife", "Brasil", "PE", false, false, false, "Praia");
        Pacote pacote = new Pacote(1, "Nordeste", "Pacote", 1000, 5, true);
        return new Viagem("V-001", "Nordeste", destino, pacote,
                LocalDate.now().plusDays(60), LocalDate.now().plusDays(65),
                1000, capacidade, EstadoViagem.EM_VENDAS, 2, "Teste");
    }

    @Test
    @DisplayName("Vagas simultaneas nunca excedem a capacidade")
    void nuncaEstouraCapacidade() throws InterruptedException {
        Viagem viagem = viagemComCapacidade(10);
        int threads = 40;
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch largada = new CountDownLatch(1);
        CountDownLatch fim = new CountDownLatch(threads);
        AtomicInteger sucessos = new AtomicInteger();
        AtomicInteger falhas = new AtomicInteger();

        for (int i = 0; i < threads; i++) {
            executor.submit(() -> {
                try {
                    largada.await();
                    viagem.reservarVaga(1);
                    sucessos.incrementAndGet();
                } catch (VagaIndisponivelException e) {
                    falhas.incrementAndGet();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    fim.countDown();
                }
            });
        }

        largada.countDown();
        fim.await(10, TimeUnit.SECONDS);
        executor.shutdownNow();

        assertEquals(10, sucessos.get());
        assertEquals(30, falhas.get());
        assertEquals(10, viagem.getVagasOcupadas());
        assertEquals(0, viagem.vagasDisponiveis());
    }

    @Test
    @DisplayName("Reservas simultaneas da ultima vaga: apenas uma vence")
    void ultimaVagaUnaVencedora() throws InterruptedException {
        Viagem viagem = viagemComCapacidade(1);
        int threads = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch largada = new CountDownLatch(1);
        CountDownLatch fim = new CountDownLatch(threads);
        AtomicInteger sucessos = new AtomicInteger();

        for (int i = 0; i < threads; i++) {
            executor.submit(() -> {
                try {
                    largada.await();
                    viagem.reservarVaga(1);
                    sucessos.incrementAndGet();
                } catch (VagaIndisponivelException e) {
                    Thread.currentThread().interrupt();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    fim.countDown();
                }
            });
        }

        largada.countDown();
        fim.await(10, TimeUnit.SECONDS);
        executor.shutdownNow();

        assertEquals(1, sucessos.get());
        assertEquals(1, viagem.getVagasOcupadas());
    }

    @Test
    @DisplayName("Reserva acima da capacidade lanca excecao")
    void excedenteLancaExcecao() {
        Viagem viagem = viagemComCapacidade(3);
        assertThrows(VagaIndisponivelException.class, () -> viagem.reservarVaga(4));
        assertEquals(0, viagem.getVagasOcupadas());
    }
}
