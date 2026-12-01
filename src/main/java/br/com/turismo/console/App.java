package br.com.turismo.console;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import br.com.turismo.dominio.Administrador;
import br.com.turismo.dominio.Agente;
import br.com.turismo.dominio.Avaliacao;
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
import br.com.turismo.dominio.Reserva;
import br.com.turismo.dominio.Usuario;
import br.com.turismo.dominio.Viagem;
import br.com.turismo.enums.Perfil;
import br.com.turismo.enums.EstadoViagem;
import br.com.turismo.enums.StatusCotacao;
import br.com.turismo.enums.StatusReserva;
import br.com.turismo.enums.TipoDesconto;
import br.com.turismo.enums.TipoDocumento;
import br.com.turismo.excecoes.RegraNegocioException;
import br.com.turismo.persistencia.Armazenamento;
import br.com.turismo.servicos.AutenticacaoService;
import br.com.turismo.servicos.CadastroService;
import br.com.turismo.servicos.CotacaoService;
import br.com.turismo.servicos.RelatorioService;
import br.com.turismo.servicos.ReservaService;
import br.com.turismo.servicos.ViagemService;
import br.com.turismo.util.Formatador;

public class App {

    private final Console console;
    private final Armazenamento armazenamento;
    private final AutenticacaoService autenticacaoService;
    private final CadastroService cadastroService;
    private final ViagemService viagemService;
    private final ReservaService reservaService;
    private final RelatorioService relatorioService;
    private final CotacaoService cotacaoService;
    private Usuario usuarioAtual;

    public App(Console console, Armazenamento armazenamento) {
        this.console = console;
        this.armazenamento = armazenamento;
        this.autenticacaoService = new AutenticacaoService(armazenamento);
        this.cadastroService = new CadastroService(armazenamento, autenticacaoService);
        this.reservaService = new ReservaService(armazenamento, autenticacaoService);
        this.viagemService = new ViagemService(armazenamento, autenticacaoService, reservaService);
        this.relatorioService = new RelatorioService(armazenamento, autenticacaoService);
        this.cotacaoService = new CotacaoService(armazenamento, autenticacaoService, cadastroService);
    }

    public static void main(String[] argumentos) {
        Path pastaDados = argumentos.length > 0
                ? Paths.get(argumentos[0])
                : Paths.get("dados");

        Scanner scanner = new Scanner(System.in);
        Console console = new Console(scanner);
        Armazenamento armazenamento = new Armazenamento(pastaDados);

        try {
            java.nio.file.Files.createDirectories(pastaDados);
            armazenamento.carregar();
            DadosIniciais.semear(armazenamento);
        } catch (java.io.IOException | RegraNegocioException e) {
            console.erro(new RegraNegocioException("Nao foi possivel preparar a pasta de dados: " + e.getMessage()));
            System.out.println("Verifique as permissoes da pasta " + pastaDados.toAbsolutePath());
            return;
        }

        new App(console, armazenamento).executar();
    }

    public void executar() {
        console.titulo("TURISMOVIAGENS - Sistema de Gestao de Viagens");
        System.out.println("Agencia de viagens com controle de vagas, cotacoes, pagamentos e reembolsos.");

        int expiradas = reservaService.expirarReservasPendentes();
        if (expiradas > 0) {
            console.sucesso(expiradas + " reserva(s) pendente(s) expirada(s) por falta de pagamento.");
            persistir();
        }

        while (true) {
            try {
                if (usuarioAtual == null) {
                    telaLogin();
                } else {
                    switch (usuarioAtual.perfil()) {
                        case ADMINISTRADOR:
                            menuAdministrador();
                            break;
                        case AGENTE:
                            menuAgente();
                            break;
                        default:
                            menuCliente();
                            break;
                    }
                }
            } catch (FimDeEntradaException e) {
                System.out.println("\nEncerrando o sistema.");
                return;
            }
        }
    }

    private void telaLogin() {
        console.titulo("Login");
        String email = console.texto("E-mail: ");
        String senha = console.texto("Senha: ");

        try {
            usuarioAtual = autenticacaoService.autenticar(email, senha);
            console.sucesso("Bem-vindo(a), " + usuarioAtual.getNome() + "! Perfil: " + usuarioAtual.perfil());
            console.pausar();
        } catch (RegraNegocioException e) {
            console.erro(e);
            console.pausar();
        }
    }

    private void logout() {
        console.sucesso("Sessao encerrada para " + usuarioAtual.getNome());
        usuarioAtual = null;
    }

    private void persistir() {
        try {
            armazenamento.salvar();
        } catch (RegraNegocioException e) {
            console.erro(e);
        }
    }

    private void menuAdministrador() {
        while (usuarioAtual != null) {
            console.titulo("Menu do Administrador - " + usuarioAtual.getNome());
            System.out.println("1. Gerenciar usuarios");
            System.out.println("2. Gerenciar destinos");
            System.out.println("3. Gerenciar pacotes");
            System.out.println("4. Gerenciar viagens");
            System.out.println("5. Gerenciar cupons");
            System.out.println("6. Consultar reservas");
            System.out.println("7. Consultar cotacoes");
            System.out.println("8. Relatorios");
            System.out.println("9. Aprovar venda acima da alcada");
            System.out.println("10. Processar reservas expiradas");
            System.out.println("0. Sair (logout)");

            int opcao = console.inteiro("Opcao: ", 0, 10);
            try {
                switch (opcao) {
                    case 1 -> menuUsuarios();
                    case 2 -> menuDestinos();
                    case 3 -> menuPacotes();
                    case 4 -> menuViagens();
                    case 5 -> menuCupons();
                    case 6 -> listarReservas();
                    case 7 -> listarCotacoes();
                    case 8 -> relatorios();
                    case 9 -> aprovarVendaAcimaAlcada();
                    case 10 -> processarReservasExpiradas();
                    case 0 -> logout();
                    default -> System.out.println("Opcao invalida.");
                }
            } catch (RegraNegocioException e) {
                console.erro(e);
            }
            if (opcao != 0) {
                persistir();
                console.pausar();
            }
        }
    }

