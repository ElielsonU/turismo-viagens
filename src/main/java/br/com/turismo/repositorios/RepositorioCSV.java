package br.com.turismo.repositorios;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import br.com.turismo.excecoes.PersistenciaException;
import br.com.turismo.persistencia.CsvUtil;

public class RepositorioCSV<T> implements Repositorio<T> {

    private final Path arquivo;
    private final Function<T, List<String>> serializador;
    private final Function<List<String>, T> desserializador;
    private final List<T> registros = new ArrayList<>();

    public RepositorioCSV(Path arquivo,
                           Function<T, List<String>> serializador,
                           Function<List<String>, T> desserializador) {
        this.arquivo = arquivo;
        this.serializador = serializador;
        this.desserializador = desserializador;
    }

    @Override
    public void carregar() {
        registros.clear();
        if (!Files.exists(arquivo)) {
            return;
        }
        try {
            for (String linha : Files.readAllLines(arquivo, StandardCharsets.UTF_8)) {
                if (linha.isBlank()) {
                    continue;
                }
                registros.add(desserializador.apply(CsvUtil.separar(linha)));
            }
        } catch (IOException e) {
            throw new PersistenciaException("Falha ao ler " + arquivo.getFileName(), e);
        } catch (RuntimeException e) {
            throw new PersistenciaException("Registro invalido em " + arquivo.getFileName() + ": " + e.getMessage(), e);
        }
    }

    @Override
    public void salvar() {
        try {
            Path temporario = arquivo.resolveSibling(arquivo.getFileName() + ".tmp");
            StringBuilder conteudo = new StringBuilder();
            for (T registro : registros) {
                conteudo.append(CsvUtil.linha(serializador.apply(registro))).append(CsvUtil.QUEBRA);
            }
            Files.writeString(temporario, conteudo.toString(), StandardCharsets.UTF_8);
            if (Files.exists(arquivo)) {
                Files.copy(arquivo, arquivo.resolveSibling(arquivo.getFileName() + ".bak"),
                        StandardCopyOption.REPLACE_EXISTING);
            }
            try {
                Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new PersistenciaException("Falha ao gravar " + arquivo.getFileName(), e);
        }
    }

    @Override
    public List<T> todos() {
        return new ArrayList<>(registros);
    }

    @Override
    public void adicionar(T registro) {
        registros.add(registro);
    }

    @Override
    public void remover(T registro) {
        registros.remove(registro);
    }

    @Override
    public void limpar() {
        registros.clear();
    }

    @Override
    public int quantidade() {
        return registros.size();
    }

    public Path getArquivo() {
        return arquivo;
    }
}
