package it.unisa.tutorfinder.util;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ErrorManager {

    private static final Logger LOGGER = Logger.getLogger(ErrorManager.class.getName());
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private ErrorManager() {}

    /**
     * Servizio: RegistraLogErrore
     * Registra l'eccezione e il contesto nei log del server con timestamp strutturato.
     */
    public static void registraLogErrore(String componente, String messaggio, Throwable eccezione) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        String logMsg = String.format("[%s] [TutorFinder - %s] %s", timestamp, componente, messaggio);
        if (eccezione != null) {
            LOGGER.log(Level.SEVERE, logMsg, eccezione);
        } else {
            LOGGER.log(Level.SEVERE, logMsg);
        }
    }

    /**
     * Servizio: NotificaAnomalia
     * Registra l'errore e inoltra l'utente alla GUI Error (error.jsp) con un messaggio chiaro.
     */
    public static void notificaAnomalia(HttpServletRequest request, HttpServletResponse response,
                                        String componente, String messaggioUtente,
                                        String codiceErrore, Throwable eccezione)
            throws ServletException, IOException {

        registraLogErrore(componente, messaggioUtente, eccezione);

        request.setAttribute("messaggioErrore", messaggioUtente);
        request.setAttribute("codiceErrore", codiceErrore != null ? codiceErrore : "500");
        request.getRequestDispatcher("/error.jsp").forward(request, response);
    }
}