    private void menuAgente() {
        while (usuarioAtual != null) {
            console.titulo("Menu do Agente - " + usuarioAtual.getNome());
            System.out.println("1. Cadastrar viagem");
            System.out.println("2. Abrir viagem (RASCUNHO -> ABERTA)");
            System.out.println("3. Disponibilizar vendas (ABERTA -> EM_VENDAS)");
            System.out.println("4. Confirmar viagem");
            System.out.println("5. Iniciar viagem");
            System.out.println("6. Concluir viagem");
            System.out.println("7. Cancelar viagem");
            System.out.println("8. Reagendar viagem");
            System.out.println("9. Registrar reserva para cliente");
            System.out.println("10. Registrar pagamento");
            System.out.println("11. Emitir passagem");
            System.out.println("12. Analisar cotacao");
            System.out.println("13. Aprovar ou recusar cotacao");
            System.out.println("14. Converter cotacao em viagem");
            System.out.println("15. Consultar minhas viagens");
            System.out.println("16. Relatorio de vendas");
            System.out.println("17. Processar reservas expiradas");
            System.out.println("18. Gerenciar destinos");
            System.out.println("19. Gerenciar pacotes");
            System.out.println("20. Gerenciar cupons");
            System.out.println("21. Gerenciar viagens (alterar/excluir)");
            System.out.println("0. Sair (logout)");

            int opcao = console.inteiro("Opcao: ", 0, 21);
            try {
                switch (opcao) {
                    case 1 -> cadastrarViagem();
                    case 2 -> transicionarViagem("abrir", "Abertura");
                    case 3 -> disponibilizarVendas();
                    case 4 -> confirmarViagem();
                    case 5 -> iniciarViagem();
                    case 6 -> concluirViagem();
                    case 7 -> cancelarViagem();
                    case 8 -> reagendarViagem();
                    case 9 -> registrarReserva();
                    case 10 -> registrarPagamento();
                    case 11 -> emitirPassagem();
                    case 12 -> analisarCotacao();
                    case 13 -> aprovarOuRecusarCotacao();
                    case 14 -> converterCotacao();
                    case 15 -> listarMinhasViagens();
                    case 16 -> relatorios();
                    case 17 -> processarReservasExpiradas();
                    case 18 -> menuDestinos();
                    case 19 -> menuPacotes();
                    case 20 -> menuCupons();
                    case 21 -> menuViagens();
                    case 0 -> logout();
                    default -> System.out.println("Opcao invalida.");
                }
            } catch (RegraNegocioException e) {
                console.erro(e);
            }
            if (opcao != 0) {
                persistir();
                console.pausar();
            }
        }
    }

    private void menuCliente() {
        while (usuarioAtual != null) {
            console.titulo("Menu do Cliente - " + usuarioAtual.getNome());
            System.out.println("1. Ver viagens a venda");
            System.out.println("2. Fazer reserva");
            System.out.println("3. Pagar reserva");
            System.out.println("4. Cancelar reserva");
            System.out.println("5. Minhas reservas");
            System.out.println("6. Solicitar cotacao");
            System.out.println("7. Avaliar viagem");
            System.out.println("0. Sair (logout)");

            int opcao = console.inteiro("Opcao: ", 0, 7);
            try {
                switch (opcao) {
                    case 1 -> listarViagens();
                    case 2 -> registrarReserva();
                    case 3 -> registrarPagamento();
                    case 4 -> cancelarReserva();
                    case 5 -> minhasReservas();
                    case 6 -> solicitarCotacao();
                    case 7 -> avaliarViagem();
                    case 0 -> logout();
                    default -> System.out.println("Opcao invalida.");
                }
            } catch (RegraNegocioException e) {
                console.erro(e);
            }
            if (opcao != 0) {
                persistir();
                console.pausar();
            }
        }
    }

