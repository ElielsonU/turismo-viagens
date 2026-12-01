package br.com.turismo.persistencia;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import br.com.turismo.dominio.Administrador;
import br.com.turismo.dominio.Agente;
import br.com.turismo.dominio.Atividade;
import br.com.turismo.dominio.Avaliacao;
import br.com.turismo.dominio.Cliente;
import br.com.turismo.dominio.Cotacao;
import br.com.turismo.dominio.CupomDesconto;
import br.com.turismo.dominio.Destino;
import br.com.turismo.dominio.Hospedagem;
import br.com.turismo.dominio.Pacote;
import br.com.turismo.dominio.Pagamento;
import br.com.turismo.dominio.PagamentoBoleto;
import br.com.turismo.dominio.PagamentoCartao;
import br.com.turismo.dominio.PagamentoDinheiro;
import br.com.turismo.dominio.PagamentoPix;
import br.com.turismo.dominio.Passageiro;
import br.com.turismo.dominio.Reserva;
import br.com.turismo.dominio.TransacaoReserva;
import br.com.turismo.dominio.Usuario;
import br.com.turismo.dominio.Viagem;
import br.com.turismo.dominio.Voo;
import br.com.turismo.enums.EstadoViagem;
import br.com.turismo.enums.StatusCotacao;
import br.com.turismo.enums.StatusPagamento;
import br.com.turismo.enums.StatusReserva;
import br.com.turismo.enums.TipoDesconto;
import br.com.turismo.enums.TipoDocumento;
import br.com.turismo.excecoes.PersistenciaException;
import br.com.turismo.repositorios.RepositorioCSV;

public class Armazenamento {

    private final RepositorioCSV<Usuario> usuarios;
    private final RepositorioCSV<Destino> destinos;
    private final RepositorioCSV<Pacote> pacotes;
    private final RepositorioCSV<Voo> voos;
    private final RepositorioCSV<Hospedagem> hospedagens;
    private final RepositorioCSV<Atividade> atividades;
    private final RepositorioCSV<Viagem> viagens;
    private final RepositorioCSV<Pagamento> pagamentos;
    private final RepositorioCSV<CupomDesconto> cupons;
    private final RepositorioCSV<Cotacao> cotacoes;
    private final RepositorioCSV<Reserva> reservas;
    private final RepositorioCSV<Passageiro> passageiros;
    private final RepositorioCSV<TransacaoReserva> transacoes;
    private final RepositorioCSV<Avaliacao> avaliacoes;

    public Armazenamento(Path pasta) {
        usuarios = new RepositorioCSV<>(pasta.resolve("usuarios.csv"), this::serializarUsuario, this::desserializarUsuario);
        destinos = new RepositorioCSV<>(pasta.resolve("destinos.csv"), this::serializarDestino, this::desserializarDestino);
        pacotes = new RepositorioCSV<>(pasta.resolve("pacotes.csv"), this::serializarPacote, this::desserializarPacote);
        voos = new RepositorioCSV<>(pasta.resolve("voos.csv"), this::serializarVoo, this::desserializarVoo);
        hospedagens = new RepositorioCSV<>(pasta.resolve("hospedagens.csv"), this::serializarHospedagem, this::desserializarHospedagem);
        atividades = new RepositorioCSV<>(pasta.resolve("atividades.csv"), this::serializarAtividade, this::desserializarAtividade);
        viagens = new RepositorioCSV<>(pasta.resolve("viagens.csv"), this::serializarViagem, this::desserializarViagem);
        pagamentos = new RepositorioCSV<>(pasta.resolve("pagamentos.csv"), this::serializarPagamento, this::desserializarPagamento);
        cupons = new RepositorioCSV<>(pasta.resolve("cupons.csv"), this::serializarCupom, this::desserializarCupom);
        cotacoes = new RepositorioCSV<>(pasta.resolve("cotacoes.csv"), this::serializarCotacao, this::desserializarCotacao);
        reservas = new RepositorioCSV<>(pasta.resolve("reservas.csv"), this::serializarReserva, this::desserializarReserva);
        passageiros = new RepositorioCSV<>(pasta.resolve("passageiros.csv"), this::serializarPassageiro, this::desserializarPassageiro);
        transacoes = new RepositorioCSV<>(pasta.resolve("transacoes.csv"), this::serializarTransacao, this::desserializarTransacao);
        avaliacoes = new RepositorioCSV<>(pasta.resolve("avaliacoes.csv"), this::serializarAvaliacao, this::desserializarAvaliacao);
    }

