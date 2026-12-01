package br.com.turismo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import br.com.turismo.console.DadosIniciais;
import br.com.turismo.dominio.Cliente;
import br.com.turismo.dominio.Cotacao;
import br.com.turismo.dominio.CupomDesconto;
import br.com.turismo.dominio.PagamentoCartao;
import br.com.turismo.dominio.PagamentoPix;
import br.com.turismo.dominio.Passageiro;
import br.com.turismo.dominio.Reserva;
import br.com.turismo.dominio.Usuario;
import br.com.turismo.dominio.Viagem;
import br.com.turismo.enums.EstadoViagem;
import br.com.turismo.enums.StatusCotacao;
import br.com.turismo.enums.StatusReserva;
import br.com.turismo.excecoes.LoginInvalidoException;
import br.com.turismo.persistencia.Armazenamento;
import br.com.turismo.servicos.AutenticacaoService;
import br.com.turismo.servicos.CadastroService;
import br.com.turismo.servicos.CotacaoService;
import br.com.turismo.servicos.RelatorioService;
import br.com.turismo.servicos.ReservaService;
import br.com.turismo.servicos.ViagemService;

@DisplayName("Fluxo completo do sistema")
class FluxoCompletoTest {

    private Armazenamento armazenamento;
    private AutenticacaoService autenticacao;
    private CadastroService cadastro;
    private ViagemService viagens;
    private ReservaService reservas;
    private RelatorioService relatorios;
    private CotacaoService cotacoes;

    private void preparar(Path pasta) {
        armazenamento = new Armazenamento(pasta);
        armazenamento.carregar();
        DadosIniciais.semear(armazenamento);
        autenticacao = new AutenticacaoService(armazenamento);
        cadastro = new CadastroService(armazenamento, autenticacao);
        viagens = new ViagemService(armazenamento, autenticacao);
        reservas = new ReservaService(armazenamento, autenticacao);
        relatorios = new RelatorioService(armazenamento, autenticacao);
        cotacoes = new CotacaoService(armazenamento, autenticacao, cadastro);
    }

    @Test
    @DisplayName("Dados iniciais sao semeados na primeira execucao")
    void semeiaDadosIniciais(@TempDir Path pasta) {
        preparar(pasta);
        assertEquals(4, armazenamento.getUsuarios().quantidade());
        assertEquals(3, armazenamento.getDestinos().quantidade());
        assertEquals(2, armazenamento.getViagens().quantidade());
        assertEquals(2, armazenamento.getCupons().quantidade());
        assertEquals(1, armazenamento.getCotacoes().quantidade());
    }

    @Test
    @DisplayName("Login funciona para os tres perfis e recusa senha errada")
    void autenticaUsuarios(@TempDir Path pasta) {
        preparar(pasta);
        assertNotNull(autenticacao.autenticar("admin@turismo.com", "admin123"));
        assertNotNull(autenticacao.autenticar("agente@turismo.com", "agente123"));
        assertNotNull(autenticacao.autenticar("cliente@turismo.com", "cliente123"));

        org.junit.jupiter.api.Assertions.assertThrows(LoginInvalidoException.class,
                () -> autenticacao.autenticar("cliente@turismo.com", "senhaerrada"));
        org.junit.jupiter.api.Assertions.assertThrows(LoginInvalidoException.class,
                () -> autenticacao.autenticar("inexistente@turismo.com", "admin123"));
    }