    private void menuUsuarios() {
        console.titulo("Usuarios cadastrados");
        for (Usuario usuario : cadastroService.listarUsuarios()) {
            System.out.println(usuario.getId() + " | " + usuario.perfil() + " | " + usuario.getNome()
                    + " | " + usuario.getEmail() + " | ativo=" + usuario.isAtivo());
        }
        System.out.println();
        System.out.println("1. Cadastrar cliente");
        System.out.println("2. Cadastrar agente");
        System.out.println("3. Cadastrar administrador");
        System.out.println("4. Alterar dados de usuario");
        System.out.println("5. Desativar usuario");
        System.out.println("6. Ativar usuario");
        System.out.println("7. Excluir usuario");
        System.out.println("0. Voltar");
        int opcao = console.inteiro("Opcao: ", 0, 7);

        switch (opcao) {
            case 1 -> {
                String nome = console.texto("Nome: ");
                String email = console.texto("E-mail: ");
                String senha = console.texto("Senha: ");
                String cpf = console.texto("CPF: ");
                String telefone = console.texto("Telefone: ");
                LeitorData helper = new LeitorData();
                LocalDate dataNascimento = helper.ler(console, "Data de nascimento (AAAA-MM-DD): ");
                int limite = console.inteiro("Limite de reservas porvez: ", 1, 20);
                Cliente cliente = new Cliente(proximoIdUsuarios(), nome, email,
                        senha, true, cpf, telefone, TipoDocumento.CPF, cpf,
                        dataNascimento, limite);
                cadastroService.cadastrarCliente(usuarioAtual, cliente);
                console.sucesso("Cliente cadastrado com sucesso.");
            }
            case 2 -> {
                String nome = console.texto("Nome: ");
                String email = console.texto("E-mail: ");
                String senha = console.texto("Senha: ");
                String matricula = console.texto("Matricula: ");
                double comissao = console.decimal("Percentual de comissao: ", 0);
                double limite = console.decimal("Alcada de venda (R$): ", 0);
                Agente agente = new Agente(proximoIdUsuarios(), nome, email,
                        senha, true, matricula, comissao, LocalDate.now(), limite);
                cadastroService.cadastrarAgente(usuarioAtual, agente);
                console.sucesso("Agente cadastrado com sucesso.");
            }
            case 3 -> {
                String nome = console.texto("Nome: ");
                String email = console.texto("E-mail: ");
                String senha = console.texto("Senha: ");
                String codigo = console.texto("Codigo interno: ");
                int nivel = console.inteiro("Nivel de acesso (1-5): ", 1, 5);
                Administrador admin = new Administrador(proximoIdUsuarios(),
                        nome, email, senha, true, codigo, nivel);
                cadastroService.cadastrarAdministrador(usuarioAtual, admin);
                console.sucesso("Administrador cadastrado com sucesso.");
            }
            case 4 -> {
                int id = console.inteiro("ID do usuario: ");
                Usuario alvo = cadastroService.buscarUsuario(id);
                String nome = textoOuAtual("Nome", alvo.getNome());
                String email = textoOuAtual("E-mail", alvo.getEmail());
                cadastroService.alterarUsuario(usuarioAtual, id, nome, email);
                console.sucesso("Dados do usuario atualizados.");
            }
            case 5 -> {
                int id = console.inteiro("ID do usuario: ");
                cadastroService.desativarUsuario(usuarioAtual, id);
                console.sucesso("Usuario desativado.");
            }
            case 6 -> {
                int id = console.inteiro("ID do usuario: ");
                cadastroService.ativarUsuario(usuarioAtual, id);
                console.sucesso("Usuario ativado.");
            }
            case 7 -> {
                int id = console.inteiro("ID do usuario: ");
                if (console.confirma("Confirma a exclusao do usuario " + id + "?")) {
                    cadastroService.excluirUsuario(usuarioAtual, id);
                    console.sucesso("Usuario excluido.");
                }
            }
            default -> {
                // voltar
            }
        }
    }

    private void menuDestinos() {
        while (true) {
            console.titulo("Gerenciar destinos");
            System.out.println("1. Cadastrar destino");
            System.out.println("2. Alterar destino");
            System.out.println("3. Excluir destino");
            System.out.println("4. Listar destinos");
            System.out.println("0. Voltar");
            int opcao = console.inteiro("Opcao: ", 0, 4);
            try {
                switch (opcao) {
                    case 1 -> cadastrarDestino();
                    case 2 -> alterarDestino();
                    case 3 -> excluirDestino();
                    case 4 -> listarDestinosCadastrados();
                    case 0 -> {
                        return;
                    }
                    default -> System.out.println("Opcao invalida.");
                }
            } catch (RegraNegocioException e) {
                console.erro(e);
            }
            if (opcao != 0) {
                persistir();
                console.pausar();
            }
        }
    }

    private void alterarDestino() {
        listarDestinosCadastrados();
        int id = console.inteiro("ID do destino: ");
        Destino atual = destinoPorId(id);
        String nome = textoOuAtual("Nome", atual.getNome());
        String pais = textoOuAtual("Pais", atual.getPais());
        String estado = textoOuAtual("Estado", atual.getEstado());
        boolean internacional = confirmaOuAtual("Destino internacional?", atual.isInternacional());
        boolean visto = confirmaOuAtual("Exige visto?", atual.isExigirVisto());
        boolean alerta = confirmaOuAtual("Possui alerta de seguranca?", atual.isAlertaSeguranca());
        String descricao = textoOuAtual("Descricao", atual.getDescricao());
        Destino dados = new Destino(id, nome, pais, estado, internacional, visto, alerta, descricao);
        cadastroService.alterarDestino(usuarioAtual, dados);
        console.sucesso("Destino atualizado.");
    }

    private void excluirDestino() {
        listarDestinosCadastrados();
        int id = console.inteiro("ID do destino: ");
        if (console.confirma("Confirma a exclusao do destino " + id + "?")) {
            cadastroService.excluirDestino(usuarioAtual, id);
            console.sucesso("Destino excluido.");
        }
    }

    private void menuPacotes() {
        while (true) {
            console.titulo("Gerenciar pacotes");
            System.out.println("1. Cadastrar pacote");
            System.out.println("2. Alterar pacote");
            System.out.println("3. Excluir pacote");
            System.out.println("4. Listar pacotes");
            System.out.println("0. Voltar");
            int opcao = console.inteiro("Opcao: ", 0, 4);
            try {
                switch (opcao) {
                    case 1 -> cadastrarPacote();
                    case 2 -> alterarPacote();
                    case 3 -> excluirPacote();
                    case 4 -> listarPacotesCadastrados();
                    case 0 -> {
                        return;
                    }
                    default -> System.out.println("Opcao invalida.");
                }
            } catch (RegraNegocioException e) {
                console.erro(e);
            }
            if (opcao != 0) {
                persistir();
                console.pausar();
            }
        }
    }

    private void alterarPacote() {
        listarPacotesCadastrados();
        int id = console.inteiro("ID do pacote: ");
        Pacote atual = pacotePorId(id);
        String nome = textoOuAtual("Nome", atual.getNome());
        String descricao = textoOuAtual("Descricao", atual.getDescricao());
        int dias = inteiroOuAtual("Numero de dias", atual.getDias(), 1, 60);
        double preco = decimalOuAtual("Preco base (R$)", atual.getPrecoBase(), 0.01);
        boolean seguro = confirmaOuAtual("Inclui seguro viagem?", atual.isSeguroViagem());
        Pacote dados = new Pacote(id, nome, descricao, preco, dias, seguro);
        cadastroService.alterarPacote(usuarioAtual, dados);
        console.sucesso("Pacote atualizado.");
    }