    public void carregar() {
        destinos.carregar();
        pacotes.carregar();
        voos.carregar();
        hospedagens.carregar();
        atividades.carregar();
        usuarios.carregar();
        viagens.carregar();
        pagamentos.carregar();
        cupons.carregar();
        cotacoes.carregar();
        reservas.carregar();
        passageiros.carregar();
        transacoes.carregar();
        avaliacoes.carregar();
        vincular();
    }

    public void salvar() {
        usuarios.salvar();
        destinos.salvar();
        pacotes.salvar();
        voos.salvar();
        hospedagens.salvar();
        atividades.salvar();
        viagens.salvar();
        pagamentos.salvar();
        cupons.salvar();
        cotacoes.salvar();
        reservas.salvar();
        passageiros.salvar();
        transacoes.salvar();
        avaliacoes.salvar();
    }

    private void vincular() {
        for (Pacote pacote : pacotes.todos()) {
            for (Voo voo : voos.todos()) {
                if (voo.getPacoteId() == pacote.getId()) {
                    pacote.adicionar(voo);
                }
            }
            for (Hospedagem hospedagem : hospedagens.todos()) {
                if (hospedagem.getPacoteId() == pacote.getId()) {
                    pacote.adicionar(hospedagem);
                }
            }
            for (Atividade atividade : atividades.todos()) {
                if (atividade.getPacoteId() == pacote.getId()) {
                    pacote.adicionar(atividade);
                }
            }
        }
        for (Reserva reserva : reservas.todos()) {
            for (Passageiro passageiro : passageiros.todos()) {
                if (passageiro.getReservaCodigo().equals(reserva.getCodigo())) {
                    reserva.adicionarPassageiro(passageiro);
                }
            }
            for (TransacaoReserva transacao : transacoes.todos()) {
                if (transacao.getCodigoReserva().equals(reserva.getCodigo())) {
                    reserva.getTransacoes().add(transacao);
                }
            }
        }
    }

    private List<String> serializarUsuario(Usuario usuario) {
        List<String> campos = new ArrayList<>();
        campos.add(String.valueOf(usuario.getId()));
        campos.add(usuario.perfil().name());
        campos.add(usuario.getNome());
        campos.add(usuario.getEmail());
        campos.add(usuario.getSenha());
        campos.add(String.valueOf(usuario.isAtivo()));
        if (usuario instanceof Cliente cliente) {
            campos.add(cliente.getCpf());
            campos.add(cliente.getTelefone());
            campos.add(cliente.getDocumentoTipo().name());
            campos.add(cliente.getDocumentoNumero());
            campos.add(valorDe(cliente.getDataNascimento()));
            campos.add(String.valueOf(cliente.getLimiteReservas()));
        } else if (usuario instanceof Agente agente) {
            campos.add(agente.getMatricula());
            campos.add(String.valueOf(agente.getPercentualComissao()));
            campos.add(valorDe(agente.getDataAdmissao()));
            campos.add(String.valueOf(agente.getLimiteVenda()));
        } else if (usuario instanceof Administrador administrador) {
            campos.add(administrador.getCodigoInterno());
            campos.add(String.valueOf(administrador.getNivelAcesso()));
        }
        return campos;
    }

    private Usuario desserializarUsuario(List<String> campos) {
        int id = CsvUtil.inteiro(campos, 0, 0);
        String perfil = CsvUtil.campo(campos, 1);
        String nome = CsvUtil.campo(campos, 2);
        String email = CsvUtil.campo(campos, 3);
        String senha = CsvUtil.campo(campos, 4);
        boolean ativo = CsvUtil.logico(campos, 5);

        switch (perfil) {
            case "CLIENTE":
                return new Cliente(id, nome, email, senha, ativo,
                        CsvUtil.campo(campos, 6), CsvUtil.campo(campos, 7),
                        TipoDocumento.valueOf(CsvUtil.campo(campos, 8)), CsvUtil.campo(campos, 9),
                        CsvUtil.data(campos, 10), CsvUtil.inteiro(campos, 11, 4));
            case "AGENTE":
                return new Agente(id, nome, email, senha, ativo,
                        CsvUtil.campo(campos, 6), CsvUtil.decimal(campos, 7, 0),
                        CsvUtil.data(campos, 8), CsvUtil.decimal(campos, 9, 10000));
            default:
                return new Administrador(id, nome, email, senha, ativo,
                        CsvUtil.campo(campos, 6), CsvUtil.inteiro(campos, 7, 1));
        }
    }

