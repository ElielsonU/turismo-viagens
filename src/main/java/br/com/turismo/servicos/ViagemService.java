package br.com.turismo.servicos;

import java.time.LocalDate;
import java.util.List;

import br.com.turismo.dominio.Reserva;
import br.com.turismo.dominio.Usuario;
import br.com.turismo.dominio.Viagem;
import br.com.turismo.enums.Acao;
import br.com.turismo.enums.EstadoViagem;
import br.com.turismo.enums.StatusReserva;
import br.com.turismo.excecoes.RegraNegocioException;
import br.com.turismo.excecoes.RegistroNaoEncontradoException;
import br.com.turismo.persistencia.Armazenamento;

public class ViagemService {

    private final Armazenamento armazenamento;
    private final AutenticacaoService autenticacao;
    private final ReservaService reservaService;

    public ViagemService(Armazenamento armazenamento, AutenticacaoService autenticacao) {
        this(armazenamento, autenticacao, new ReservaService(armazenamento, autenticacao));
    }

    public ViagemService(Armazenamento armazenamento, AutenticacaoService autenticacao,
                         ReservaService reservaService) {
        this.armazenamento = armazenamento;
        this.autenticacao = autenticacao;
        this.reservaService = reservaService;
    }

    public void abrir(Usuario autor, Viagem viagem) {
        autenticacao.exigirPermissao(autor, Acao.GERIR_VIAGENS);
        viagem.abrir();
    }

    public void disponibilizarVendas(Usuario autor, Viagem viagem) {
        autenticacao.exigirPermissao(autor, Acao.GERIR_VIAGENS);
        viagem.disponibilizarVendas();
    }

    public void confirmar(Usuario autor, Viagem viagem) {
        autenticacao.exigirPermissao(autor, Acao.GERIR_VIAGENS);

        List<Reserva> reservas = reservasDa(viagem);
        long reservasPagas = reservas.stream()
                .filter(reserva -> reserva.getStatus() == StatusReserva.PAGA)
                .count();

        if (reservasPagas == 0) {
            throw new RegraNegocioException(
                    "A viagem " + viagem.getCodigo() + " exige ao menos uma reserva paga para ser confirmada");
        }
        viagem.confirmar();
    }

    public void iniciar(Usuario autor, Viagem viagem) {
        autenticacao.exigirPermissao(autor, Acao.GERIR_VIAGENS);

        List<Reserva> reservas = reservasDa(viagem);
        long pendentes = reservas.stream()
                .filter(reserva -> reserva.getStatus() == StatusReserva.PENDENTE_PAGAMENTO)
                .count();

        if (pendentes > 0) {
            throw new RegraNegocioException(
                    "A viagem " + viagem.getCodigo() + " nao pode iniciar com " + pendentes + " reserva(s) pendente(s)");
        }
        viagem.iniciar();
    }

    public void concluir(Usuario autor, Viagem viagem) {
        autenticacao.exigirPermissao(autor, Acao.GERIR_VIAGENS);
        viagem.concluir();
    }

    public void cancelar(Usuario autor, Viagem viagem) {
        autenticacao.exigirPermissao(autor, Acao.GERIR_VIAGENS);
        List<Reserva> reservas = reservasDa(viagem);
        viagem.cancelar();
        for (Reserva reserva : reservas) {
            StatusReserva statusOriginal = reserva.getStatus();
            boolean vagaJaLiberada = statusOriginal == StatusReserva.CANCELADA
                    || statusOriginal == StatusReserva.REEMBOLSADA
                    || statusOriginal == StatusReserva.EXPIRADA;

            if (statusOriginal == StatusReserva.PENDENTE_PAGAMENTO) {
                reserva.expirar();
                reserva.registrarTransacao("Viagem cancelada", autor.getNome(),
                        statusOriginal, reserva.getStatus());
            } else if (statusOriginal == StatusReserva.PAGA) {
                reserva.registrarTransacao("Viagem cancelada; reserva paga aguardando reembolso",
                        autor.getNome(), statusOriginal, statusOriginal);
            }

            if (!vagaJaLiberada) {
                viagem.liberarVaga(reserva.getQuantidade());
            }
        }
    }

    public void reagendar(Usuario autor, Viagem viagem, LocalDate novaPartida, LocalDate novoRetorno) {
        autenticacao.exigirPermissao(autor, Acao.GERIR_VIAGENS);
        if (!novoRetorno.isAfter(novaPartida)) {
            throw new RegraNegocioException("A data de retorno deve ser posterior a partida");
        }

        List<Reserva> reservas = reservasDa(viagem);
        for (Reserva reserva : reservas) {
            reservaService.validarDocumentos(reserva.getPassageiros(), viagem.getDestino(), novoRetorno);
        }

        viagem.reagendar(novaPartida, novoRetorno);
        for (Reserva reserva : reservas) {
            reserva.registrarTransacao("Viagem reagendada para " + novaPartida, autor.getNome(),
                    reserva.getStatus(), reserva.getStatus());
        }
    }

    public List<Viagem> vendasAbertas() {
        return armazenamento.getViagens().todos().stream()
                .filter(Viagem::estaVendendo)
                .toList();
    }

    public List<Viagem> viagensDoAgente(Usuario autor) {
        return armazenamento.getViagens().todos().stream()
                .filter(viagem -> viagem.getAgenteResponsavelId() != null
                        && viagem.getAgenteResponsavelId() == autor.getId())
                .toList();
    }

    public Viagem buscarPorCodigo(String codigo) {
        for (Viagem viagem : armazenamento.getViagens().todos()) {
            if (viagem.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return viagem;
            }
        }
        throw new RegistroNaoEncontradoException("Viagem " + codigo + " nao encontrada");
    }

    public List<Reserva> reservasDa(Viagem viagem) {
        return armazenamento.getReservas().todos().stream()
                .filter(reserva -> reserva.getViagem().getCodigo().equals(viagem.getCodigo()))
                .toList();
    }

    public long ocupacaoMedia() {
        List<Viagem> viagens = armazenamento.getViagens().todos();
        if (viagens.isEmpty()) {
            return 0;
        }
        return viagens.stream()
                .mapToLong(v -> v.getCapacidade() == 0 ? 0 : (v.getVagasOcupadas() * 100L) / v.getCapacidade())
                .sum() / viagens.size();
    }

    public boolean podeIniciar(EstadoViagem estado) {
        return estado == EstadoViagem.CONFIRMADA;
    }
}
