package br.com.turismo.servicos;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import br.com.turismo.dominio.Agente;
import br.com.turismo.dominio.Administrador;
import br.com.turismo.dominio.Cliente;
import br.com.turismo.dominio.Cotacao;
import br.com.turismo.dominio.CupomDesconto;
import br.com.turismo.dominio.Pacote;
import br.com.turismo.dominio.Viagem;
import br.com.turismo.enums.EstadoViagem;
import br.com.turismo.enums.StatusCotacao;
import br.com.turismo.excecoes.RegraNegocioException;
import br.com.turismo.persistencia.Armazenamento;

public class CotacaoService {

    private final Armazenamento armazenamento;
    private final AutenticacaoService autenticacao;
    private final CadastroService cadastroService;

    public CotacaoService(Armazenamento armazenamento, AutenticacaoService autenticacao,
                          CadastroService cadastroService) {
        this.armazenamento = armazenamento;
        this.autenticacao = autenticacao;
        this.cadastroService = cadastroService;
    }

    public Viagem converterEmViagem(Agente agente, Cotacao cotacao, Pacote pacote) {
        autenticacao.exigirPermissao(agente, br.com.turismo.enums.Acao.GERIR_VIAGENS);

        if (cotacao.getStatus() != StatusCotacao.APROVADA) {
            throw new RegraNegocioException(
                    "Somente cotacoes aprovadas podem virar viagem: " + cotacao.getCodigo()
                            + " esta " + cotacao.getStatus());
        }
        if (cotacao.vencida(LocalDate.now())) {
            throw new RegraNegocioException("A cotacao " + cotacao.getCodigo() + " esta vencida");
        }

        String codigo = "V-" + System.currentTimeMillis();
        Viagem viagem = new Viagem(codigo, cotacao.getDestino().getNome() + " - " + pacote.getNome(),
                cotacao.getDestino(), pacote, cotacao.getDataPartida(), cotacao.getDataRetorno(),
                cotacao.getValorEstimado(), Math.max(cotacao.getPessoas(), 1),
                EstadoViagem.RASCUNHO, agente.getId(), "Gerada a partir da cotacao " + cotacao.getCodigo());

        cadastroService.cadastrarViagem(agente, viagem);
        cotacao.converter();
        return viagem;
    }

    public List<Cotacao> cotacoesDoCliente(Cliente cliente) {
        return armazenamento.getCotacoes().todos().stream()
                .filter(cotacao -> cotacao.getCliente().getId() == cliente.getId())
                .toList();
    }

    public List<Cotacao> cotacoesPendentes() {
        return armazenamento.getCotacoes().todos().stream()
                .filter(cotacao -> cotacao.getStatus() == StatusCotacao.SOLICITADA
                        || cotacao.getStatus() == StatusCotacao.EM_ANALISE)
                .toList();
    }

    public Administrador administradorDoSistema() {
        for (br.com.turismo.dominio.Usuario usuario : armazenamento.getUsuarios().todos()) {
            if (usuario instanceof Administrador administrador) {
                return administrador;
            }
        }
        return null;
    }

    public CupomDesconto cupomPorCodigo(String codigo) {
        for (CupomDesconto cupom : armazenamento.getCupons().todos()) {
            if (cupom.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return cupom;
            }
        }
        return null;
    }

    public LocalDateTime agora() {
        return LocalDateTime.now();
    }
}
