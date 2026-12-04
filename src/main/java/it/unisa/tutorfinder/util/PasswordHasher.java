package it.unisa.tutorfinder.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class PasswordHasher {

    private PasswordHasher() {
    }

    /**
     * Genera l'Hash SHA-256 di una password in chiaro, restituendolo come stringa esadecimale (64 caratteri).
     */
    public static String hash(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("La password da cifrare non può essere nulla o vuota.");
        }

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedHash = digest.digest(plainPassword.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(encodedHash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Errore critico: algoritmo SHA-256 non disponibile.", e);
        }
    }

    /**
     * Verifica se una password inserita dall'utente corrisponde all'hash salvato nel database.
     */
    public static boolean verify(String plainPassword, String storedHash) {
        if (plainPassword == null || storedHash == null) {
            return false;
        }
        String hashedInput = hash(plainPassword);
        return hashedInput.equalsIgnoreCase(storedHash);
    }

    /**
     * Converte un array di byte nella corrispondente rappresentazione esadecimale.
     */
    private static String bytesToHex(byte[] hash) {
        StringBuilder hexString = new StringBuilder(2 * hash.length);
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }
}