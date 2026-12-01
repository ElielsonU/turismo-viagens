package br.com.turismo.servicos;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import br.com.turismo.dominio.Administrador;
import br.com.turismo.dominio.Agente;
import br.com.turismo.dominio.Cliente;
import br.com.turismo.dominio.Cotacao;
import br.com.turismo.dominio.CupomDesconto;
import br.com.turismo.dominio.Destino;
import br.com.turismo.dominio.Pacote;
import br.com.turismo.dominio.Usuario;
import br.com.turismo.dominio.Viagem;
import br.com.turismo.enums.Acao;
import br.com.turismo.enums.StatusCotacao;
import br.com.turismo.excecoes.RegraNegocioException;
import br.com.turismo.excecoes.RegistroNaoEncontradoException;
import br.com.turismo.persistencia.Armazenamento;

public class CadastroService {

    private final Armazenamento armazenamento;
    private final AutenticacaoService autenticacao;

    public CadastroService(Armazenamento armazenamento, AutenticacaoService autenticacao) {
        this.armazenamento = armazenamento;
        this.autenticacao = autenticacao;
    }

    public Cliente cadastrarCliente(Usuario autor, Cliente cliente) {
        autenticacao.exigirPermissao(autor, Acao.GERIR_USUARIOS);
        validarEmailUnico(cliente.getEmail());
        cliente.alterarSenha(cliente.getSenha());
        armazenamento.getUsuarios().adicionar(cliente);
        return cliente;
    }

    public Agente cadastrarAgente(Usuario autor, Agente agente) {
        autenticacao.exigirPermissao(autor, Acao.GERIR_USUARIOS);
        validarEmailUnico(agente.getEmail());
        agente.alterarSenha(agente.getSenha());
        armazenamento.getUsuarios().adicionar(agente);
        return agente;
    }

    public Administrador cadastrarAdministrador(Usuario autor, Administrador administrador) {
        autenticacao.exigirPermissao(autor, Acao.GERIR_USUARIOS);
        if (!(autor instanceof Administrador admin)) {
            throw new RegraNegocioException("Somente administrador cadastra administradores");
        }
        if (!admin.podeGerenciarUsuarios()) {
            throw new RegraNegocioException("Nivel de acesso insuficiente para gerenciar usuarios");
        }
        validarEmailUnico(administrador.getEmail());
        administrador.alterarSenha(administrador.getSenha());
        armazenamento.getUsuarios().adicionar(administrador);
        return administrador;
    }

    public void desativarUsuario(Usuario autor, int idUsuario) {
        autenticacao.exigirPermissao(autor, Acao.GERIR_USUARIOS);
        Usuario alvo = buscarUsuario(idUsuario);
        alvo.desativar();
    }

    public void ativarUsuario(Usuario autor, int idUsuario) {
        autenticacao.exigirPermissao(autor, Acao.GERIR_USUARIOS);
        buscarUsuario(idUsuario).ativar();
    }

    public Destino cadastrarDestino(Usuario autor, Destino destino) {
        autenticacao.exigirPermissao(autor, Acao.GERIR_DESTINOS);
        armazenamento.getDestinos().adicionar(destino);
        return destino;
    }

    public void alterarDestino(Usuario autor, Destino destino) {
        autenticacao.exigirPermissao(autor, Acao.GERIR_DESTINOS);
        Destino existente = storageDestino(destino.getId());
        existente.setNome(destino.getNome());
        existente.setPais(destino.getPais());
        existente.setEstado(destino.getEstado());
        existente.setInternacional(destino.isInternacional());
        existente.setExigirVisto(destino.isExigirVisto());
        existente.setAlertaSeguranca(destino.isAlertaSeguranca());
        existente.setDescricao(destino.getDescricao());
    }

    public Pacote cadastrarPacote(Usuario autor, Pacote pacote) {
        autenticacao.exigirPermissao(autor, Acao.GERIR_PACOTES);
        armazenamento.getPacotes().adicionar(pacote);
        return pacote;
    }

