package br.com.turismo.console;

import java.util.Scanner;

import br.com.turismo.excecoes.RegraNegocioException;

public class Console {

    private final Scanner scanner;

    public Console(Scanner scanner) {
        this.scanner = scanner;
    }

    public String texto(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            throw new FimDeEntradaException();
        }
        String valor = scanner.nextLine();
        return valor == null ? "" : valor.trim();
    }

    public int inteiro(String prompt) {
        while (true) {
            String valor = texto(prompt);
            try {
                return Integer.parseInt(valor);
            } catch (NumberFormatException e) {
                System.out.println("Informe um numero inteiro valido.");
            }
        }
    }

    public int inteiro(String prompt, int minimo, int maximo) {
        while (true) {
            int valor = inteiro(prompt);
            if (valor >= minimo && valor <= maximo) {
                return valor;
            }
            System.out.println("Informe um valor entre " + minimo + " e " + maximo + ".");
        }
    }

    public double decimal(String prompt, double minimo) {
        while (true) {
            String valor = texto(prompt).replace(",", ".");
            try {
                double numero = Double.parseDouble(valor);
                if (numero >= minimo) {
                    return numero;
                }
                System.out.println("O valor deve ser maior ou igual a " + minimo + ".");
            } catch (NumberFormatException e) {
                System.out.println("Informe um numero valido.");
            }
        }
    }

    public boolean confirma(String prompt) {
        while (true) {
            String valor = texto(prompt + " (s/n): ").toLowerCase();
            if (valor.equals("s") || valor.equals("sim") || valor.equals("y") || valor.equals("yes")) {
                return true;
            }
            if (valor.equals("n") || valor.equals("nao") || valor.equals("não") || valor.equals("no")) {
                return false;
            }
            System.out.println("Responda com s ou n.");
        }
    }

    public void titulo(String texto) {
        System.out.println();
        System.out.println("=== " + texto + " ===");
    }

    public void erro(RegraNegocioException excecao) {
        System.out.println("! " + excecao.getMessage());
    }

    public void sucesso(String mensagem) {
        System.out.println("+ " + mensagem);
    }

    public void pausar() {
        System.out.print("\nPressione Enter para continuar...");
        if (scanner.hasNextLine()) {
            scanner.nextLine();
        }
    }

    public Scanner getScanner() {
        return scanner;
    }
}