    private void excluirPacote() {
        listarPacotesCadastrados();
        int id = console.inteiro("ID do pacote: ");
        if (console.confirma("Confirma a exclusao do pacote " + id + "?")) {
            cadastroService.excluirPacote(usuarioAtual, id);
            console.sucesso("Pacote excluido.");
        }
    }

    private void menuViagens() {
        while (true) {
            console.titulo("Gerenciar viagens");
            System.out.println("1. Cadastrar viagem");
            System.out.println("2. Alterar viagem");
            System.out.println("3. Excluir viagem");
            System.out.println("4. Listar viagens");
            System.out.println("0. Voltar");
            int opcao = console.inteiro("Opcao: ", 0, 4);
            try {
                switch (opcao) {
                    case 1 -> cadastrarViagem();
                    case 2 -> alterarViagem();
                    case 3 -> excluirViagem();
                    case 4 -> listarViagens();
                    case 0 -> {
                        return;
                    }
                    default -> System.out.println("Opcao invalida.");
                }
            } catch (RegraNegocioException e) {
                console.erro(e);
            }
            if (opcao != 0) {
                persistir();
                console.pausar();
            }
        }
    }

    private void alterarViagem() {
        listarViagens();
        String codigo = console.texto("Codigo da viagem: ");
        Viagem atual = viagemService.buscarPorCodigo(codigo);
        String titulo = textoOuAtual("Titulo", atual.getTitulo());
        double preco = decimalOuAtual("Preco base por pessoa (R$)", atual.getPrecoBase(), 0.01);
        int capacidade = inteiroOuAtual("Capacidade", atual.getCapacidade(), 1, 500);
        String observacoes = textoOuAtual("Observacoes", atual.getObservacoes());
        cadastroService.alterarViagem(usuarioAtual, codigo, titulo, preco, capacidade, observacoes);
        console.sucesso("Viagem atualizada.");
    }

    private void excluirViagem() {
        listarViagens();
        String codigo = console.texto("Codigo da viagem: ");
        if (console.confirma("Confirma a exclusao da viagem " + codigo + "?")) {
            cadastroService.excluirViagem(usuarioAtual, codigo);
            console.sucesso("Viagem excluida.");
        }
    }

    private void menuCupons() {
        while (true) {
            console.titulo("Gerenciar cupons");
            System.out.println("1. Cadastrar cupom");
            System.out.println("2. Excluir cupom");
            System.out.println("3. Listar cupons");
            System.out.println("0. Voltar");
            int opcao = console.inteiro("Opcao: ", 0, 3);
            try {
                switch (opcao) {
                    case 1 -> cadastrarCupom();
                    case 2 -> excluirCupom();
                    case 3 -> listarCupons();
                    case 0 -> {
                        return;
                    }
                    default -> System.out.println("Opcao invalida.");
                }
            } catch (RegraNegocioException e) {
                console.erro(e);
            }
            if (opcao != 0) {
                persistir();
                console.pausar();
            }
        }
    }

    private void excluirCupom() {
        listarCupons();
        String codigo = console.texto("Codigo do cupom: ");
        if (console.confirma("Confirma a exclusao do cupom " + codigo + "?")) {
            cadastroService.excluirCupom(usuarioAtual, codigo);
            console.sucesso("Cupom excluido.");
        }
    }

    private void listarCupons() {
        console.titulo("Cupons cadastrados");
        for (CupomDesconto cupom : armazenamento.getCupons().todos()) {
            System.out.println(cupom.getCodigo() + " | " + cupom.getTipo()
                    + " | valor " + cupom.getValor()
                    + " | minimo " + cupom.getValorMinimo()
                    + " | ate " + cupom.getValidoAte()
                    + " | ativo=" + cupom.isAtivo());
        }
    }

    private void cadastrarDestino() {
        String nome = console.texto("Nome do destino: ");
        String pais = console.texto("Pais: ");
        String estado = console.texto("Estado (vazio para exterior): ");
        boolean internacional = console.confirma("Destino internacional?");
        boolean visto = console.confirma("Exige visto?");
        boolean alerta = console.confirma("Possui alerta de seguranca?");
        String descricao = console.texto("Descricao: ");
        Destino destino = new Destino(proximoIdDestinos(), nome, pais, estado,
                internacional, visto, alerta, descricao);
        cadastroService.cadastrarDestino(usuarioAtual, destino);
        console.sucesso("Destino cadastrado.");
    }

    private void cadastrarPacote() {
        String nome = console.texto("Nome do pacote: ");
        String descricao = console.texto("Descricao: ");
        int dias = console.inteiro("Numero de dias: ", 1, 60);
        double preco = console.decimal("Preco base (R$): ", 0);
        boolean seguro = console.confirma("Inclui seguro viagem?");
        Pacote pacote = new Pacote(proximoIdPacotes(), nome, descricao, preco, dias, seguro);
        cadastroService.cadastrarPacote(usuarioAtual, pacote);
        console.sucesso("Pacote cadastrado.");
    }

    private void cadastrarViagem() {
        listarViagensCadastradas();
        System.out.println();
        listarPacotesCadastrados();
        System.out.println();
        listarDestinosCadastrados();
        System.out.println();

        String codigo = proximoCodigoViagem();
        String titulo = console.texto("Titulo da viagem: ");
        int destinoId = console.inteiro("ID do destino: ");
        int pacoteId = console.inteiro("ID do pacote: ");
        LeitorData helper = new LeitorData();
        LocalDate partida = helper.ler(console, "Data de partida (AAAA-MM-DD): ");
        LocalDate retorno = helper.ler(console, "Data de retorno (AAAA-MM-DD): ");
        double preco = console.decimal("Preco base por pessoa (R$): ", 0);
        int capacidade = console.inteiro("Capacidade (vagas): ", 1, 500);
        String observacoes = console.texto("Observacoes: ");

        Destino destino = destinoPorId(destinoId);
        Pacote pacote = pacotePorId(pacoteId);

        Integer agenteId = usuarioAtual instanceof Agente agente ? agente.getId() : null;
        Viagem viagem = new Viagem(codigo, titulo, destino, pacote, partida, retorno,
                preco, capacidade, EstadoViagem.RASCUNHO, agenteId, observacoes);
        cadastroService.cadastrarViagem(usuarioAtual, viagem);
        console.sucesso("Viagem " + codigo + " cadastrada em RASCUNHO.");
    }

