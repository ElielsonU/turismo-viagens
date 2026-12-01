package br.com.turismo.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

public final class HashUtil {

    private static final SecureRandom ALEATORIO = new SecureRandom();

    private HashUtil() {
    }

    public static String gerarHash(String senha) {
        byte[] salt = new byte[16];
        ALEATORIO.nextBytes(salt);
        return HexFormat.of().formatHex(salt) + ":" + HexFormat.of().formatHex(calcular(senha, salt));
    }

    public static boolean validar(String senha, String armazenado) {
        if (senha == null || armazenado == null || !armazenado.contains(":")) {
            return false;
        }
        String[] partes = armazenado.split(":", 2);
        byte[] salt = HexFormat.of().parseHex(partes[0]);
        String calculado = HexFormat.of().formatHex(calcular(senha, salt));
        return MessageDigest.isEqual(calculado.getBytes(StandardCharsets.UTF_8),
                partes[1].getBytes(StandardCharsets.UTF_8));
    }

    private static byte[] calcular(String senha, byte[] salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(salt);
            return digest.digest(senha.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritmo SHA-256 indisponivel", e);
        }
    }
}
