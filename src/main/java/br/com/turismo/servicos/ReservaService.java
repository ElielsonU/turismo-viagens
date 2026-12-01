package br.com.turismo.servicos;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import br.com.turismo.dominio.Administrador;
import br.com.turismo.dominio.Agente;
import br.com.turismo.dominio.Cliente;
import br.com.turismo.dominio.CupomDesconto;
import br.com.turismo.dominio.Destino;
import br.com.turismo.dominio.Pagamento;
import br.com.turismo.dominio.Passageiro;
import br.com.turismo.dominio.PoliticaCancelamento;
import br.com.turismo.dominio.PoliticaReembolsoIntegral;
import br.com.turismo.dominio.PoliticaReembolsoParcial;
import br.com.turismo.dominio.PoliticaSemReembolso;
import br.com.turismo.dominio.Reserva;
import br.com.turismo.dominio.Usuario;
import br.com.turismo.dominio.Viagem;
import br.com.turismo.enums.Acao;
import br.com.turismo.enums.StatusPagamento;
import br.com.turismo.enums.StatusReserva;
import br.com.turismo.excecoes.DocumentoInvalidoException;
import br.com.turismo.excecoes.OperacaoNaoPermitidaException;
import br.com.turismo.excecoes.RegraNegocioException;
import br.com.turismo.excecoes.RegistroNaoEncontradoException;
import br.com.turismo.excecoes.VagaIndisponivelException;
import br.com.turismo.persistencia.Armazenamento;

public class ReservaService {

    private static final int DIAS_VALIDADE_PIX = 30;

    private final Armazenamento armazenamento;
    private final AutenticacaoService autenticacao;

    public ReservaService(Armazenamento armazenamento, AutenticacaoService autenticacao) {
        this.armazenamento = armazenamento;
        this.autenticacao = autenticacao;
    }

    public Reserva criarReserva(Usuario autor, Cliente cliente, Viagem viagem,
                                List<Passageiro> passageiros, CupomDesconto cupom,
                                Agente agente, Administrador aprovador) {
        autenticacao.exigirPermissao(autor, Acao.CRIAR_RESERVA);
        if (autor instanceof Cliente logado && logado.getId() != cliente.getId()) {
            throw new OperacaoNaoPermitidaException(
                    "Um cliente so pode criar reservas para si mesmo");
        }

        if (!viagem.estaVendendo()) {
            throw new RegraNegocioException(
                    "A viagem " + viagem.getCodigo() + " nao esta em vendas (estado " + viagem.getEstado() + ")");
        }
        if (passageiros.isEmpty()) {
            throw new RegraNegocioException("A reserva exige ao menos um passageiro");
        }
        if (!cliente.podeReservar(passageiros.size())) {
            throw new RegraNegocioException(
                    "O cliente " + cliente.getNome() + " pode reservar ate " + cliente.getLimiteReservas() + " pessoa(s)");
        }

        validarDocumentos(passageiros, viagem);
        validarMenores(passageiros);

        double subtotal = viagem.getPrecoBase() * passageiros.size();
        double desconto = 0;

        if (cupom != null) {
            cupom.validar(LocalDate.now(), subtotal, passageiros.size());
            desconto = cupom.calcularDesconto(subtotal);
        } else if (passageiros.size() >= 3) {
            desconto = subtotal * 0.05;
        }

        double total = subtotal - desconto;

        if (agente != null && !agente.podeVender(total)) {
            if (aprovador == null || !aprovador.podeAprovarVendaAcimaDe(total, agente.getLimiteVenda())) {
                throw new RegraNegocioException(
                        "Venda acima da alcada do agente (" + agente.getLimiteVenda() + ") exige aprovacao do administrador");
            }
        }

        viagem.reservarVaga(passageiros.size());

        String codigo = "R-" + System.currentTimeMillis();
        Reserva reserva = new Reserva(codigo, cliente, viagem, passageiros.size(),
                viagem.getPrecoBase(), total, desconto, StatusReserva.PENDENTE_PAGAMENTO,
                LocalDateTime.now(), LocalDateTime.now().plusDays(3));
        reserva.setCupom(cupom);

        for (Passageiro passageiro : passageiros) {
            passageiro.setReservaCodigo(codigo);
            reserva.adicionarPassageiro(passageiro);
            armazenamento.getPassageiros().adicionar(passageiro);
        }

        reserva.registrarTransacao("Reserva criada", autor.getNome(), null, reserva.getStatus());
        armazenamento.getReservas().adicionar(reserva);
        return reserva;
    }

    public Reserva registrarPagamento(Usuario autor, Reserva reserva, Pagamento pagamento) {
        autenticacao.exigirPermissao(autor, Acao.REGISTRAR_PAGAMENTO);
        exigirDonoDaReserva(autor, reserva);

        if (reserva.getStatus() != StatusReserva.PENDENTE_PAGAMENTO) {
            throw new RegraNegocioException(
                    "A reserva " + reserva.getCodigo() + " nao esta pendente de pagamento");
        }

        StatusReserva anterior = reserva.getStatus();
        pagamento.setValor(reserva.getValorTotal());
        pagamento.processar();

        if (pagamento.getStatus() != StatusPagamento.APROVADO) {
            throw new RegraNegocioException("Pagamento nao aprovado: " + pagamento.getObservacao());
        }

        armazenamento.getPagamentos().adicionar(pagamento);
        reserva.registrarPagamento(pagamento);
        reserva.pagar();
        reserva.registrarTransacao("Pagamento aprovado via " + pagamento.forma(), autor.getNome(),
                anterior, reserva.getStatus());
        return reserva;
    }