    private void cadastrarCupom() {
        String codigo = console.texto("Codigo do cupom: ");
        boolean percentual = console.confirma("Desconto percentual (s) ou valor fixo (n)?");
        TipoDesconto tipo = percentual
                ? TipoDesconto.PERCENTUAL
                : TipoDesconto.VALOR_FIXO;
        double valor = console.decimal("Valor do desconto: ", 0);
        double minimo = console.decimal("Valor minimo da compra: ", 0);
        LeitorData helper = new LeitorData();
        LocalDate validoDe = helper.ler(console, "Valido de (AAAA-MM-DD): ");
        LocalDate validoAte = helper.ler(console, "Valido ate (AAAA-MM-DD): ");
        int maxPassageiros = console.inteiro("Maximo de passageiros: ", 1, 50);
        CupomDesconto cupom = new CupomDesconto(codigo, tipo, valor, minimo, validoDe,
                validoAte, true, maxPassageiros);
        cadastroService.cadastrarCupom(usuarioAtual, cupom);
        console.sucesso("Cupom cadastrado.");
    }

    private void transicionarViagem(String acao, String rotulo) {
        String codigo = console.texto("Codigo da viagem: ");
        Viagem viagem = viagemService.buscarPorCodigo(codigo);
        switch (acao) {
            case "abrir" -> viagemService.abrir(usuarioAtual, viagem);
            case "concluir" -> viagemService.concluir(usuarioAtual, viagem);
            default -> throw new RegraNegocioException("Acao nao suportada.");
        }
        console.sucesso(rotulo + " realizada na viagem " + viagem.getCodigo());
    }

    private void disponibilizarVendas() {
        String codigo = console.texto("Codigo da viagem: ");
        Viagem viagem = viagemService.buscarPorCodigo(codigo);
        viagemService.disponibilizarVendas(usuarioAtual, viagem);
        console.sucesso("Vendas disponibilizadas na viagem " + viagem.getCodigo() + ".");
    }

    private void aprovarOuRecusarCotacao() {
        listarCotacoes();
        String codigo = console.texto("Codigo da cotacao: ");
        System.out.println("1. Aprovar");
        System.out.println("2. Recusar");
        int opcao = console.inteiro("Opcao: ", 1, 2);
        if (opcao == 1) {
            cadastroService.aprovarCotacao(usuarioAtual, codigo);
            console.sucesso("Cotacao " + codigo + " aprovada.");
        } else {
            cadastroService.recusarCotacao(usuarioAtual, codigo);
            console.sucesso("Cotacao " + codigo + " recusada.");
        }
    }

    private void processarReservasExpiradas() {
        int expiradas = reservaService.expirarReservasPendentes(usuarioAtual);
        if (expiradas == 0) {
            console.sucesso("Nenhuma reserva pendente vencida.");
        } else {
            console.sucesso(expiradas + " reserva(s) expirada(s) e vaga(s) liberada(s).");
        }
    }

    private void confirmarViagem() {
        String codigo = console.texto("Codigo da viagem: ");
        Viagem viagem = viagemService.buscarPorCodigo(codigo);
        viagemService.confirmar(usuarioAtual, viagem);
        console.sucesso("Viagem " + viagem.getCodigo() + " confirmada.");
    }

    private void iniciarViagem() {
        String codigo = console.texto("Codigo da viagem: ");
        Viagem viagem = viagemService.buscarPorCodigo(codigo);
        viagemService.iniciar(usuarioAtual, viagem);
        console.sucesso("Viagem " + viagem.getCodigo() + " iniciada.");
    }

    private void concluirViagem() {
        String codigo = console.texto("Codigo da viagem: ");
        Viagem viagem = viagemService.buscarPorCodigo(codigo);
        viagemService.concluir(usuarioAtual, viagem);
        console.sucesso("Viagem " + viagem.getCodigo() + " concluida.");
    }

    private void cancelarViagem() {
        String codigo = console.texto("Codigo da viagem: ");
        Viagem viagem = viagemService.buscarPorCodigo(codigo);
        viagemService.cancelar(usuarioAtual, viagem);
        console.sucesso("Viagem " + viagem.getCodigo() + " cancelada.");
    }

    private void reagendarViagem() {
        String codigo = console.texto("Codigo da viagem: ");
        Viagem viagem = viagemService.buscarPorCodigo(codigo);
        LeitorData helper = new LeitorData();
        LocalDate partida = helper.ler(console, "Nova data de partida (AAAA-MM-DD): ");
        LocalDate retorno = helper.ler(console, "Nova data de retorno (AAAA-MM-DD): ");
        viagemService.reagendar(usuarioAtual, viagem, partida, retorno);
        console.sucesso("Viagem reagendada.");
    }