    @Test
    @DisplayName("Fluxo completo: login, reserva, pagamento, confirmacao e relatorio")
    void fluxoVendaCompleto(@TempDir Path pasta) {
        preparar(pasta);

        Usuario agente = autenticacao.autenticar("agente@turismo.com", "agente123");
        Cliente cliente = (Cliente) autenticacao.autenticar("cliente@turismo.com", "cliente123");
        Viagem viagem = viagens.buscarPorCodigo("V-001");

        Passageiro passageiro = new Passageiro("Carla Nunes", "CPF111", java.time.LocalDate.of(1992, 5, 12),
                java.time.LocalDate.now().plusYears(5), null);
        Passageiro acompanhante = new Passageiro("Joao Lima", "CPF222", java.time.LocalDate.of(1990, 3, 1),
                java.time.LocalDate.now().plusYears(5), null);

        CupomDesconto cupom = null;
        for (CupomDesconto c : armazenamento.getCupons().todos()) {
            if (c.getCodigo().equals("NATAL10")) {
                cupom = c;
            }
        }

        Reserva reserva = reservas.criarReserva(cliente, cliente, viagem, List.of(passageiro, acompanhante),
                cupom, (br.com.turismo.dominio.Agente) agente, null);
        assertEquals(StatusReserva.PENDENTE_PAGAMENTO, reserva.getStatus());
        assertEquals(7560, reserva.getValorTotal());
        assertEquals(2, viagem.getVagasOcupadas());

        PagamentoPix pix = new PagamentoPix(1, reserva.getValorTotal(), "carla@turismo.com",
                java.time.LocalDateTime.now(), 30);
        reservas.registrarPagamento(cliente, reserva, pix);
        assertEquals(StatusReserva.PAGA, reserva.getStatus());

        viagens.confirmar(agente, viagem);
        assertEquals(EstadoViagem.CONFIRMADA, viagem.getEstado());

        viagens.iniciar(agente, viagem);
        assertEquals(EstadoViagem.EM_ANDAMENTO, viagem.getEstado());

        viagens.concluir(agente, viagem);
        assertEquals(EstadoViagem.CONCLUIDA, viagem.getEstado());

        assertEquals(7560, relatorios.faturamentoTotal(agente));
        assertTrue(relatorios.vendasPorViagem(agente).containsKey("V-001"));
        assertTrue(relatorios.comissoesPorAgente(agente).containsKey("Bruno Sales"));
    }

    @Test
    @DisplayName("Avaliacao so e aceita em viagem concluida por cliente que comprou")
    void avaliaViajemConcluida(@TempDir Path pasta) {
        preparar(pasta);
        Usuario agente = autenticacao.autenticar("agente@turismo.com", "agente123");
        Cliente cliente = (Cliente) autenticacao.autenticar("cliente@turismo.com", "cliente123");
        Viagem viagem = viagens.buscarPorCodigo("V-001");

        org.junit.jupiter.api.Assertions.assertThrows(br.com.turismo.excecoes.RegraNegocioException.class,
                () -> relatorios.registrarAvaliacao(cliente, cliente, viagem, 5, "Muito bom"));

        Passageiro passageiro = new Passageiro("Carla Nunes", "CPF111", java.time.LocalDate.of(1992, 5, 12),
                java.time.LocalDate.now().plusYears(5), null);
        Reserva reserva = reservas.criarReserva(cliente, cliente, viagem, List.of(passageiro),
                null, (br.com.turismo.dominio.Agente) agente, null);
        PagamentoCartao cartao = new PagamentoCartao(1, reserva.getValorTotal(), "VISA", "****1234", 1, 0);
        reservas.registrarPagamento(cliente, reserva, cartao);
        viagens.confirmar(agente, viagem);
        viagens.iniciar(agente, viagem);
        viagens.concluir(agente, viagem);

        var avaliacao = relatorios.registrarAvaliacao(cliente, cliente, viagem, 5, "Excelente viagem");
        assertEquals(5, avaliacao.getNota());
        assertEquals(1, armazenamento.getAvaliacoes().quantidade());
    }

    @Test
    @DisplayName("Cotacao aprovada vira viagem em rascunho")
    void converteCotacaoEmViagem(@TempDir Path pasta) {
        preparar(pasta);
        Usuario agente = autenticacao.autenticar("agente@turismo.com", "agente123");
        Cotacao cotacao = armazenamento.getCotacoes().todos().get(0);

        cadastro.analisarCotacao(agente, cotacao.getCodigo(), 12000);
        cadastro.enviarCotacao(agente, cotacao.getCodigo());
        cadastro.aprovarCotacao(agente, cotacao.getCodigo());
        assertEquals(StatusCotacao.APROVADA, cotacao.getStatus());

        Viagem nova = cotacoes.converterEmViagem((br.com.turismo.dominio.Agente) agente, cotacao,
                armazenamento.getPacotes().todos().get(0));
        assertEquals(EstadoViagem.RASCUNHO, nova.getEstado());
        assertEquals(12000, nova.getPrecoBase());
        assertEquals(StatusCotacao.CONVERTIDA, cotacao.getStatus());
    }