    public Viagem cadastrarViagem(Usuario autor, Viagem viagem) {
        autenticacao.exigirPermissao(autor, Acao.GERIR_VIAGENS);
        if (viagem.getDataPartida().isBefore(LocalDate.now())) {
            throw new RegraNegocioException("A data de partida deve ser futura: " + viagem.getDataPartida());
        }
        if (!viagem.getDataRetorno().isAfter(viagem.getDataPartida())) {
            throw new RegraNegocioException("A data de retorno deve ser posterior a partida");
        }
        if (viagem.getCapacidade() <= 0) {
            throw new RegraNegocioException("A capacidade deve ser maior que zero");
        }
        if (viagem.getPrecoBase() <= 0) {
            throw new RegraNegocioException("O preco base deve ser maior que zero");
        }
        if (viagem.getDestino().isAlertaSeguranca()) {
            throw new RegraNegocioException("Destino com alerta de seguranca nao pode ser vendido");
        }
        armazenamento.getViagens().adicionar(viagem);
        return viagem;
    }

    public CupomDesconto cadastrarCupom(Usuario autor, CupomDesconto cupom) {
        autenticacao.exigirPermissao(autor, Acao.GERIR_CUPONS);
        armazenamento.getCupons().adicionar(cupom);
        return cupom;
    }

    public Cotacao solicitarCotacao(Usuario autor, Cotacao cotacao) {
        autenticacao.exigirPermissao(autor, Acao.SOLICITAR_COTACAO);
        if (cotacao.getPessoas() <= 0) {
            throw new RegraNegocioException("Informe ao menos uma pessoa na cotacao");
        }
        if (!cotacao.getDataRetorno().isAfter(cotacao.getDataPartida())) {
            throw new RegraNegocioException("A data de retorno deve ser posterior a partida");
        }
        cotacao.setStatus(StatusCotacao.SOLICITADA);
        armazenamento.getCotacoes().adicionar(cotacao);
        return cotacao;
    }

    public Cotacao analisarCotacao(Usuario autor, String codigo, double valorEstimado) {
        autenticacao.exigirPermissao(autor, Acao.GERIR_COTACOES);
        Cotacao cotacao = buscarCotacao(codigo);
        cotacao.setValorEstimado(valorEstimado);
        cotacao.iniciarAnalise();
        return cotacao;
    }

    public Cotacao enviarCotacao(Usuario autor, String codigo) {
        autenticacao.exigirPermissao(autor, Acao.GERIR_COTACOES);
        Cotacao cotacao = buscarCotacao(codigo);
        cotacao.enviarAoCliente();
        return cotacao;
    }

    public Cotacao aprovarCotacao(Usuario autor, String codigo) {
        autenticacao.exigirPermissao(autor, Acao.GERIR_COTACOES);
        Cotacao cotacao = buscarCotacao(codigo);
        if (cotacao.vencida(LocalDate.now())) {
            throw new RegraNegocioException("Cotacao " + codigo + " vencida em " + cotacao.getValidade());
        }
        cotacao.aprovar();
        return cotacao;
    }

    public Cotacao recusarCotacao(Usuario autor, String codigo) {
        autenticacao.exigirPermissao(autor, Acao.GERIR_COTACOES);
        Cotacao cotacao = buscarCotacao(codigo);
        cotacao.recusar();
        return cotacao;
    }

    public List<Usuario> listarUsuarios() {
        return armazenamento.getUsuarios().todos();
    }

    public List<Viagem> listarViagens() {
        return armazenamento.getViagens().todos();
    }

    public List<Cotacao> listarCotacoes() {
        return armazenamento.getCotacoes().todos();
    }

    public Optional<Usuario> buscarUsuarioPorEmail(String email) {
        return armazenamento.buscarUsuarioPorEmail(email);
    }

    private void validarEmailUnico(String email) {
        if (armazenamento.buscarUsuarioPorEmail(email).isPresent()) {
            throw new RegraNegocioException("Ja existe usuario com o e-mail " + email);
        }
    }

    private Usuario buscarUsuario(int id) {
        for (Usuario usuario : armazenamento.getUsuarios().todos()) {
            if (usuario.getId() == id) {
                return usuario;
            }
        }
        throw new RegistroNaoEncontradoException("Usuario " + id + " nao encontrado");
    }

    private Destino storageDestino(int id) {
        for (Destino destino : armazenamento.getDestinos().todos()) {
            if (destino.getId() == id) {
                return destino;
            }
        }
        throw new RegistroNaoEncontradoException("Destino " + id + " nao encontrado");
    }

    private Cotacao buscarCotacao(String codigo) {
        for (Cotacao cotacao : armazenamento.getCotacoes().todos()) {
            if (cotacao.getCodigo().equals(codigo)) {
                return cotacao;
            }
        }
        throw new RegistroNaoEncontradoException("Cotacao " + codigo + " nao encontrada");
    }
}