    private void registrarReserva() {
        listarViagensEmVendas();
        System.out.println();

        Cliente cliente = usuarioAtual instanceof Cliente c ? c : selecionarCliente();
        String codigoViagem = console.texto("Codigo da viagem: ");
        Viagem viagem = viagemService.buscarPorCodigo(codigoViagem);

        int quantidade = console.inteiro("Quantidade de passageiros: ", 1, 20);
        String cupomCodigo = console.texto("Cupom (vazio para nenhum): ");
        CupomDesconto cupom = cupomCodigo.isBlank() ? null : cotacaoService.cupomPorCodigo(cupomCodigo);

        List<Passageiro> passageiros = new java.util.ArrayList<>();
        for (int i = 1; i <= quantidade; i++) {
            console.titulo("Passageiro " + i + " de " + quantidade);
            String nome = console.texto("Nome: ");
            String documento = console.texto("Documento: ");
            LeitorData helper = new LeitorData();
            LocalDate nascimento = helper.ler(console, "Data de nascimento (AAAA-MM-DD): ");
            LocalDate validade = helper.ler(console, "Validade do documento (AAAA-MM-DD): ");
            String responsavel = console.texto("Responsavel (vazio se maior de 18): ");
            passageiros.add(new Passageiro(nome, documento, nascimento,
                    validade, responsavel.isBlank() ? null : responsavel));
        }

        Agente agente = usuarioAtual instanceof Agente a ? a : null;
        Administrador aprovador = null;
        double total = viagem.getPrecoBase() * quantidade;
        if (agente != null && !agente.podeVender(total)) {
            System.out.println("Valor acima da alcada do agente. Escolha o administrador aprovador:");
            for (Usuario usuario : cadastroService.listarUsuarios()) {
                if (usuario instanceof Administrador administrador) {
                    System.out.println(administrador.getId() + " | " + administrador.getNome());
                }
            }
            int id = console.inteiro("ID do administrador: ");
            for (Usuario usuario : cadastroService.listarUsuarios()) {
                if (usuario instanceof Administrador administrador && administrador.getId() == id) {
                    aprovador = administrador;
                }
            }
        }

        Reserva reserva = reservaService.criarReserva(usuarioAtual, cliente, viagem,
                passageiros, cupom, agente, aprovador);
        console.sucesso("Reserva " + reserva.getCodigo() + " criada. Total: "
                + Formatador.moeda(reserva.getValorTotal()));
        System.out.println("Pagamento pendente. Limite para pagamento: "
                + Formatador.dataHora(reserva.getDataLimitePagamento()));
    }

    private void registrarPagamento() {
        String codigo = console.texto("Codigo da reserva: ");
        Reserva reserva = reservaService.buscarPorCodigo(codigo);
        System.out.println("Valor a pagar: " + Formatador.moeda(reserva.getValorTotal()));
        System.out.println("1. Cartao de credito");
        System.out.println("2. Pix");
        System.out.println("3. Boleto");
        System.out.println("4. Dinheiro");
        int forma = console.inteiro("Forma de pagamento: ", 1, 4);

        Pagamento pagamento = switch (forma) {
            case 1 -> {
                String bandeira = console.texto("Bandeira: ");
                String numero = console.texto("Numero (mascarado): ");
                int parcelas = console.inteiro("Parcelas: ", 1, 12);
                double juros = console.decimal("Juros por parcela (%): ", 0);
                yield new PagamentoCartao(
                        armazenamento.getPagamentos().quantidade() + 1, reserva.getValorTotal(),
                        bandeira, numero, parcelas, juros);
            }
            case 2 -> {
                String chave = console.texto("Chave Pix: ");
                yield new PagamentoPix(
                        armazenamento.getPagamentos().quantidade() + 1, reserva.getValorTotal(),
                        chave, java.time.LocalDateTime.now(), 30);
            }
            case 3 -> {
                String linha = console.texto("Linha digitavel: ");
                LeitorData helper = new LeitorData();
                LocalDate vencimento = helper.ler(console, "Vencimento (AAAA-MM-DD): ");
                yield new PagamentoBoleto(
                        armazenamento.getPagamentos().quantidade() + 1, reserva.getValorTotal(),
                        linha, vencimento, 0.5);
            }
            default -> {
                double recebido = console.decimal("Valor recebido (R$): ", 0);
                int parcelas = console.inteiro("Parcelas (1 a 3): ", 1, 3);
                yield new PagamentoDinheiro(
                        armazenamento.getPagamentos().quantidade() + 1, reserva.getValorTotal(),
                        recebido, parcelas);
            }
        };

        reservaService.registrarPagamento(usuarioAtual, reserva, pagamento);
        console.sucesso("Pagamento aprovado. Reserva " + reserva.getCodigo() + " esta PAGA.");
    }

    private void emitirPassagem() {
        String codigo = console.texto("Codigo da reserva: ");
        Reserva reserva = reservaService.buscarPorCodigo(codigo);
        if (reserva.getStatus() != StatusReserva.PAGA) {
            throw new RegraNegocioException("Somente reservas pagas podem gerar passagem");
        }
        console.titulo("Passagem - Reserva " + reserva.getCodigo());
        System.out.println("Cliente: " + reserva.getCliente().getNome());
        System.out.println("Viagem: " + reserva.getViagem().getTitulo()
                + " (" + reserva.getViagem().getCodigo() + ")");
        System.out.println("Partida: " + Formatador.data(reserva.getViagem().getDataPartida()));
        System.out.println("Retorno: " + Formatador.data(reserva.getViagem().getDataRetorno()));
        System.out.println("Destino: " + reserva.getViagem().getDestino().rotulo());
        System.out.println();
        System.out.println("Passageiros:");
        for (Passageiro passageiro : reserva.getPassageiros()) {
            System.out.println("- " + passageiro.getNome() + " | doc " + passageiro.getDocumento());
        }
        System.out.println();
        System.out.println("Total pago: " + Formatador.moeda(reserva.getValorTotal()));
    }

    private void cancelarReserva() {
        String codigo = console.texto("Codigo da reserva: ");
        Reserva reserva = reservaService.buscarPorCodigo(codigo);
        System.out.println("Politica aplicavel: " + reservaService.politicaPara(reserva).descricao());
        double reembolso = reservaService.cancelar(usuarioAtual, reserva);
        console.sucesso("Reserva cancelada. Reembolso: " + Formatador.moeda(reembolso));
    }

    private void avaliarViagem() {
        String codigo = console.texto("Codigo da viagem: ");
        Viagem viagem = viagemService.buscarPorCodigo(codigo);
        int nota = console.inteiro("Nota (1 a 5): ", 1, 5);
        String comentario = console.texto("Comentario: ");
        Cliente cliente = usuarioAtual instanceof Cliente c ? c : selecionarCliente();
        Avaliacao avaliacao = relatorioService.registrarAvaliacao(
                usuarioAtual, cliente, viagem, nota, comentario);
        console.sucesso("Avaliacao " + avaliacao.getId() + " registrada.");
    }