    private List<String> serializarDestino(Destino destino) {
        List<String> campos = new ArrayList<>();
        campos.add(String.valueOf(destino.getId()));
        campos.add(destino.getNome());
        campos.add(destino.getPais());
        campos.add(destino.getEstado());
        campos.add(String.valueOf(destino.isInternacional()));
        campos.add(String.valueOf(destino.isExigirVisto()));
        campos.add(String.valueOf(destino.isAlertaSeguranca()));
        campos.add(destino.getDescricao());
        return campos;
    }

    private Destino desserializarDestino(List<String> campos) {
        return new Destino(CsvUtil.inteiro(campos, 0, 0), CsvUtil.campo(campos, 1),
                CsvUtil.campo(campos, 2), CsvUtil.campo(campos, 3),
                CsvUtil.logico(campos, 4), CsvUtil.logico(campos, 5), CsvUtil.logico(campos, 6),
                CsvUtil.campo(campos, 7));
    }

    private List<String> serializarPacote(Pacote pacote) {
        List<String> campos = new ArrayList<>();
        campos.add(String.valueOf(pacote.getId()));
        campos.add(pacote.getNome());
        campos.add(pacote.getDescricao());
        campos.add(String.valueOf(pacote.getPrecoBase()));
        campos.add(String.valueOf(pacote.getDias()));
        campos.add(String.valueOf(pacote.isSeguroViagem()));
        return campos;
    }

    private Pacote desserializarPacote(List<String> campos) {
        return new Pacote(CsvUtil.inteiro(campos, 0, 0), CsvUtil.campo(campos, 1),
                CsvUtil.campo(campos, 2), CsvUtil.decimal(campos, 3, 0),
                CsvUtil.inteiro(campos, 4, 1), CsvUtil.logico(campos, 5));
    }

    private List<String> serializarVoo(Voo voo) {
        List<String> campos = new ArrayList<>();
        campos.add(String.valueOf(voo.getId()));
        campos.add(String.valueOf(voo.getPacoteId()));
        campos.add(voo.getCompanhia());
        campos.add(voo.getNumeroVoo());
        campos.add(voo.getOrigem());
        campos.add(voo.getDestinoAeroporto());
        campos.add(valorDe(voo.getSaida()));
        campos.add(valorDe(voo.getChegada()));
        campos.add(voo.getClasse());
        campos.add(String.valueOf(voo.getPreco()));
        return campos;
    }

    private Voo desserializarVoo(List<String> campos) {
        return new Voo(CsvUtil.inteiro(campos, 0, 0), CsvUtil.campo(campos, 2),
                CsvUtil.campo(campos, 3), CsvUtil.campo(campos, 4), CsvUtil.campo(campos, 5),
                CsvUtil.dataHora(campos, 6), CsvUtil.dataHora(campos, 7),
                CsvUtil.campo(campos, 8), CsvUtil.decimal(campos, 9, 0));
    }

    private List<String> serializarHospedagem(Hospedagem hospedagem) {
        List<String> campos = new ArrayList<>();
        campos.add(String.valueOf(hospedagem.getId()));
        campos.add(String.valueOf(hospedagem.getPacoteId()));
        campos.add(hospedagem.getHotel());
        campos.add(hospedagem.getCategoria());
        campos.add(hospedagem.getTipoQuarto());
        campos.add(String.valueOf(hospedagem.getDiarias()));
        campos.add(String.valueOf(hospedagem.isCafeDaManha()));
        campos.add(String.valueOf(hospedagem.getPrecoDiaria()));
        return campos;
    }

    private Hospedagem desserializarHospedagem(List<String> campos) {
        return new Hospedagem(CsvUtil.inteiro(campos, 0, 0), CsvUtil.campo(campos, 2),
                CsvUtil.campo(campos, 3), CsvUtil.campo(campos, 4), CsvUtil.inteiro(campos, 5, 1),
                CsvUtil.logico(campos, 6), CsvUtil.decimal(campos, 7, 0));
    }

