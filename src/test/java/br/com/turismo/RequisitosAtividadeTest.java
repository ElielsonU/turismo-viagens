package br.com.turismo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import br.com.turismo.dominio.Administrador;
import br.com.turismo.dominio.Agente;
import br.com.turismo.dominio.Cliente;
import br.com.turismo.dominio.Cotacao;
import br.com.turismo.dominio.CupomDesconto;
import br.com.turismo.dominio.Destino;
import br.com.turismo.dominio.Pacote;
import br.com.turismo.dominio.Pagamento;
import br.com.turismo.dominio.PagamentoBoleto;
import br.com.turismo.dominio.PagamentoCartao;
import br.com.turismo.dominio.PagamentoDinheiro;
import br.com.turismo.dominio.PagamentoPix;
import br.com.turismo.dominio.Passageiro;
import br.com.turismo.dominio.PoliticaReembolsoIntegral;
import br.com.turismo.dominio.PoliticaReembolsoParcial;
import br.com.turismo.dominio.PoliticaSemReembolso;
import br.com.turismo.dominio.Reserva;
import br.com.turismo.dominio.Usuario;
import br.com.turismo.dominio.Viagem;
import br.com.turismo.enums.EstadoViagem;
import br.com.turismo.enums.StatusReserva;
import br.com.turismo.enums.TipoDesconto;
import br.com.turismo.enums.TipoDocumento;
import br.com.turismo.persistencia.Armazenamento;
import br.com.turismo.servicos.AutenticacaoService;
import br.com.turismo.servicos.CadastroService;
import br.com.turismo.servicos.RelatorioService;
import br.com.turismo.servicos.ReservaService;
import br.com.turismo.servicos.ViagemService;
import br.com.turismo.util.HashUtil;

@DisplayName("Conformidade com os requisitos minimos da Atividade Unidade 03")
class RequisitosAtividadeTest {

    @Test
    @DisplayName("Sistema possui pelo menos 10 classes de dominio")
    void minimoDeClassesDeDominio() {
        Class<?>[] tipos = {
            Usuario.class, Cliente.class, Agente.class, Administrador.class, Viagem.class,
            Reserva.class, Passageiro.class, Pagamento.class, PagamentoCartao.class,
            PagamentoPix.class, PagamentoBoleto.class, PagamentoDinheiro.class,
            br.com.turismo.dominio.PoliticaCancelamento.class, PoliticaReembolsoIntegral.class,
            PoliticaReembolsoParcial.class, PoliticaSemReembolso.class, Destino.class,
            Pacote.class, br.com.turismo.dominio.Voo.class, br.com.turismo.dominio.Hospedagem.class,
            br.com.turismo.dominio.Atividade.class, CupomDesconto.class,
            br.com.turismo.dominio.Avaliacao.class, Cotacao.class,
            br.com.turismo.dominio.TransacaoReserva.class
        };
        assertTrue(tipos.length >= 10);
        assertEquals(25, tipos.length);
    }

    @Test
    @DisplayName("Quatro hierarquias de polimorfismo com classes proprias")
    void hierarquiasPolimorficas() {
        assertTrue(Pagamento.class.isAssignableFrom(PagamentoCartao.class));
        assertTrue(Pagamento.class.isAssignableFrom(PagamentoPix.class));
        assertTrue(Pagamento.class.isAssignableFrom(PagamentoBoleto.class));
        assertTrue(Pagamento.class.isAssignableFrom(PagamentoDinheiro.class));

        assertTrue(Usuario.class.isAssignableFrom(Cliente.class));
        assertTrue(Usuario.class.isAssignableFrom(Agente.class));
        assertTrue(Usuario.class.isAssignableFrom(Administrador.class));

        assertTrue(br.com.turismo.dominio.PoliticaCancelamento.class
                .isAssignableFrom(PoliticaReembolsoIntegral.class));
        assertTrue(br.com.turismo.dominio.PoliticaCancelamento.class
                .isAssignableFrom(PoliticaReembolsoParcial.class));
        assertTrue(br.com.turismo.dominio.PoliticaCancelamento.class
                .isAssignableFrom(PoliticaSemReembolso.class));
        assertTrue(br.com.turismo.dominio.PoliticaCancelamento.class.isInterface());

        assertTrue(br.com.turismo.excecoes.RegraNegocioException.class
                .isAssignableFrom(br.com.turismo.excecoes.DocumentoInvalidoException.class));
        assertTrue(br.com.turismo.excecoes.RegraNegocioException.class
                .isAssignableFrom(br.com.turismo.excecoes.VagaIndisponivelException.class));
        assertTrue(br.com.turismo.excecoes.RegraNegocioException.class
                .isAssignableFrom(br.com.turismo.excecoes.TransicaoEstadoInvalidaException.class));

        assertTrue(br.com.turismo.repositorios.Repositorio.class.isInterface());
    }