    private void solicitarCotacao() {
        listarDestinosCadastrados();
        System.out.println();
        int destinoId = console.inteiro("ID do destino: ");
        Destino destino = destinoPorId(destinoId);
        LeitorData helper = new LeitorData();
        LocalDate partida = helper.ler(console, "Data desejada de partida (AAAA-MM-DD): ");
        LocalDate retorno = helper.ler(console, "Data desejada de retorno (AAAA-MM-DD): ");
        int pessoas = console.inteiro("Numero de pessoas: ", 1, 20);
        double orcamento = console.decimal("Orcamento maximo (R$): ", 0);
        String observacoes = console.texto("Observacoes: ");

        Cliente cliente = usuarioAtual instanceof Cliente c ? c : selecionarCliente();
        String codigo = "C-" + String.format("%03d", armazenamento.getCotacoes().quantidade() + 1);
        Cotacao cotacao = new Cotacao(codigo, cliente, destino,
                partida, retorno, pessoas, orcamento, 0,
                StatusCotacao.SOLICITADA, LocalDate.now().plusDays(10), observacoes);
        cadastroService.solicitarCotacao(usuarioAtual, cotacao);
        console.sucesso("Cotacao " + codigo + " registrada. Um agente retornara com a proposta.");
    }

    private void analisarCotacao() {
        listarCotacoes();
        System.out.println();
        String codigo = console.texto("Codigo da cotacao: ");
        double valor = console.decimal("Valor estimado para o pacote (R$): ", 0);
        cadastroService.analisarCotacao(usuarioAtual, codigo, valor);
        cadastroService.enviarCotacao(usuarioAtual, codigo);
        console.sucesso("Cotacao analisada e enviada ao cliente.");
    }

    private void converterCotacao() {
        listarPacotesCadastrados();
        System.out.println();
        String codigoCotacao = console.texto("Codigo da cotacao: ");
        int pacoteId = console.inteiro("ID do pacote: ");
        Agente agente = usuarioAtual instanceof Agente a ? a : null;
        if (agente == null) {
            throw new RegraNegocioException("Somente agentes convertem cotacoes em viagens");
        }
        Cotacao cotacao = null;
        for (Cotacao c : cadastroService.listarCotacoes()) {
            if (c.getCodigo().equalsIgnoreCase(codigoCotacao.trim())) {
                cotacao = c;
            }
        }
        if (cotacao == null) {
            throw new RegraNegocioException("Cotacao " + codigoCotacao + " nao encontrada");
        }
        Viagem viagem = cotacaoService.converterEmViagem(agente, cotacao, pacotePorId(pacoteId));
        console.sucesso("Viagem " + viagem.getCodigo() + " gerada a partir da cotacao.");
    }

    private void aprovarVendaAcimaAlcada() {
        System.out.println("Agentes cadastrados e suas alcadas:");
        for (Usuario usuario : cadastroService.listarUsuarios()) {
            if (usuario instanceof Agente agente) {
                System.out.println(agente.getId() + " | " + agente.getNome()
                        + " | alcada " + Formatador.moeda(agente.getLimiteVenda()));
            }
        }
        System.out.println();
        System.out.println("Administradores autorizados a aprovar:");
        for (Usuario usuario : cadastroService.listarUsuarios()) {
            if (usuario instanceof Administrador administrador) {
                System.out.println(administrador.getId() + " | " + administrador.getNome()
                        + " | nivel " + administrador.getNivelAcesso());
            }
        }
    }

    private void relatorios() {
        console.titulo("Relatorio de vendas por viagem");
        relatorioService.vendasPorViagem(usuarioAtual).forEach((codigo, total) ->
                System.out.println(codigo + " | " + Formatador.moeda(total)));
        console.titulo("Comissoes por agente");
        relatorioService.comissoesPorAgente(usuarioAtual).forEach((nome, total) ->
                System.out.println(nome + " | " + Formatador.moeda(total)));
        console.titulo("Faturamento total");
        System.out.println(Formatador.moeda(relatorioService.faturamentoTotal(usuarioAtual)));
        console.titulo("Ocupacao media das viagens");
        System.out.println(viagemService.ocupacaoMedia() + "%");
    }

    private void listarViagens() {
        console.titulo("Viagens cadastradas");
        for (Viagem viagem : cadastroService.listarViagens()) {
            System.out.println(viagem.getCodigo() + " | " + viagem.getTitulo()
                    + " | " + viagem.getEstado()
                    + " | vagas " + viagem.getVagasOcupadas() + "/" + viagem.getCapacidade()
                    + " | " + Formatador.moeda(viagem.getPrecoBase())
                    + " | partida " + Formatador.data(viagem.getDataPartida()));
        }
    }

    private void listarViagensEmVendas() {
        System.out.println("Viagens em vendas:");
        for (Viagem viagem : viagemService.vendasAbertas()) {
            System.out.println(viagem.getCodigo() + " | " + viagem.getTitulo()
                    + " | vagas disponiveis " + viagem.vagasDisponiveis()
                    + " | " + Formatador.moeda(viagem.getPrecoBase()));
        }
    }

    private void listarMinhasViagens() {
        console.titulo("Minhas viagens");
        for (Viagem viagem : viagemService.viagensDoAgente(usuarioAtual)) {
            System.out.println(viagem.getCodigo() + " | " + viagem.getTitulo() + " | " + viagem.getEstado());
        }
    }

    private void listarReservas() {
        console.titulo("Reservas");
        for (Reserva reserva : reservaService.listarReservas()) {
            System.out.println(reserva.getCodigo() + " | " + reserva.getCliente().getNome()
                    + " | " + reserva.getViagem().getCodigo()
                    + " | " + reserva.getStatus()
                    + " | " + Formatador.moeda(reserva.getValorTotal()));
        }
    }