    public double cancelar(Usuario autor, Reserva reserva) {
        autenticacao.exigirPermissao(autor, Acao.CANCELAR_RESERVA);
        exigirDonoDaReserva(autor, reserva);

        if (reserva.getStatus() == StatusReserva.CANCELADA
                || reserva.getStatus() == StatusReserva.REEMBOLSADA
                || reserva.getStatus() == StatusReserva.EXPIRADA) {
            throw new RegraNegocioException("A reserva " + reserva.getCodigo() + " ja esta encerrada");
        }

        StatusReserva anterior = reserva.getStatus();
        PoliticaCancelamento politica = politicaPara(reserva);
        double reembolso = reserva.valorReembolso(politica, LocalDate.now());

        if (reserva.getStatus() == StatusReserva.PAGA) {
            if (reembolso > 0) {
                reserva.getPagamento().reembolsar();
                reserva.reembolsar();
                reserva.getViagem().liberarVaga(reserva.getQuantidade());
            } else {
                reserva.cancelar();
                reserva.getViagem().liberarVaga(reserva.getQuantidade());
            }
        } else {
            reserva.cancelar();
            reserva.getViagem().liberarVaga(reserva.getQuantidade());
        }

        reserva.registrarTransacao(
                "Cancelada com " + politica.getNome() + ", reembolso de " + reembolso,
                autor.getNome(), anterior, reserva.getStatus());
        return reembolso;
    }

    public int expirarReservasPendentes(Usuario autor) {
        autenticacao.exigirPermissao(autor, Acao.GERIR_VIAGENS);
        return expirarReservasPendentes();
    }

    public int expirarReservasPendentes() {
        int expiradas = 0;
        LocalDateTime agora = LocalDateTime.now();
        for (Reserva reserva : armazenamento.getReservas().todos()) {
            if (!reserva.expirada(agora)) {
                continue;
            }
            if (reserva.getPagamento() != null && reserva.getPagamento().aprovado()) {
                if (reserva.getStatus() == StatusReserva.PENDENTE_PAGAMENTO) {
                    StatusReserva anterior = reserva.getStatus();
                    reserva.pagar();
                    reserva.registrarTransacao("Pagamento aprovado recuperado na inicializacao",
                            "Sistema", anterior, reserva.getStatus());
                }
                continue;
            }
            StatusReserva anterior = reserva.getStatus();
            reserva.expirar();
            reserva.getViagem().liberarVaga(reserva.getQuantidade());
            reserva.registrarTransacao("Reserva expirada por falta de pagamento", "Sistema",
                    anterior, reserva.getStatus());
            expiradas++;
        }
        return expiradas;
    }

    public PoliticaCancelamento politicaPara(Reserva reserva) {
        int dias = reserva.getViagem().diasAtePartida(LocalDate.now());
        if (dias >= 30) {
            return new PoliticaReembolsoIntegral();
        }
        if (dias >= 15) {
            return new PoliticaReembolsoParcial();
        }
        return new PoliticaSemReembolso();
    }

    public List<Reserva> reservasDoCliente(Cliente cliente) {
        return armazenamento.getReservas().todos().stream()
                .filter(reserva -> reserva.getCliente().getId() == cliente.getId())
                .toList();
    }

    public List<Reserva> listarReservas() {
        return armazenamento.getReservas().todos();
    }

    public Reserva buscarPorCodigo(String codigo) {
        for (Reserva reserva : armazenamento.getReservas().todos()) {
            if (reserva.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return reserva;
            }
        }
        throw new RegistroNaoEncontradoException("Reserva " + codigo + " nao encontrada");
    }

    public void validarDocumentos(List<Passageiro> passageiros, Viagem viagem) {
        validarDocumentos(passageiros, viagem.getDestino(), viagem.getDataRetorno());
    }

    public void validarDocumentos(List<Passageiro> passageiros, Destino destino, LocalDate dataRetorno) {
        if (!destino.isInternacional()) {
            return;
        }
        LocalDate limite = dataRetorno.plusMonths(6);
        for (Passageiro passageiro : passageiros) {
            if (!passageiro.documentoValidoAte(limite)) {
                throw new DocumentoInvalidoException(
                        "Documento de " + passageiro.getNome() + " deve ser valido ate " + limite
                                + " para destino internacional");
            }
        }
    }

    private void exigirDonoDaReserva(Usuario autor, Reserva reserva) {
        if (autor instanceof Cliente logado && reserva.getCliente().getId() != logado.getId()) {
            throw new OperacaoNaoPermitidaException(
                    "Um cliente so pode movimentar as proprias reservas");
        }
    }

    private void validarMenores(List<Passageiro> passageiros) {
        for (Passageiro passageiro : passageiros) {
            if (passageiro.ehMenorDeIdade() && !passageiro.temResponsavel()) {
                throw new RegraNegocioException(
                        "O passageiro " + passageiro.getNome() + " e menor de 18 e exige responsavel informado");
            }
        }
    }
}