    private List<String> serializarAtividade(Atividade atividade) {
        List<String> campos = new ArrayList<>();
        campos.add(String.valueOf(atividade.getId()));
        campos.add(String.valueOf(atividade.getPacoteId()));
        campos.add(atividade.getNome());
        campos.add(atividade.getDescricao());
        campos.add(String.valueOf(atividade.getDia()));
        campos.add(atividade.getHorario() == null ? "" : atividade.getHorario().toString());
        campos.add(String.valueOf(atividade.getDuracaoHoras()));
        campos.add(atividade.getLocal());
        campos.add(String.valueOf(atividade.getPreco()));
        return campos;
    }

    private Atividade desserializarAtividade(List<String> campos) {
        String horario = CsvUtil.campo(campos, 5);
        return new Atividade(CsvUtil.inteiro(campos, 0, 0), CsvUtil.campo(campos, 2),
                CsvUtil.campo(campos, 3), CsvUtil.inteiro(campos, 4, 1),
                horario.isEmpty() ? null : LocalTime.parse(horario),
                CsvUtil.inteiro(campos, 6, 1), CsvUtil.campo(campos, 7),
                CsvUtil.decimal(campos, 8, 0));
    }

    private List<String> serializarViagem(Viagem viagem) {
        List<String> campos = new ArrayList<>();
        campos.add(viagem.getCodigo());
        campos.add(viagem.getTitulo());
        campos.add(String.valueOf(viagem.getDestino().getId()));
        campos.add(String.valueOf(viagem.getPacote().getId()));
        campos.add(valorDe(viagem.getDataPartida()));
        campos.add(valorDe(viagem.getDataRetorno()));
        campos.add(String.valueOf(viagem.getPrecoBase()));
        campos.add(String.valueOf(viagem.getCapacidade()));
        campos.add(String.valueOf(viagem.getVagasOcupadas()));
        campos.add(viagem.getEstado().name());
        campos.add(viagem.getAgenteResponsavelId() == null ? "" : String.valueOf(viagem.getAgenteResponsavelId()));
        campos.add(viagem.getObservacoes());
        return campos;
    }

    private Viagem desserializarViagem(List<String> campos) {
        int destinoId = CsvUtil.inteiro(campos, 2, 0);
        int pacoteId = CsvUtil.inteiro(campos, 3, 0);
        String agente = CsvUtil.campo(campos, 10);
        Viagem viagem = new Viagem(CsvUtil.campo(campos, 0), CsvUtil.campo(campos, 1),
                buscarDestino(destinoId), buscarPacote(pacoteId),
                CsvUtil.data(campos, 4), CsvUtil.data(campos, 5),
                CsvUtil.decimal(campos, 6, 0), CsvUtil.inteiro(campos, 7, 0),
                EstadoViagem.valueOf(CsvUtil.campo(campos, 9)),
                agente.isEmpty() ? null : Integer.parseInt(agente),
                CsvUtil.campo(campos, 11));
        viagem.setVagasOcupadas(CsvUtil.inteiro(campos, 8, 0));
        return viagem;
    }

    private List<String> serializarPagamento(Pagamento pagamento) {
        List<String> campos = new ArrayList<>();
        campos.add(String.valueOf(pagamento.getId()));
        campos.add(pagamento.forma());
        campos.add(String.valueOf(pagamento.getValor()));
        campos.add(pagamento.getStatus().name());
        campos.add(valorDe(pagamento.getDataPagamento()));
        campos.add(pagamento.getObservacao());
        if (pagamento instanceof PagamentoCartao cartao) {
            campos.add(cartao.getBandeira());
            campos.add(cartao.getNumeroMascarado());
            campos.add(String.valueOf(cartao.getParcelas()));
            campos.add(String.valueOf(cartao.getJurosPorParcela()));
        } else if (pagamento instanceof PagamentoPix pix) {
            campos.add(pix.getChave());
            campos.add(valorDe(pix.getGeradoEm()));
            campos.add(String.valueOf(pix.getValidadeMinutos()));
        } else if (pagamento instanceof PagamentoBoleto boleto) {
            campos.add(boleto.getLinhaDigitavel());
            campos.add(valorDe(boleto.getVencimento()));
            campos.add(String.valueOf(boleto.getJurosDiario()));
        } else if (pagamento instanceof PagamentoDinheiro dinheiro) {
            campos.add(String.valueOf(dinheiro.getValorRecebido()));
            campos.add(String.valueOf(dinheiro.getParcelas()));
        }
        return campos;
    }

