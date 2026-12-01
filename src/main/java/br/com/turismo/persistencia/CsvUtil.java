package br.com.turismo.persistencia;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class CsvUtil {

    public static final String SEPARADOR = ";";
    public static final String QUEBRA = "\n";

    private CsvUtil() {
    }

    public static String escapar(String valor) {
        if (valor == null || valor.isEmpty()) {
            return "";
        }
        boolean precisaAspas = valor.contains(SEPARADOR)
                || valor.contains("\"")
                || valor.contains("\n")
                || valor.contains("\r");
        if (!precisaAspas) {
            return valor;
        }
        return "\"" + valor.replace("\"", "\"\"") + "\"";
    }

    public static String linha(List<String> campos) {
        List<String> escapados = new ArrayList<>(campos.size());
        for (String campo : campos) {
            escapados.add(escapar(campo));
        }
        return String.join(SEPARADOR, escapados);
    }

    public static List<String> separar(String linha) {
        List<String> campos = new ArrayList<>();
        StringBuilder atual = new StringBuilder();
        boolean dentroDeAspas = false;

        for (int i = 0; i < linha.length(); i++) {
            char caractere = linha.charAt(i);
            if (dentroDeAspas) {
                if (caractere == '"') {
                    if (i + 1 < linha.length() && linha.charAt(i + 1) == '"') {
                        atual.append('"');
                        i++;
                    } else {
                        dentroDeAspas = false;
                    }
                } else {
                    atual.append(caractere);
                }
            } else if (caractere == '"') {
                dentroDeAspas = true;
            } else if (caractere == ';') {
                campos.add(atual.toString());
                atual.setLength(0);
            } else {
                atual.append(caractere);
            }
        }
        campos.add(atual.toString());
        return campos;
    }

    public static String campo(List<String> campos, int indice) {
        return indice < campos.size() ? campos.get(indice) : "";
    }

    public static int inteiro(List<String> campos, int indice, int padrao) {
        String valor = campo(campos, indice);
        return valor.isEmpty() ? padrao : Integer.parseInt(valor.trim());
    }

    public static int inteiroOuZero(List<String> campos, int indice) {
        return inteiro(campos, indice, 0);
    }

    public static double decimal(List<String> campos, int indice, double padrao) {
        String valor = campo(campos, indice).trim().replace(",", ".");
        return valor.isEmpty() ? padrao : Double.parseDouble(valor);
    }

    public static boolean logico(List<String> campos, int indice) {
        return "true".equalsIgnoreCase(campo(campos, indice).trim());
    }

    public static LocalDate data(List<String> campos, int indice) {
        String valor = campo(campos, indice).trim();
        if (valor.isEmpty()) {
            return null;
        }
        return LocalDate.parse(valor);
    }

    public static LocalDateTime dataHora(List<String> campos, int indice) {
        String valor = campo(campos, indice).trim();
        if (valor.isEmpty()) {
            return null;
        }
        return LocalDateTime.parse(valor);
    }
}
