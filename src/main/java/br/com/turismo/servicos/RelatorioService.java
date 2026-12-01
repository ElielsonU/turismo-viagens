package br.com.turismo.servicos;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import br.com.turismo.dominio.Agente;
import br.com.turismo.dominio.Avaliacao;
import br.com.turismo.dominio.Cliente;
import br.com.turismo.dominio.Reserva;
import br.com.turismo.dominio.Usuario;
import br.com.turismo.dominio.Viagem;
import br.com.turismo.enums.Acao;
import br.com.turismo.enums.EstadoViagem;
import br.com.turismo.enums.StatusReserva;
import br.com.turismo.excecoes.RegraNegocioException;
import br.com.turismo.excecoes.RegistroNaoEncontradoException;
import br.com.turismo.persistencia.Armazenamento;

public class RelatorioService {

    private final Armazenamento armazenamento;
    private final AutenticacaoService autenticacao;

    public RelatorioService(Armazenamento armazenamento, AutenticacaoService autenticacao) {
        this.armazenamento = armazenamento;
        this.autenticacao = autenticacao;
    }

    public Map<String, Double> vendasPorViagem(Usuario autor) {
        autenticacao.exigirPermissao(autor, Acao.VER_RELATORIOS);
        return armazenamento.getReservas().todos().stream()
                .filter(reserva -> reserva.getStatus() == StatusReserva.PAGA)
                .collect(Collectors.groupingBy(
                        reserva -> reserva.getViagem().getCodigo(),
                        Collectors.summingDouble(Reserva::getValorTotal)));
    }

    public double faturamentoTotal(Usuario autor) {
        autenticacao.exigirPermissao(autor, Acao.VER_RELATORIOS);
        return armazenamento.getReservas().todos().stream()
                .filter(reserva -> reserva.getStatus() == StatusReserva.PAGA)
                .mapToDouble(Reserva::getValorTotal)
                .sum();
    }

    public Map<String, Double> comissoesPorAgente(Usuario autor) {
        autenticacao.exigirPermissao(autor, Acao.VER_RELATORIOS);
        return armazenamento.getReservas().todos().stream()
                .filter(reserva -> reserva.getStatus() == StatusReserva.PAGA)
                .collect(Collectors.groupingBy(
                        reserva -> nomeAgente(reserva),
                        Collectors.summingDouble(reserva -> {
                            Agente agente = buscarAgente(reserva.getViagem().getAgenteResponsavelId());
                            return agente == null ? 0 : agente.comissaoDe(reserva.getValorTotal());
                        })));
    }

    public List<Viagem> viagensComVagasDisponiveis() {
        return armazenamento.getViagens().todos().stream()
                .filter(viagem -> viagem.getEstado() == EstadoViagem.EM_VENDAS && viagem.vagasDisponiveis() > 0)
                .toList();
    }

    public Avaliacao registrarAvaliacao(Usuario autor, Cliente cliente, Viagem viagem,
                                        int nota, String comentario) {
        autenticacao.exigirPermissao(autor, Acao.AVALIAR_VIAGEM);

        if (viagem.getEstado() != EstadoViagem.CONCLUIDA) {
            throw new RegraNegocioException(
                    "So e possivel avaliar viagens concluidas: " + viagem.getCodigo() + " esta " + viagem.getEstado());
        }

        boolean comprou = armazenamento.getReservas().todos().stream()
                .anyMatch(reserva -> reserva.getCliente().getId() == cliente.getId()
                        && reserva.getViagem().getCodigo().equals(viagem.getCodigo())
                        && reserva.getStatus() == StatusReserva.PAGA);
        if (!comprou) {
            throw new RegraNegocioException(
                    "O cliente " + cliente.getNome() + " nao possui reserva paga na viagem " + viagem.getCodigo());
        }

        Avaliacao avaliacao = new Avaliacao(armazenamento.getAvaliacoes().quantidade() + 1,
                cliente, viagem, nota, comentario, LocalDate.now());
        avaliacao.validar();
        armazenamento.getAvaliacoes().adicionar(avaliacao);
        return avaliacao;
    }

    public List<Avaliacao> listarAvaliacoes() {
        return armazenamento.getAvaliacoes().todos();
    }

    private String nomeAgente(Reserva reserva) {
        Agente agente = buscarAgente(reserva.getViagem().getAgenteResponsavelId());
        return agente == null ? "SEM_AGENTE" : agente.getNome();
    }

    private Agente buscarAgente(Integer id) {
        if (id == null) {
            return null;
        }
        for (Usuario usuario : armazenamento.getUsuarios().todos()) {
            if (usuario instanceof Agente agente && agente.getId() == id) {
                return agente;
            }
        }
        return null;
    }

    public Cliente buscarCliente(int id) {
        for (Usuario usuario : armazenamento.getUsuarios().todos()) {
            if (usuario instanceof Cliente cliente && cliente.getId() == id) {
                return cliente;
            }
        }
        throw new RegistroNaoEncontradoException("Cliente " + id + " nao encontrado");
    }
}
