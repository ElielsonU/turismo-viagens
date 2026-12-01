package br.com.turismo.servicos;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import br.com.turismo.dominio.Administrador;
import br.com.turismo.dominio.Agente;
import br.com.turismo.dominio.Avaliacao;
import br.com.turismo.dominio.Cliente;
import br.com.turismo.dominio.Cotacao;
import br.com.turismo.dominio.CupomDesconto;
import br.com.turismo.dominio.Destino;
import br.com.turismo.dominio.Pacote;
import br.com.turismo.dominio.Reserva;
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

    public void alterarUsuario(Usuario autor, int idUsuario, String nome, String email) {
        autenticacao.exigirPermissao(autor, Acao.GERIR_USUARIOS);
        Usuario alvo = buscarUsuario(idUsuario);
        if (nome == null || nome.isBlank()) {
            throw new RegraNegocioException("O nome do usuario nao pode ser vazio");
        }
        if (email == null || email.isBlank()) {
            throw new RegraNegocioException("O e-mail do usuario nao pode ser vazio");
        }
        validarEmailUnico(email, idUsuario);
        alvo.setNome(nome);
        alvo.setEmail(email);
    }

    public void excluirUsuario(Usuario autor, int idUsuario) {
        autenticacao.exigirPermissao(autor, Acao.GERIR_USUARIOS);
        if (autor.getId() == idUsuario) {
            throw new RegraNegocioException("Nao e permitido excluir o proprio usuario logado");
        }
        Usuario alvo = buscarUsuario(idUsuario);

        for (Reserva reserva : armazenamento.getReservas().todos()) {
            if (reserva.getCliente().getId() == idUsuario) {
                throw new RegraNegocioException(
                        "Usuario possui reservas vinculadas; desative-o em vez de excluir");
            }
        }
        for (Cotacao cotacao : armazenamento.getCotacoes().todos()) {
            if (cotacao.getCliente().getId() == idUsuario) {
                throw new RegraNegocioException(
                        "Usuario possui cotacoes vinculadas; desative-o em vez de excluir");
            }
        }
        for (Avaliacao avaliacao : armazenamento.getAvaliacoes().todos()) {
            if (avaliacao.getCliente().getId() == idUsuario) {
                throw new RegraNegocioException(
                        "Usuario possui avaliacoes vinculadas; desative-o em vez de excluir");
            }
        }
        for (Viagem viagem : armazenamento.getViagens().todos()) {
            if (viagem.getAgenteResponsavelId() != null
                    && viagem.getAgenteResponsavelId() == idUsuario) {
                throw new RegraNegocioException(
                        "Usuario e agente responsavel por viagens; desative-o em vez de excluir");
            }
        }
        armazenamento.getUsuarios().remover(alvo);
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

    public void excluirDestino(Usuario autor, int id) {
        autenticacao.exigirPermissao(autor, Acao.GERIR_DESTINOS);
        Destino destino = storageDestino(id);
        for (Viagem viagem : armazenamento.getViagens().todos()) {
            if (viagem.getDestino().getId() == id) {
                throw new RegraNegocioException("Destino possui viagens vinculadas e nao pode ser excluido");
            }
        }
        for (Cotacao cotacao : armazenamento.getCotacoes().todos()) {
            if (cotacao.getDestino().getId() == id) {
                throw new RegraNegocioException("Destino possui cotacoes vinculadas e nao pode ser excluido");
            }
        }
        armazenamento.getDestinos().remover(destino);
    }

    public Pacote cadastrarPacote(Usuario autor, Pacote pacote) {
        autenticacao.exigirPermissao(autor, Acao.GERIR_PACOTES);
        armazenamento.getPacotes().adicionar(pacote);
        return pacote;
    }

    public void alterarPacote(Usuario autor, Pacote dados) {
        autenticacao.exigirPermissao(autor, Acao.GERIR_PACOTES);
        Pacote existente = buscarPacote(dados.getId());
        if (dados.getNome() == null || dados.getNome().isBlank()) {
            throw new RegraNegocioException("O nome do pacote nao pode ser vazio");
        }
        if (dados.getPrecoBase() <= 0) {
            throw new RegraNegocioException("O preco do pacote deve ser maior que zero");
        }
        if (dados.getDias() <= 0) {
            throw new RegraNegocioException("O pacote deve ter ao menos um dia");
        }
        existente.setNome(dados.getNome());
        existente.setDescricao(dados.getDescricao());
        existente.setPrecoBase(dados.getPrecoBase());
        existente.setDias(dados.getDias());
        existente.setSeguroViagem(dados.isSeguroViagem());
    }

    public void excluirPacote(Usuario autor, int id) {
        autenticacao.exigirPermissao(autor, Acao.GERIR_PACOTES);
        Pacote pacote = buscarPacote(id);
        for (Viagem viagem : armazenamento.getViagens().todos()) {
            if (viagem.getPacote().getId() == id) {
                throw new RegraNegocioException("Pacote possui viagens vinculadas e nao pode ser excluido");
            }
        }
        armazenamento.getPacotes().remover(pacote);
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

    public void alterarViagem(Usuario autor, String codigo, String titulo, double precoBase,
                              int capacidade, String observacoes) {
        autenticacao.exigirPermissao(autor, Acao.GERIR_VIAGENS);
        Viagem viagem = buscarViagem(codigo);
        if (titulo == null || titulo.isBlank()) {
            throw new RegraNegocioException("O titulo da viagem nao pode ser vazio");
        }
        if (precoBase <= 0) {
            throw new RegraNegocioException("O preco base deve ser maior que zero");
        }
        if (capacidade < viagem.getVagasOcupadas()) {
            throw new RegraNegocioException(
                    "A capacidade nao pode ser menor que as vagas ja ocupadas (" + viagem.getVagasOcupadas() + ")");
        }
        viagem.setTitulo(titulo);
        viagem.setPrecoBase(precoBase);
        viagem.setCapacidade(capacidade);
        viagem.setObservacoes(observacoes);
    }

    public void excluirViagem(Usuario autor, String codigo) {
        autenticacao.exigirPermissao(autor, Acao.GERIR_VIAGENS);
        Viagem viagem = buscarViagem(codigo);
        for (Reserva reserva : armazenamento.getReservas().todos()) {
            if (reserva.getViagem().getCodigo().equals(viagem.getCodigo())) {
                throw new RegraNegocioException("Viagem possui reservas vinculadas e nao pode ser excluida");
            }
        }
        armazenamento.getViagens().remover(viagem);
    }

    public CupomDesconto cadastrarCupom(Usuario autor, CupomDesconto cupom) {
        autenticacao.exigirPermissao(autor, Acao.GERIR_CUPONS);
        armazenamento.getCupons().adicionar(cupom);
        return cupom;
    }

    public void excluirCupom(Usuario autor, String codigo) {
        autenticacao.exigirPermissao(autor, Acao.GERIR_CUPONS);
        CupomDesconto cupom = buscarCupom(codigo);
        for (Reserva reserva : armazenamento.getReservas().todos()) {
            if (reserva.getCupom() != null && reserva.getCupom().getCodigo().equals(cupom.getCodigo())) {
                throw new RegraNegocioException("Cupom ja foi usado em reservas e nao pode ser excluido");
            }
        }
        armazenamento.getCupons().remover(cupom);
    }

    public Cotacao solicitarCotacao(Usuario autor, Cotacao cotacao) {
        autenticacao.exigirPermissao(autor, Acao.SOLICITAR_COTACAO);
        if (cotacao.getPessoas() <= 0) {
            throw new RegraNegocioException("Informe ao menos uma pessoa na cotacao");
        }
        if (!cotacao.getDataRetorno().isAfter(cotacao.getDataPartida())) {
            throw new RegraNegocioException("A data de retorno deve ser posterior a partida");
        }
        if (cotacao.getStatus() != StatusCotacao.SOLICITADA) {
            throw new RegraNegocioException("A cotacao deve ser criada com status SOLICITADA");
        }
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

    private void validarEmailUnico(String email, int idIgnorado) {
        armazenamento.buscarUsuarioPorEmail(email)
                .filter(usuario -> usuario.getId() != idIgnorado)
                .ifPresent(usuario -> {
                    throw new RegraNegocioException("Ja existe usuario com o e-mail " + email);
                });
    }

    private Pacote buscarPacote(int id) {
        for (Pacote pacote : armazenamento.getPacotes().todos()) {
            if (pacote.getId() == id) {
                return pacote;
            }
        }
        throw new RegistroNaoEncontradoException("Pacote " + id + " nao encontrado");
    }

    private Viagem buscarViagem(String codigo) {
        for (Viagem viagem : armazenamento.getViagens().todos()) {
            if (viagem.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return viagem;
            }
        }
        throw new RegistroNaoEncontradoException("Viagem " + codigo + " nao encontrada");
    }

    private CupomDesconto buscarCupom(String codigo) {
        for (CupomDesconto cupom : armazenamento.getCupons().todos()) {
            if (cupom.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return cupom;
            }
        }
        throw new RegistroNaoEncontradoException("Cupom " + codigo + " nao encontrado");
    }

    public Usuario buscarUsuario(int id) {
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