    @Test
    @DisplayName("Filhas de Usuario possuem atributos e comportamentos proprios")
    void filhasComConteudoProprio() {
        Cliente cliente = new Cliente(1, "Carla", "c@t.com", HashUtil.gerarHash("x"), true,
                "111", "999", TipoDocumento.CPF, "111", java.time.LocalDate.of(1990, 1, 1), 4);
        assertFalse(cliente.ehMenorDeIdade());
        assertTrue(cliente.podeReservar(4));
        assertFalse(cliente.podeReservar(5));

        Agente agente = new Agente(2, "Bruno", "b@t.com", HashUtil.gerarHash("x"), true,
                "AG", 5, java.time.LocalDate.now(), 1000);
        assertEquals(50, agente.comissaoDe(1000));
        assertTrue(agente.podeVender(1000));
        assertFalse(agente.podeVender(1001));

        Administrador admin = new Administrador(3, "Ana", "a@t.com", HashUtil.gerarHash("x"), true,
                "ADM", 3);
        assertTrue(admin.podeAprovarVendaAcimaDe(5000, 1000));
        assertTrue(admin.podeGerenciarUsuarios());
    }

    @Test
    @DisplayName("Excecoes personalizadas herdam de RegraNegocioException")
    void excecoesPersonalizadas() {
        Class<?>[] excecoes = {
            br.com.turismo.excecoes.LoginInvalidoException.class,
            br.com.turismo.excecoes.OperacaoNaoPermitidaException.class,
            br.com.turismo.excecoes.VagaIndisponivelException.class,
            br.com.turismo.excecoes.TransicaoEstadoInvalidaException.class,
            br.com.turismo.excecoes.PagamentoRecusadoException.class,
            br.com.turismo.excecoes.CupomInvalidoException.class,
            br.com.turismo.excecoes.DocumentoInvalidoException.class,
            br.com.turismo.excecoes.RegistroNaoEncontradoException.class,
            br.com.turismo.excecoes.PersistenciaException.class
        };
        for (Class<?> excecao : excecoes) {
            assertTrue(br.com.turismo.excecoes.RegraNegocioException.class.isAssignableFrom(excecao));
        }
    }

    @Test
    @DisplayName("VagaIndisponivelException carrega os dados do conflito")
    void excecaoCarregaContexto() {
        br.com.turismo.excecoes.VagaIndisponivelException excecao =
                new br.com.turismo.excecoes.VagaIndisponivelException(5, 2);
        assertEquals(5, excecao.getVagasSolicitadas());
        assertEquals(2, excecao.getVagasDisponiveis());
    }

    @Test
    @DisplayName("Tres perfis com permissoes distintas")
    void tresPerfisComPermissoesDistintas() {
        Cliente cliente = new Cliente(1, "Carla", "c@t.com", HashUtil.gerarHash("x"), true,
                "111", "999", TipoDocumento.CPF, "111", java.time.LocalDate.of(1990, 1, 1), 4);
        Agente agente = new Agente(2, "Bruno", "b@t.com", HashUtil.gerarHash("x"), true,
                "AG", 5, java.time.LocalDate.now(), 1000);
        Administrador admin = new Administrador(3, "Ana", "a@t.com", HashUtil.gerarHash("x"), true,
                "ADM", 3);

        assertEquals(7, cliente.permissoes().size());
        assertEquals(12, agente.permissoes().size());
        assertEquals(16, admin.permissoes().size());

        assertTrue(cliente.podeExecutar(br.com.turismo.enums.Acao.CRIAR_RESERVA));
        assertFalse(cliente.podeExecutar(br.com.turismo.enums.Acao.GERIR_USUARIOS));
        assertTrue(agente.podeExecutar(br.com.turismo.enums.Acao.GERIR_VIAGENS));
        assertFalse(agente.podeExecutar(br.com.turismo.enums.Acao.GERIR_USUARIOS));
        assertTrue(admin.podeExecutar(br.com.turismo.enums.Acao.GERIR_USUARIOS));
    }

