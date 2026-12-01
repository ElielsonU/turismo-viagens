package br.com.turismo.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class Formatador {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static final Locale BR = Locale.forLanguageTag("pt-BR");

    private Formatador() {
    }

    public static String moeda(double valor) {
        return String.format(BR, "R$ %,.2f", valor);
    }

    public static String data(LocalDate data) {
        return data == null ? "-" : data.format(DATA);
    }

    public static String dataHora(LocalDateTime data) {
        return data == null ? "-" : data.format(DATA_HORA);
    }

    public static String booleano(boolean valor) {
        return valor ? "SIM" : "NAO";
    }
}
