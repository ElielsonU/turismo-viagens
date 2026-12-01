package br.com.turismo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.com.turismo.dominio.Administrador;
import br.com.turismo.dominio.Agente;
import br.com.turismo.dominio.Cliente;
import br.com.turismo.dominio.CupomDesconto;
import br.com.turismo.dominio.Destino;
import br.com.turismo.dominio.Pacote;
import br.com.turismo.dominio.Passageiro;
import br.com.turismo.dominio.Reserva;
import br.com.turismo.dominio.Viagem;
import br.com.turismo.enums.Acao;
import br.com.turismo.enums.EstadoViagem;
import br.com.turismo.enums.StatusReserva;
import br.com.turismo.enums.TipoDesconto;
import br.com.turismo.enums.TipoDocumento;
import br.com.turismo.excecoes.CupomInvalidoException;
import br.com.turismo.excecoes.DocumentoInvalidoException;
import br.com.turismo.excecoes.OperacaoNaoPermitidaException;
import br.com.turismo.excecoes.RegraNegocioException;
import br.com.turismo.persistencia.Armazenamento;
import br.com.turismo.servicos.AutenticacaoService;
import br.com.turismo.servicos.CadastroService;
import br.com.turismo.servicos.ReservaService;
import br.com.turismo.servicos.ViagemService;
import br.com.turismo.util.HashUtil;

@DisplayName("Regras de negocio de reservas")
class ReservaServiceTest {

    private Armazenamento armazenamento;
    private AutenticacaoService autenticacao;
    private ReservaService reservaService;
    private ViagemService viagemService;
    private Cliente cliente;
    private Agente agente;
    private Administrador admin;
    private Viagem viagem;

    @BeforeEach
    void setUp() {
        armazenamento = new Armazenamento(java.nio.file.Path.of(System.getProperty("java.io.tmpdir"),
                "turismo-teste-" + System.nanoTime()));
        autenticacao = new AutenticacaoService(armazenamento);
        reservaService = new ReservaService(armazenamento, autenticacao);
        viagemService = new ViagemService(armazenamento, autenticacao);

        cliente = new Cliente(1, "Carla", "carla@turismo.com", HashUtil.gerarHash("123"), true,
                "111", "999", TipoDocumento.CPF, "111", LocalDate.of(1990, 1, 1), 4);
        agente = new Agente(2, "Bruno", "bruno@turismo.com", HashUtil.gerarHash("123"), true,
                "AG", 5, LocalDate.now(), 10000);
        admin = new Administrador(3, "Ana", "ana@turismo.com", HashUtil.gerarHash("123"), true,
                "ADM", 3);
        armazenamento.getUsuarios().adicionar(cliente);
        armazenamento.getUsuarios().adicionar(agente);
        armazenamento.getUsuarios().adicionar(admin);

        Destino destino = new Destino(1, "Recife", "Brasil", "PE", false, false, false, "Praia");
        Pacote pacote = new Pacote(1, "Nordeste", "Pacote", 1000, 5, true);
        viagem = new Viagem("V-001", "Nordeste", destino, pacote,
                LocalDate.now().plusDays(60), LocalDate.now().plusDays(65),
                1000, 10, EstadoViagem.EM_VENDAS, 2, "Teste");
        armazenamento.getViagens().adicionar(viagem);
    }

    private Passageiro passageiro(String nome, LocalDate nascimento, LocalDate validade, String responsavel) {
        return new Passageiro(nome, "DOC", nascimento, validade, responsavel);
    }

    @Test
    @DisplayName("Reserva criada ocupa vagas e fica pendente de pagamento")
    void criaReserva() {
        List<Passageiro> passageiros = List.of(
                passageiro("Ana", LocalDate.of(1990, 1, 1), LocalDate.now().plusYears(5), null),
                passageiro("Bia", LocalDate.of(1988, 1, 1), LocalDate.now().plusYears(5), null));

        Reserva reserva = reservaService.criarReserva(cliente, cliente, viagem, passageiros, null, agente, null);

        assertEquals(StatusReserva.PENDENTE_PAGAMENTO, reserva.getStatus());
        assertEquals(2, viagem.getVagasOcupadas());
        assertEquals(2000, reserva.getValorTotal());
        assertEquals(2, reserva.getPassageiros().size());
    }