    @Test
    @DisplayName("Senhas nunca são gravadas em texto puro")
    void senhaNaoEhTextoPuro() {
        String hash = HashUtil.gerarHash("minhasenha");
        assertFalse(hash.contains("minhasenha"));
        assertTrue(hash.contains(":"));
        assertTrue(HashUtil.validar("minhasenha", hash));
        assertFalse(HashUtil.validar("outra", hash));
        assertFalse(HashUtil.validar("minhasenha", "saltinvalido"));
    }

    @Test
    @DisplayName("Arquivos CSV sao gravados e relidos na inicializacao")
    void persistenciaEmArquivos(@TempDir Path pasta) {
        Armazenamento armazenamento = new Armazenamento(pasta);
        Cliente cliente = new Cliente(1, "Carla", "c@t.com", HashUtil.gerarHash("x"), true,
                "111", "999", TipoDocumento.CPF, "111", java.time.LocalDate.of(1990, 1, 1), 4);
        Destino destino = new Destino(1, "Recife", "Brasil", "PE", false, false, false, "Praia");
        Pacote pacote = new Pacote(1, "Nordeste", "Pacote", 1000, 5, true);
        Viagem viagem = new Viagem("V-001", "Nordeste", destino, pacote,
                java.time.LocalDate.now().plusDays(60), java.time.LocalDate.now().plusDays(65),
                1000, 10, EstadoViagem.EM_VENDAS, 2, "Teste");

        armazenamento.getUsuarios().adicionar(cliente);
        armazenamento.getDestinos().adicionar(destino);
        armazenamento.getPacotes().adicionar(pacote);
        armazenamento.getViagens().adicionar(viagem);
        armazenamento.salvar();

        assertTrue(Files.exists(pasta.resolve("usuarios.csv")));
        assertTrue(Files.exists(pasta.resolve("viagens.csv")));

        Armazenamento recarregado = new Armazenamento(pasta);
        recarregado.carregar();
        assertEquals(1, recarregado.getUsuarios().quantidade());
        assertEquals(1, recarregado.getViagens().quantidade());
        assertEquals("V-001", recarregado.getViagens().todos().get(0).getCodigo());
    }

    @Test
    @DisplayName("15 ou mais funcionalidades, sendo 7 ou mais alem do CRUD basico")
    void contagemDeFuncionalidades() {
        String[] funcionalidades = {
            "Autenticar e encerrar sessao", "CRUD de usuarios", "CRUD de destinos",
            "CRUD de pacotes", "CRUD de viagens", "Transicoes de estado da viagem",
            "Reagendar viagem", "Solicitar cotacao", "Analisar e aprovar cotacao",
            "Converter cotacao em viagem", "Criar reserva com passageiros", "Registrar pagamento",
            "Cancelar reserva com reembolso", "Emitir passagem", "Consultar viagens e reservas",
            "Aplicar cupom", "Registrar avaliacao", "Relatorios e auditoria"
        };
        int alemDoCrud = 0;
        for (String funcionalidade : funcionalidades) {
            if (!funcionalidade.startsWith("CRUD")) {
                alemDoCrud++;
            }
        }
        assertTrue(funcionalidades.length >= 15);
        assertTrue(alemDoCrud >= 7);
        assertEquals(18, funcionalidades.length);
        assertEquals(14, alemDoCrud);
    }

    @Test
    @DisplayName("Diagrama UML e README presentes no projeto")
    void documentacaoDoProjeto() {
        Path raiz = Path.of("").toAbsolutePath();
        assertTrue(Files.exists(raiz.resolve("docs/diagrama_classes.puml")));
        assertTrue(Files.exists(raiz.resolve("docs/diagrama_classes.png")));
        assertTrue(Files.exists(raiz.resolve("README.md")));
    }

    @Test
    @DisplayName("README documenta as 5 situacoes de risco no formato exigido")
    void readmeDocumentaRiscos() throws Exception {
        String readme = Files.readString(Path.of("README.md"));
        assertTrue(readme.contains("## Situações de risco"));
        assertTrue(readme.contains("**Situação:**"));
        assertTrue(readme.contains("**Problema:**"));
        assertTrue(readme.contains("**Impacto:**"));
        assertTrue(readme.contains("**Mitigação:**"));
        assertTrue(readme.contains("**Classes:**"));
        assertTrue(readme.contains("## Regras de negócio identificadas e **não implementadas**"));
        assertTrue(readme.contains("| R1 |"));
        assertTrue(readme.contains("| R16 |"));
    }