    private Pagamento desserializarPagamento(List<String> campos) {
        int id = CsvUtil.inteiro(campos, 0, 0);
        double valor = CsvUtil.decimal(campos, 2, 0);
        String forma = CsvUtil.campo(campos, 1);
        Pagamento pagamento;
        switch (forma) {
            case "CARTAO":
                pagamento = new PagamentoCartao(id, valor, CsvUtil.campo(campos, 6), CsvUtil.campo(campos, 7),
                        CsvUtil.inteiro(campos, 8, 1), CsvUtil.decimal(campos, 9, 0));
                break;
            case "PIX":
                pagamento = new PagamentoPix(id, valor, CsvUtil.campo(campos, 6),
                        CsvUtil.dataHora(campos, 7), CsvUtil.inteiro(campos, 8, 30));
                break;
            case "BOLETO":
                pagamento = new PagamentoBoleto(id, valor, CsvUtil.campo(campos, 6),
                        CsvUtil.data(campos, 7), CsvUtil.decimal(campos, 8, 0));
                break;
            default:
                pagamento = new PagamentoDinheiro(id, valor, CsvUtil.decimal(campos, 6, 0),
                        CsvUtil.inteiro(campos, 7, 1));
                break;
        }
        pagamento.setStatus(StatusPagamento.valueOf(CsvUtil.campo(campos, 3)));
        pagamento.setDataPagamento(CsvUtil.dataHora(campos, 4));
        pagamento.setObservacao(CsvUtil.campo(campos, 5));
        return pagamento;
    }

    private List<String> serializarCupom(CupomDesconto cupom) {
        List<String> campos = new ArrayList<>();
        campos.add(cupom.getCodigo());
        campos.add(cupom.getTipo().name());
        campos.add(String.valueOf(cupom.getValor()));
        campos.add(String.valueOf(cupom.getValorMinimo()));
        campos.add(valorDe(cupom.getValidoDe()));
        campos.add(valorDe(cupom.getValidoAte()));
        campos.add(String.valueOf(cupom.isAtivo()));
        campos.add(String.valueOf(cupom.getMaxPassageiros()));
        return campos;
    }

    private CupomDesconto desserializarCupom(List<String> campos) {
        return new CupomDesconto(CsvUtil.campo(campos, 0), TipoDesconto.valueOf(CsvUtil.campo(campos, 1)),
                CsvUtil.decimal(campos, 2, 0), CsvUtil.decimal(campos, 3, 0),
                CsvUtil.data(campos, 4), CsvUtil.data(campos, 5),
                CsvUtil.logico(campos, 6), CsvUtil.inteiro(campos, 7, 4));
    }

    private List<String> serializarCotacao(Cotacao cotacao) {
        List<String> campos = new ArrayList<>();
        campos.add(cotacao.getCodigo());
        campos.add(String.valueOf(cotacao.getCliente().getId()));
        campos.add(String.valueOf(cotacao.getDestino().getId()));
        campos.add(valorDe(cotacao.getDataPartida()));
        campos.add(valorDe(cotacao.getDataRetorno()));
        campos.add(String.valueOf(cotacao.getPessoas()));
        campos.add(String.valueOf(cotacao.getOrcamentoMaximo()));
        campos.add(String.valueOf(cotacao.getValorEstimado()));
        campos.add(cotacao.getStatus().name());
        campos.add(valorDe(cotacao.getValidade()));
        campos.add(cotacao.getObservacoes());
        return campos;
    }

    private Cotacao desserializarCotacao(List<String> campos) {
        return new Cotacao(CsvUtil.campo(campos, 0), buscarCliente(CsvUtil.inteiro(campos, 1, 0)),
                buscarDestino(CsvUtil.inteiro(campos, 2, 0)), CsvUtil.data(campos, 3),
                CsvUtil.data(campos, 4), CsvUtil.inteiro(campos, 5, 1),
                CsvUtil.decimal(campos, 6, 0), CsvUtil.decimal(campos, 7, 0),
                StatusCotacao.valueOf(CsvUtil.campo(campos, 8)), CsvUtil.data(campos, 9),
                CsvUtil.campo(campos, 10));
    }

