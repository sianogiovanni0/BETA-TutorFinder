package it.unisa.tutorfinder.util;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Time;
import java.time.LocalDate;
import java.util.Set;
import java.util.regex.Pattern;

public class ValidationUtil {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final Pattern NOME_PATTERN =
            Pattern.compile("^[A-Za-zÀ-ÿ'\\s]{2,50}$");

    private static final Set<String> FORMATI_CONSENTITI =
            Set.of("pdf", "doc", "docx", "ppt", "pptx", "txt", "zip", "png", "jpg", "jpeg");

    private static final long MAX_FILE_SIZE_BYTES = 10 * 1024 * 1024; // 10 MB

    private ValidationUtil() {}

    // =========================================================================
    // 1. VALIDA DATI UTENTE (Registrazione / Profilo / Credenziali)
    // =========================================================================

    /**
     * Valida i dati anagrafici e di accesso comuni a ogni Utente.
     * Restituisce null se i dati sono validi, altrimenti il messaggio di errore.
     */
    public static String validaDatiUtente(String nome, String cognome, String email,
                                          Date dataDiNascita, String password, String confermaPassword) {
        if (!isValidNome(nome)) {
            return "Il nome deve contenere tra 2 e 50 caratteri alfabetici.";
        }
        if (!isValidNome(cognome)) {
            return "Il cognome deve contenere tra 2 e 50 caratteri alfabetici.";
        }
        if (!isValidEmail(email)) {
            return "Inserisci un indirizzo e-mail valido.";
        }
        if (!isValidDataNascita(dataDiNascita)) {
            return "Data di nascita non valida (è necessario avere almeno 16 anni).";
        }
        if (!isValidPassword(password)) {
            return "La password deve contenere tra 6 e 64 caratteri.";
        }
        if (!passwordsMatch(password, confermaPassword)) {
            return "Le password inserite non coincidono.";
        }
        return null;
    }

    /**
     * Valida i campi specifici del Richiedente.
     */
    public static String validaDatiRichiedente(String corsoDiLaurea, int annoIscrizione) {
        if (isBlank(corsoDiLaurea) || corsoDiLaurea.trim().length() > 100) {
            return "Inserisci un Corso di Laurea valido (massimo 100 caratteri).";
        }
        int annoCorrente = LocalDate.now().getYear();
        if (annoIscrizione < 1990 || annoIscrizione > annoCorrente) {
            return "L'anno di iscrizione deve essere compreso tra 1990 e " + annoCorrente + ".";
        }
        return null;
    }

    /**
     * Valida i campi specifici del Tutor.
     */
    public static String validaDatiTutor(BigDecimal tariffaOraria, String modalitaSupportate) {
        if (!isValidTariffa(tariffaOraria)) {
            return "La tariffa oraria deve essere compresa tra 0.01 e 9999.99 €.";
        }
        if (!isValidModalita(modalitaSupportate)) {
            return "Seleziona una modalità supportata valida (Online, In Presenza o Entrambe).";
        }
        return null;
    }

    // =========================================================================
    // 2. VALIDA DATI PRENOTAZIONE
    // =========================================================================

    /**
     * Valida i dati di una richiesta di prenotazione prima dell'inserimento su DB.
     */
    public static String validaDatiPrenotazione(int idSlot, int idMateria, String modalitaScelta,
                                                BigDecimal tariffa, Date dataSlot, Time oraInizio, Time oraFine) {
        if (idSlot <= 0) {
            return "Seleziona uno slot di disponibilità valido.";
        }
        if (idMateria <= 0) {
            return "Seleziona la materia oggetto della lezione.";
        }
        if (!"Online".equals(modalitaScelta) && !"In Presenza".equals(modalitaScelta)) {
            return "La modalità scelta deve essere 'Online' o 'In Presenza'.";
        }
        if (!isValidTariffa(tariffa)) {
            return "Importo tariffa non valido.";
        }
        if (dataSlot == null || dataSlot.toLocalDate().isBefore(LocalDate.now())) {
            return "Non è possibile prenotare uno slot in una data già trascorsa.";
        }
        if (oraInizio == null || oraFine == null || !oraFine.after(oraInizio)) {
            return "L'orario di fine dello slot deve essere successivo all'orario di inizio.";
        }
        return null;
    }

    // =========================================================================
    // 3. VALIDA FILE MATERIALE DIDATTICO
    // =========================================================================

    /**
     * Valida metadati, formato e dimensione di un file caricato come materiale didattico.
     */
    public static String validaFileMateriale(String titolo, String nomeFile, long dimensioneBytes,
                                             int idRichiedente) {
        if (isBlank(titolo) || titolo.trim().length() > 150) {
            return "Il titolo del materiale è obbligatorio (massimo 150 caratteri).";
        }
        if (idRichiedente <= 0) {
            return "Seleziona uno studente destinatario valido.";
        }
        if (isBlank(nomeFile) || !nomeFile.contains(".")) {
            return "Seleziona un file valido da caricare.";
        }
        String estensione = nomeFile.substring(nomeFile.lastIndexOf('.') + 1).toLowerCase();
        if (!FORMATI_CONSENTITI.contains(estensione)) {
            return "Formato file non supportato (." + estensione + "). Formati ammessi: PDF, DOCX, PPTX, TXT, ZIP, JPG, PNG.";
        }
        if (dimensioneBytes <= 0) {
            return "Il file selezionato è vuoto.";
        }
        if (dimensioneBytes > MAX_FILE_SIZE_BYTES) {
            return "Il file supera la dimensione massima consentita di 10 MB.";
        }
        return null;
    }

    // =========================================================================
    // 4. VALIDA DATI FEEDBACK (Recensione)
    // =========================================================================

    /**
     * Valida voto e commento di una recensione lasciata al termine di una sessione.
     */
    public static String validaDatiFeedback(int idPrenotazione, int voto, String commento) {
        if (idPrenotazione <= 0) {
            return "Prenotazione non valida per il rilascio del feedback.";
        }
        if (voto < 1 || voto > 5) {
            return "Il voto deve essere compreso tra 1 e 5 stelle.";
        }
        if (commento != null && commento.length() > 1000) {
            return "Il commento non può superare i 1000 caratteri.";
        }
        return null;
    }

    // =========================================================================
    // HELPER ATOMICI RIUTILIZZABILI
    // =========================================================================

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