    @Test
    @DisplayName("Cancelamento com menos de 15 dias nao devolve dinheiro")
    void cancelamentoSemReembolso(@TempDir Path pasta) {
        preparar(pasta);
        Usuario agente = autenticacao.autenticar("agente@turismo.com", "agente123");
        Cliente cliente = (Cliente) autenticacao.autenticar("cliente@turismo.com", "cliente123");

        Viagem viagemPerto = new Viagem("V-003", "Viagem last minute", armazenamento.getDestinos().todos().get(0),
                armazenamento.getPacotes().todos().get(0),
                java.time.LocalDate.now().plusDays(5), java.time.LocalDate.now().plusDays(10),
                2000, 10, EstadoViagem.EM_VENDAS, 2, "Teste");
        armazenamento.getViagens().adicionar(viagemPerto);

        Passageiro passageiro = new Passageiro("Carla Nunes", "CPF111", java.time.LocalDate.of(1992, 5, 12),
                java.time.LocalDate.now().plusYears(5), null);
        Reserva reserva = reservas.criarReserva(cliente, cliente, viagemPerto, List.of(passageiro),
                null, (br.com.turismo.dominio.Agente) agente, null);
        PagamentoCartao cartao = new PagamentoCartao(1, reserva.getValorTotal(), "VISA", "****1234", 1, 0);
        reservas.registrarPagamento(cliente, reserva, cartao);

        double reembolso = reservas.cancelar(cliente, reserva);
        assertEquals(0, reembolso);
        assertEquals(StatusReserva.CANCELADA, reserva.getStatus());
        assertEquals(0, viagemPerto.getVagasOcupadas());
    }

    @Test
    @DisplayName("Viagem cancelada libera reservas pendentes")
    void cancelarViagemLiberaReservas(@TempDir Path pasta) {
        preparar(pasta);
        Usuario agente = autenticacao.autenticar("agente@turismo.com", "agente123");
        Cliente cliente = (Cliente) autenticacao.autenticar("cliente@turismo.com", "cliente123");
        Viagem viagem = viagens.buscarPorCodigo("V-001");

        Passageiro passageiro = new Passageiro("Carla Nunes", "CPF111", java.time.LocalDate.of(1992, 5, 12),
                java.time.LocalDate.now().plusYears(5), null);
        reservas.criarReserva(cliente, cliente, viagem, List.of(passageiro),
                null, (br.com.turismo.dominio.Agente) agente, null);
        assertEquals(1, viagem.getVagasOcupadas());

        viagens.cancelar(agente, viagem);
        assertEquals(EstadoViagem.CANCELADA, viagem.getEstado());
        assertEquals(0, viagem.getVagasOcupadas());
    }

    @Test
    @DisplayName("Dados persistem entre sessoes distintas")
    void persisteEntreSessoes(@TempDir Path pasta) {
        preparar(pasta);
        Usuario agente = autenticacao.autenticar("agente@turismo.com", "agente123");
        Cliente cliente = (Cliente) autenticacao.autenticar("cliente@turismo.com", "cliente123");
        Viagem viagem = viagens.buscarPorCodigo("V-001");

        Passageiro passageiro = new Passageiro("Carla Nunes", "CPF111", java.time.LocalDate.of(1992, 5, 12),
                java.time.LocalDate.now().plusYears(5), null);
        reservas.criarReserva(cliente, cliente, viagem, List.of(passageiro),
                null, (br.com.turismo.dominio.Agente) agente, null);
        armazenamento.salvar();

        Armazenamento novaSessao = new Armazenamento(pasta);
        novaSessao.carregar();
        assertEquals(1, novaSessao.getReservas().quantidade());
        assertEquals(1, novaSessao.getViagens().todos().get(0).getVagasOcupadas());
    }
}