    @Test
    @DisplayName("Viagem fora de vendas nao aceita reserva")
    void reservaExigeViagemEmVendas() {
        Viagem rascunho = new Viagem("V-002", "Nordeste", viagem.getDestino(), viagem.getPacote(),
                LocalDate.now().plusDays(60), LocalDate.now().plusDays(65),
                1000, 10, EstadoViagem.RASCUNHO, 2, "Teste");
        armazenamento.getViagens().adicionar(rascunho);
        List<Passageiro> passageiros = List.of(
                passageiro("Ana", LocalDate.of(1990, 1, 1), LocalDate.now().plusYears(5), null));

        assertThrows(RegraNegocioException.class,
                () -> reservaService.criarReserva(cliente, cliente, rascunho, passageiros, null, agente, null));
    }

    @Test
    @DisplayName("Cliente acima do limite de reservas e bloqueado")
    void respeitaLimiteDoCliente() {
        List<Passageiro> passageiros = List.of(
                passageiro("Ana", LocalDate.of(1990, 1, 1), LocalDate.now().plusYears(5), null),
                passageiro("Bia", LocalDate.of(1988, 1, 1), LocalDate.now().plusYears(5), null),
                passageiro("Caio", LocalDate.of(1986, 1, 1), LocalDate.now().plusYears(5), null),
                passageiro("Dani", LocalDate.of(1984, 1, 1), LocalDate.now().plusYears(5), null),
                passageiro("Elo", LocalDate.of(1982, 1, 1), LocalDate.now().plusYears(5), null));

        assertThrows(RegraNegocioException.class,
                () -> reservaService.criarReserva(cliente, cliente, viagem, passageiros, null, agente, null));
    }

    @Test
    @DisplayName("Menor de 18 exige responsavel informado")
    void menorExigeResponsavel() {
        List<Passageiro> passageiros = List.of(
                passageiro("Menor", LocalDate.now().minusYears(10), LocalDate.now().plusYears(5), null));

        assertThrows(RegraNegocioException.class,
                () -> reservaService.criarReserva(cliente, cliente, viagem, passageiros, null, agente, null));
    }

    @Test
    @DisplayName("Destino internacional exige documento valido por 6 meses")
    void destinoInternacionalExigeDocumentoValido() {
        Destino internacional = new Destino(2, "Lisboa", "Portugal", "", true, true, false, "Visto");
        viagem.setDestino(internacional);
        List<Passageiro> vencidos = List.of(
                passageiro("Ana", LocalDate.of(1990, 1, 1), LocalDate.now().plusDays(10), null));

        assertThrows(DocumentoInvalidoException.class,
                () -> reservaService.criarReserva(cliente, cliente, viagem, vencidos, null, agente, null));
    }

    @Test
    @DisplayName("Cupom abaixo do valor minimo e invalido")
    void cupomExigeValorMinimo() {
        CupomDesconto cupom = new CupomDesconto("CUPOM10", TipoDesconto.PERCENTUAL, 10, 5000,
                LocalDate.now().minusDays(1), LocalDate.now().plusDays(10), true, 4);
        List<Passageiro> passageiros = List.of(
                passageiro("Ana", LocalDate.of(1990, 1, 1), LocalDate.now().plusYears(5), null));

        assertThrows(CupomInvalidoException.class,
                () -> reservaService.criarReserva(cliente, cliente, viagem, passageiros, cupom, agente, null));
    }

    @Test
    @DisplayName("Cupom valido aplica desconto no total")
    void cupomValidoAplicaDesconto() {
        CupomDesconto cupom = new CupomDesconto("CUPOM10", TipoDesconto.PERCENTUAL, 10, 500,
                LocalDate.now().minusDays(1), LocalDate.now().plusDays(10), true, 4);
        List<Passageiro> passageiros = List.of(
                passageiro("Ana", LocalDate.of(1990, 1, 1), LocalDate.now().plusYears(5), null),
                passageiro("Bia", LocalDate.of(1988, 1, 1), LocalDate.now().plusYears(5), null));

        Reserva reserva = reservaService.criarReserva(cliente, cliente, viagem, passageiros, cupom, agente, null);
        assertEquals(1800, reserva.getValorTotal());
        assertEquals(200, reserva.getDesconto());
    }

    @Test
    @DisplayName("Venda acima da alcada do agente exige aprovacao do administrador")
    void alcadaDoAgente() {
        Agente agenteLimitado = new Agente(9, "Joao", "joao@turismo.com", HashUtil.gerarHash("123"),
                true, "AG-9", 5, LocalDate.now(), 500);
        List<Passageiro> passageiros = List.of(
                passageiro("Ana", LocalDate.of(1990, 1, 1), LocalDate.now().plusYears(5), null));

        assertThrows(RegraNegocioException.class,
                () -> reservaService.criarReserva(cliente, cliente, viagem, passageiros, null, agenteLimitado, null));

        Reserva aprovada = reservaService.criarReserva(cliente, cliente, viagem, passageiros, null,
                agenteLimitado, admin);
        assertEquals(1000, aprovada.getValorTotal());
    }