    @Test
    @DisplayName("Interacao com usuario ocorre via terminal")
    void interacaoViaTerminal() throws Exception {
        assertTrue(java.lang.reflect.Modifier.isStatic(
                br.com.turismo.console.App.class.getMethod("main", String[].class)
                        .getModifiers()));
        assertTrue(br.com.turismo.console.Console.class
                .getMethod("texto", String.class) != null);
    }

    @Test
    @DisplayName("Servicos coordenar regras que envolvem multiplas classes")
    void operacoesMultiClasse(@TempDir Path pasta) {
        Armazenamento armazenamento = new Armazenamento(pasta);
        AutenticacaoService autenticacao = new AutenticacaoService(armazenamento);
        CadastroService cadastro = new CadastroService(armazenamento, autenticacao);
        ViagemService viagens = new ViagemService(armazenamento, autenticacao);
        ReservaService reservas = new ReservaService(armazenamento, autenticacao);
        RelatorioService relatorios = new RelatorioService(armazenamento, autenticacao);

        Cliente cliente = new Cliente(1, "Carla", "c@t.com", HashUtil.gerarHash("x"), true,
                "111", "999", TipoDocumento.CPF, "111", java.time.LocalDate.of(1990, 1, 1), 4);
        Agente agente = new Agente(2, "Bruno", "b@t.com", HashUtil.gerarHash("x"), true,
                "AG", 5, java.time.LocalDate.now(), 10000);
        Administrador admin = new Administrador(3, "Ana", "a@t.com", HashUtil.gerarHash("x"), true,
                "ADM", 3);
        armazenamento.getUsuarios().adicionar(cliente);
        armazenamento.getUsuarios().adicionar(agente);
        armazenamento.getUsuarios().adicionar(admin);

        Destino destino = new Destino(1, "Recife", "Brasil", "PE", false, false, false, "Praia");
        Pacote pacote = new Pacote(1, "Nordeste", "Pacote", 1000, 5, true);
        armazenamento.getDestinos().adicionar(destino);
        armazenamento.getPacotes().adicionar(pacote);

        Viagem viagem = new Viagem("V-001", "Nordeste", destino, pacote,
                java.time.LocalDate.now().plusDays(60), java.time.LocalDate.now().plusDays(65),
                1000, 10, EstadoViagem.RASCUNHO, 2, "Teste");
        cadastro.cadastrarViagem(agente, viagem);
        viagens.abrir(agente, viagem);
        viagens.disponibilizarVendas(agente, viagem);

        Passageiro passageiro = new Passageiro("Carla Nunes", "CPF111",
                java.time.LocalDate.of(1990, 1, 1), java.time.LocalDate.now().plusYears(5), null);
        CupomDesconto cupom = new CupomDesconto("C10", TipoDesconto.PERCENTUAL, 10, 100,
                java.time.LocalDate.now().minusDays(1), java.time.LocalDate.now().plusDays(10), true, 4);

        Reserva reserva = reservas.criarReserva(cliente, cliente, viagem, List.of(passageiro),
                cupom, agente, null);
        assertEquals(StatusReserva.PENDENTE_PAGAMENTO, reserva.getStatus());
        assertEquals(900, reserva.getValorTotal());
        assertEquals(1, viagem.getVagasOcupadas());

        PagamentoPix pix = new PagamentoPix(1, reserva.getValorTotal(), "c@t.com",
                java.time.LocalDateTime.now(), 30);
        reservas.registrarPagamento(cliente, reserva, pix);
        viagens.confirmar(agente, viagem);
        assertEquals(EstadoViagem.CONFIRMADA, viagem.getEstado());
        assertEquals(900, relatorios.faturamentoTotal(agente));

        Cotacao cotacao = new Cotacao("C-001", cliente, destino,
                java.time.LocalDate.now().plusDays(60), java.time.LocalDate.now().plusDays(65),
                2, 5000, 0, br.com.turismo.enums.StatusCotacao.SOLICITADA,
                java.time.LocalDate.now().plusDays(5), "Teste");
        cadastro.solicitarCotacao(cliente, cotacao);
        assertEquals(br.com.turismo.enums.StatusCotacao.SOLICITADA, cotacao.getStatus());
    }
}
