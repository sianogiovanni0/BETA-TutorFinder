package it.unisa.tutorfinder.util;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.regex.Pattern;

public class ValidationUtil {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final Pattern NOME_PATTERN =
            Pattern.compile("^[A-Za-zÀ-ÿ'\\s]{2,50}$");

    private ValidationUtil() {}

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidNome(String nome) {
        return nome != null && NOME_PATTERN.matcher(nome.trim()).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6 && password.length() <= 64;
    }

    public static boolean passwordsMatch(String p1, String p2) {
        return p1 != null && p1.equals(p2);
    }

    public static boolean isValidDataNascita(Date dataNascita) {
        if (dataNascita == null) return false;
        LocalDate nascita = dataNascita.toLocalDate();
        LocalDate oggi = LocalDate.now();
        // Almeno 16 anni e non nel futuro
        return !nascita.isAfter(oggi.minusYears(16)) && nascita.isAfter(LocalDate.of(1920, 1, 1));
    }

    public static boolean isValidTariffa(BigDecimal tariffa) {
        return tariffa != null && tariffa.compareTo(BigDecimal.ZERO) > 0
                && tariffa.compareTo(new BigDecimal("9999.99")) <= 0;
    }

    public static boolean isValidModalita(String modalita) {
        return "Online".equals(modalita) || "In Presenza".equals(modalita) || "Entrambe".equals(modalita);
    }
}