    @Test
    @DisplayName("Cancelamento libera vaga e devolve dinheiro conforme politica")
    void cancelamentoLiberaVaga() {
        List<Passageiro> passageiros = List.of(
                passageiro("Ana", LocalDate.of(1990, 1, 1), LocalDate.now().plusYears(5), null));
        Reserva reserva = reservaService.criarReserva(cliente, cliente, viagem,passageiros, null, agente, null);

        br.com.turismo.dominio.PagamentoCartao cartao =
                new br.com.turismo.dominio.PagamentoCartao(1, reserva.getValorTotal(), "VISA", "****1234", 1, 0);
        reservaService.registrarPagamento(cliente, reserva, cartao);
        assertEquals(StatusReserva.PAGA, reserva.getStatus());

        double reembolso = reservaService.cancelar(cliente, reserva);
        assertEquals(1000, reembolso);
        assertEquals(0, viagem.getVagasOcupadas());
        assertEquals(StatusReserva.REEMBOLSADA, reserva.getStatus());
    }

    @Test
    @DisplayName("Viagem so confirma com ao menos uma reserva paga")
    void confirmacaoExigeReservaPaga() {
        assertThrows(RegraNegocioException.class, () -> viagemService.confirmar(agente, viagem));
    }

    @Test
    @DisplayName("Permissoes diferem por perfil")
    void autorizacaoPorPerfil() {
        assertTrue(cliente.podeExecutar(Acao.CRIAR_RESERVA));
        assertFalse(cliente.podeExecutar(Acao.GERIR_USUARIOS));
        assertTrue(agente.podeExecutar(Acao.GERIR_VIAGENS));
        assertFalse(agente.podeExecutar(Acao.GERIR_USUARIOS));
        assertTrue(admin.podeExecutar(Acao.GERIR_USUARIOS));
        assertTrue(admin.podeExecutar(Acao.ADMINISTRAR_SISTEMA));
    }

    @Test
    @DisplayName("Cliente so movimenta as proprias reservas")
    void clienteNaoMovimentaReservaDeOutro() {
        Cliente outro = new Cliente(4, "Diego", "diego@turismo.com", HashUtil.gerarHash("123"), true,
                "444", "777", TipoDocumento.CPF, "444", LocalDate.of(1985, 1, 1), 4);
        List<Passageiro> passageiros = List.of(
                passageiro("Ana", LocalDate.of(1990, 1, 1), LocalDate.now().plusYears(5), null));

        Reserva reserva = reservaService.criarReserva(agente, cliente, viagem, passageiros, null, agente, null);

        assertThrows(OperacaoNaoPermitidaException.class,
                () -> reservaService.criarReserva(outro, cliente, viagem, passageiros, null, agente, null));
        assertThrows(OperacaoNaoPermitidaException.class,
                () -> reservaService.cancelar(outro, reserva));
        assertEquals(StatusReserva.PENDENTE_PAGAMENTO, reserva.getStatus());
        assertEquals(1, viagem.getVagasOcupadas());
    }

    @Test
    @DisplayName("Rotina de expiracao libera vagas de reservas vencidas")
    void expiracaoLiberaVaga() {
        viagem.reservarVaga(1);
        Reserva vencida = new Reserva("R-VENCIDA", cliente, viagem, 1, 1000, 1000, 0,
                StatusReserva.PENDENTE_PAGAMENTO,
                java.time.LocalDateTime.now().minusDays(5),
                java.time.LocalDateTime.now().minusDays(1));
        armazenamento.getReservas().adicionar(vencida);

        assertEquals(1, reservaService.expirarReservasPendentes());
        assertEquals(StatusReserva.EXPIRADA, vencida.getStatus());
        assertEquals(0, viagem.getVagasOcupadas());
    }

    @Test
    @DisplayName("Cliente nao pode cadastrar usuario")
    void clienteNaoGerenciaUsuarios() {
        CadastroService cadastroService = new CadastroService(armazenamento, autenticacao);
        Cliente novo = new Cliente(7, "Novo", "novo@turismo.com", HashUtil.gerarHash("123"), true,
                "222", "888", TipoDocumento.CPF, "222", LocalDate.of(1991, 1, 1), 2);

        assertThrows(OperacaoNaoPermitidaException.class,
                () -> cadastroService.cadastrarCliente(cliente, novo));
    }
}
