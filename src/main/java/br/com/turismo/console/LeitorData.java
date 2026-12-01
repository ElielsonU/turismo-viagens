package br.com.turismo.console;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import br.com.turismo.excecoes.RegraNegocioException;

public class LeitorData {

    public LocalDate ler(Console console, String prompt) {
        while (true) {
            String valor = console.texto(prompt);
            try {
                return LocalDate.parse(valor);
            } catch (DateTimeParseException e) {
                System.out.println("Data invalida. Use o formato AAAA-MM-DD.");
            }
        }
    }

    public LocalDate lerObrigatoria(Console console, String prompt) {
        LocalDate data = ler(console, prompt);
        if (data == null) {
            throw new RegraNegocioException("Data obrigatoria nao informada");
        }
        return data;
    }
}