    private void minhasReservas() {
        console.titulo("Minhas reservas");
        Cliente cliente = usuarioAtual instanceof Cliente c ? c : selecionarCliente();
        for (Reserva reserva : reservaService.reservasDoCliente(cliente)) {
            System.out.println(reserva.getCodigo() + " | " + reserva.getViagem().getTitulo()
                    + " | " + reserva.getStatus()
                    + " | " + Formatador.moeda(reserva.getValorTotal()));
        }
    }

    private void listarCotacoes() {
        console.titulo("Cotacoes");
        for (Cotacao cotacao : cadastroService.listarCotacoes()) {
            System.out.println(cotacao.getCodigo() + " | " + cotacao.getCliente().getNome()
                    + " | " + cotacao.getDestino().getNome()
                    + " | " + cotacao.getStatus()
                    + " | " + Formatador.moeda(cotacao.getValorEstimado()));
        }
    }

    private void listarViagensCadastradas() {
        System.out.println("Viagens cadastradas:");
        for (Viagem viagem : cadastroService.listarViagens()) {
            System.out.println(viagem.getCodigo() + " | " + viagem.getTitulo() + " | " + viagem.getEstado());
        }
    }

    private void listarPacotesCadastrados() {
        System.out.println("Pacotes cadastrados:");
        for (Pacote pacote : armazenamento.getPacotes().todos()) {
            System.out.println(pacote.getId() + " | " + pacote.getNome()
                    + " | " + pacote.getDias() + " dias"
                    + " | " + Formatador.moeda(pacote.getPrecoBase()));
        }
    }

    private void listarDestinosCadastrados() {
        System.out.println("Destinos cadastrados:");
        for (Destino destino : armazenamento.getDestinos().todos()) {
            System.out.println(destino.getId() + " | " + destino.getNome()
                    + " | internacional=" + destino.isInternacional()
                    + " | alerta=" + destino.isAlertaSeguranca());
        }
    }

    private Cliente selecionarCliente() {
        System.out.println("Clientes cadastrados:");
        for (Usuario usuario : cadastroService.listarUsuarios()) {
            if (usuario instanceof Cliente cliente) {
                System.out.println(cliente.getId() + " | " + cliente.getNome()
                        + " | limite " + cliente.getLimiteReservas());
            }
        }
        int id = console.inteiro("ID do cliente: ");
        return relatorioService.buscarCliente(id);
    }

    private Destino destinoPorId(int id) {
        for (Destino destino : armazenamento.getDestinos().todos()) {
            if (destino.getId() == id) {
                return destino;
            }
        }
        throw new RegraNegocioException("Destino " + id + " nao encontrado");
    }

    private Pacote pacotePorId(int id) {
        for (Pacote pacote : armazenamento.getPacotes().todos()) {
            if (pacote.getId() == id) {
                return pacote;
            }
        }
        throw new RegraNegocioException("Pacote " + id + " nao encontrado");
    }

    private int proximoIdUsuarios() {
        return cadastroService.listarUsuarios().stream()
                .mapToInt(Usuario::getId)
                .max()
                .orElse(0) + 1;
    }

    private int proximoIdDestinos() {
        return armazenamento.getDestinos().todos().stream()
                .mapToInt(Destino::getId)
                .max()
                .orElse(0) + 1;
    }

    private int proximoIdPacotes() {
        return armazenamento.getPacotes().todos().stream()
                .mapToInt(Pacote::getId)
                .max()
                .orElse(0) + 1;
    }

    private String proximoCodigoViagem() {
        long maior = 0;
        for (Viagem viagem : armazenamento.getViagens().todos()) {
            String codigo = viagem.getCodigo();
            if (codigo != null && codigo.matches("V-\\d+")) {
                maior = Math.max(maior, Long.parseLong(codigo.substring(2)));
            }
        }
        return "V-" + String.format("%03d", maior + 1);
    }

    private String textoOuAtual(String rotulo, String atual) {
        String valor = console.texto(rotulo + " [" + atual + "]: ");
        return valor.isEmpty() ? atual : valor;
    }

    private int inteiroOuAtual(String rotulo, int atual, int minimo, int maximo) {
        while (true) {
            String valor = console.texto(rotulo + " [" + atual + "]: ");
            if (valor.isEmpty()) {
                return atual;
            }
            try {
                int numero = Integer.parseInt(valor);
                if (numero >= minimo && numero <= maximo) {
                    return numero;
                }
            } catch (NumberFormatException e) {
                // cai na mensagem abaixo
            }
            System.out.println("Informe um valor entre " + minimo + " e " + maximo + ".");
        }
    }

    private double decimalOuAtual(String rotulo, double atual, double minimo) {
        while (true) {
            String valor = console.texto(rotulo + " [" + Formatador.moeda(atual) + "]: ");
            if (valor.isEmpty()) {
                return atual;
            }
            try {
                double numero = Double.parseDouble(valor.replace(",", "."));
                if (numero >= minimo) {
                    return numero;
                }
            } catch (NumberFormatException e) {
                // cai na mensagem abaixo
            }
            System.out.println("O valor deve ser maior ou igual a " + minimo + ".");
        }
    }

    private boolean confirmaOuAtual(String rotulo, boolean atual) {
        while (true) {
            String valor = console.texto(rotulo + " (s/n) [" + (atual ? "s" : "n") + "]: ").toLowerCase();
            if (valor.isEmpty()) {
                return atual;
            }
            if (valor.equals("s") || valor.equals("sim") || valor.equals("y") || valor.equals("yes")) {
                return true;
            }
            if (valor.equals("n") || valor.equals("nao") || valor.equals("não") || valor.equals("no")) {
                return false;
            }
            System.out.println("Responda com s ou n.");
        }
    }
}