    private List<String> serializarReserva(Reserva reserva) {
        List<String> campos = new ArrayList<>();
        campos.add(reserva.getCodigo());
        campos.add(String.valueOf(reserva.getCliente().getId()));
        campos.add(reserva.getViagem().getCodigo());
        campos.add(String.valueOf(reserva.getQuantidade()));
        campos.add(String.valueOf(reserva.getValorUnitario()));
        campos.add(String.valueOf(reserva.getValorTotal()));
        campos.add(String.valueOf(reserva.getDesconto()));
        campos.add(reserva.getStatus().name());
        campos.add(valorDe(reserva.getDataCriacao()));
        campos.add(valorDe(reserva.getDataLimitePagamento()));
        campos.add(reserva.getCupom() == null ? "" : reserva.getCupom().getCodigo());
        campos.add(reserva.getPagamento() == null ? "" : String.valueOf(reserva.getPagamento().getId()));
        return campos;
    }

    private Reserva desserializarReserva(List<String> campos) {
        String codigo = CsvUtil.campo(campos, 0);
        String cupom = CsvUtil.campo(campos, 10);
        String pagamentoId = CsvUtil.campo(campos, 11);
        Reserva reserva = new Reserva(codigo, buscarCliente(CsvUtil.inteiro(campos, 1, 0)),
                buscarViagem(CsvUtil.campo(campos, 2)), CsvUtil.inteiro(campos, 3, 0),
                CsvUtil.decimal(campos, 4, 0), CsvUtil.decimal(campos, 5, 0),
                CsvUtil.decimal(campos, 6, 0), StatusReserva.valueOf(CsvUtil.campo(campos, 7)),
                CsvUtil.dataHora(campos, 8), CsvUtil.dataHora(campos, 9));
        if (!cupom.isEmpty()) {
            reserva.setCupom(buscarCupom(cupom));
        }
        if (!pagamentoId.isEmpty()) {
            reserva.registrarPagamento(buscarPagamento(Integer.parseInt(pagamentoId)));
        }
        return reserva;
    }

    private List<String> serializarPassageiro(Passageiro passageiro) {
        List<String> campos = new ArrayList<>();
        campos.add(passageiro.getReservaCodigo());
        campos.add(passageiro.getNome());
        campos.add(passageiro.getDocumento());
        campos.add(valorDe(passageiro.getDataNascimento()));
        campos.add(valorDe(passageiro.getValidadeDocumento()));
        campos.add(passageiro.getResponsavel());
        return campos;
    }

    private Passageiro desserializarPassageiro(List<String> campos) {
        Passageiro passageiro = new Passageiro(CsvUtil.campo(campos, 1), CsvUtil.campo(campos, 2),
                CsvUtil.data(campos, 3), CsvUtil.data(campos, 4), CsvUtil.campo(campos, 5));
        passageiro.setReservaCodigo(CsvUtil.campo(campos, 0));
        return passageiro;
    }

    private List<String> serializarTransacao(TransacaoReserva transacao) {
        List<String> campos = new ArrayList<>();
        campos.add(String.valueOf(transacao.getId()));
        campos.add(transacao.getCodigoReserva());
        campos.add(transacao.getDescricao());
        campos.add(transacao.getEstadoAnterior());
        campos.add(transacao.getEstadoAtual());
        campos.add(valorDe(transacao.getDataHora()));
        campos.add(transacao.getResponsavel());
        return campos;
    }

    private TransacaoReserva desserializarTransacao(List<String> campos) {
        return new TransacaoReserva(CsvUtil.inteiro(campos, 0, 0), CsvUtil.campo(campos, 1),
                CsvUtil.campo(campos, 2), CsvUtil.campo(campos, 3), CsvUtil.campo(campos, 4),
                CsvUtil.dataHora(campos, 5), CsvUtil.campo(campos, 6));
    }

