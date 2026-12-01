package br.com.turismo.servicos;

import java.util.List;
import java.util.Optional;

import br.com.turismo.dominio.Usuario;
import br.com.turismo.enums.Acao;
import br.com.turismo.excecoes.LoginInvalidoException;
import br.com.turismo.excecoes.OperacaoNaoPermitidaException;
import br.com.turismo.persistencia.Armazenamento;

public class AutenticacaoService {

    private final Armazenamento armazenamento;

    public AutenticacaoService(Armazenamento armazenamento) {
        this.armazenamento = armazenamento;
    }

    public Usuario autenticar(String email, String senha) {
        Optional<Usuario> encontrado = armazenamento.getUsuarios().todos().stream()
                .filter(usuario -> usuario.getEmail().equalsIgnoreCase(email.trim()))
                .findFirst();

        if (encontrado.isEmpty()) {
            throw new LoginInvalidoException("Nao existe usuario cadastrado com o e-mail " + email);
        }

        Usuario usuario = encontrado.get();
        usuario.autenticar(senha);
        return usuario;
    }

    public void exigirPermissao(Usuario usuario, Acao acao) {
        if (!usuario.podeExecutar(acao)) {
            throw new OperacaoNaoPermitidaException(
                    "O perfil " + usuario.perfil() + " nao pode executar a acao " + acao);
        }
    }

    public List<Usuario> usuariosAtivos() {
        return armazenamento.getUsuarios().todos().stream().filter(Usuario::isAtivo).toList();
    }
}