    private List<String> serializarAvaliacao(Avaliacao avaliacao) {
        List<String> campos = new ArrayList<>();
        campos.add(String.valueOf(avaliacao.getId()));
        campos.add(String.valueOf(avaliacao.getCliente().getId()));
        campos.add(avaliacao.getViagem().getCodigo());
        campos.add(String.valueOf(avaliacao.getNota()));
        campos.add(avaliacao.getComentario());
        campos.add(valorDe(avaliacao.getData()));
        return campos;
    }

    private Avaliacao desserializarAvaliacao(List<String> campos) {
        return new Avaliacao(CsvUtil.inteiro(campos, 0, 0), buscarCliente(CsvUtil.inteiro(campos, 1, 0)),
                buscarViagem(CsvUtil.campo(campos, 2)), CsvUtil.inteiro(campos, 3, 0),
                CsvUtil.campo(campos, 4), CsvUtil.data(campos, 5));
    }

    private Destino buscarDestino(int id) {
        for (Destino destino : destinos.todos()) {
            if (destino.getId() == id) {
                return destino;
            }
        }
        throw new PersistenciaException("Destino " + id + " nao encontrado nos dados carregados");
    }

    private Pacote buscarPacote(int id) {
        for (Pacote pacote : pacotes.todos()) {
            if (pacote.getId() == id) {
                return pacote;
            }
        }
        throw new PersistenciaException("Pacote " + id + " nao encontrado nos dados carregados");
    }

    private Cliente buscarCliente(int id) {
        for (Usuario usuario : usuarios.todos()) {
            if (usuario instanceof Cliente cliente && cliente.getId() == id) {
                return cliente;
            }
        }
        throw new PersistenciaException("Cliente " + id + " nao encontrado nos dados carregados");
    }

    private Viagem buscarViagem(String codigo) {
        for (Viagem viagem : viagens.todos()) {
            if (viagem.getCodigo().equals(codigo)) {
                return viagem;
            }
        }
        throw new PersistenciaException("Viagem " + codigo + " nao encontrada nos dados carregados");
    }

    private CupomDesconto buscarCupom(String codigo) {
        for (CupomDesconto cupom : cupons.todos()) {
            if (cupom.getCodigo().equals(codigo)) {
                return cupom;
            }
        }
        throw new PersistenciaException("Cupom " + codigo + " nao encontrado nos dados carregados");
    }

    private Pagamento buscarPagamento(int id) {
        for (Pagamento pagamento : pagamentos.todos()) {
            if (pagamento.getId() == id) {
                return pagamento;
            }
        }
        throw new PersistenciaException("Pagamento " + id + " nao encontrado nos dados carregados");
    }

    private static String valorDe(LocalDate valor) {
        return valor == null ? "" : valor.toString();
    }

    private static String valorDe(LocalDateTime valor) {
        return valor == null ? "" : valor.toString();
    }

    public RepositorioCSV<Usuario> getUsuarios() {
        return usuarios;
    }

    public RepositorioCSV<Destino> getDestinos() {
        return destinos;
    }

    public RepositorioCSV<Pacote> getPacotes() {
        return pacotes;
    }

    public RepositorioCSV<Voo> getVoos() {
        return voos;
    }

    public RepositorioCSV<Hospedagem> getHospedagens() {
        return hospedagens;
    }

    public RepositorioCSV<Atividade> getAtividades() {
        return atividades;
    }

    public RepositorioCSV<Viagem> getViagens() {
        return viagens;
    }

    public RepositorioCSV<Pagamento> getPagamentos() {
        return pagamentos;
    }

    public RepositorioCSV<CupomDesconto> getCupons() {
        return cupons;
    }

    public RepositorioCSV<Cotacao> getCotacoes() {
        return cotacoes;
    }

    public RepositorioCSV<Reserva> getReservas() {
        return reservas;
    }

    public RepositorioCSV<Passageiro> getPassageiros() {
        return passageiros;
    }

    public RepositorioCSV<TransacaoReserva> getTransacoes() {
        return transacoes;
    }

    public RepositorioCSV<Avaliacao> getAvaliacoes() {
        return avaliacoes;
    }

    public Optional<Usuario> buscarUsuarioPorEmail(String email) {
        return usuarios.todos().stream().filter(u -> u.getEmail().equalsIgnoreCase(email)).findFirst();
    }
}
