package it.unisa.tutorfinder.controller;

import it.unisa.tutorfinder.model.bean.Richiedente;
import it.unisa.tutorfinder.model.bean.Tutor;
import it.unisa.tutorfinder.model.dao.UtenteDAO;
import it.unisa.tutorfinder.util.PasswordHasher;
import it.unisa.tutorfinder.util.ValidationUtil; // <-- IMPORTA ValidationUtil
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;

@WebServlet("/RegistrazioneServlet")
public class RegistrazioneServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String ruolo = request.getParameter("ruolo");
        String paginaOrigine = "TUTOR".equalsIgnoreCase(ruolo)
                ? "/registrazioneTutor.jsp"
                : "/registrazioneRichiedente.jsp";

        String nome = request.getParameter("nome");
        String cognome = request.getParameter("cognome");
        String dataNascitaStr = request.getParameter("dataDiNascita");
        String email = request.getParameter("email");
        String bio = request.getParameter("bio");
        String password = request.getParameter("password");
        String confermaPassword = request.getParameter("confermaPassword");

        // --- INIZIO BLOCCO VALIDATION MANAGEMENT ---
        if (!ValidationUtil.isValidNome(nome) || !ValidationUtil.isValidNome(cognome)) {
            tornaConErrore(request, response, paginaOrigine, "Inserisci un nome e un cognome validi (2-50 caratteri alfabetici).");
            return;
        }

        if (!ValidationUtil.isValidEmail(email)) {
            tornaConErrore(request, response, paginaOrigine, "Inserisci un indirizzo e-mail valido.");
            return;
        }

        if (ValidationUtil.isBlank(dataNascitaStr)) {
            tornaConErrore(request, response, paginaOrigine, "La data di nascita è obbligatoria.");
            return;
        }

        Date dataDiNascita;
        try {
            dataDiNascita = Date.valueOf(dataNascitaStr);
        } catch (IllegalArgumentException e) {
            tornaConErrore(request, response, paginaOrigine, "Formato data di nascita non valido.");
            return;
        }

        if (!ValidationUtil.isValidDataNascita(dataDiNascita)) {
            tornaConErrore(request, response, paginaOrigine, "Devi avere almeno 16 anni per registrarti.");
            return;
        }

        if (!ValidationUtil.isValidPassword(password)) {
            tornaConErrore(request, response, paginaOrigine, "La password deve contenere tra 6 e 64 caratteri.");
            return;
        }

        if (!ValidationUtil.passwordsMatch(password, confermaPassword)) {
            tornaConErrore(request, response, paginaOrigine, "Le password inserite non coincidono.");
            return;
        }
        // --- FINE CONTROLLI BASE ---

        UtenteDAO utenteDAO = new UtenteDAO();

        try {
            if (utenteDAO.emailEsistente(email.trim())) {
                tornaConErrore(request, response, paginaOrigine, "Questa e-mail risulta già registrata.");
                return;
            }

            String passwordHash = PasswordHasher.hash(password);
            boolean registrato = false;

            if ("RICHIEDENTE".equalsIgnoreCase(ruolo)) {
                String corsoDiLaurea = request.getParameter("corsoDiLaurea");
                String annoStr = request.getParameter("annoIscrizione");

                if (ValidationUtil.isBlank(corsoDiLaurea) || ValidationUtil.isBlank(annoStr)) {
                    tornaConErrore(request, response, paginaOrigine, "Inserisci Corso di Laurea e Anno di iscrizione.");
                    return;
                }

                int annoIscrizione;
                try {
                    annoIscrizione = Integer.parseInt(annoStr);
                } catch (NumberFormatException e) {
                    tornaConErrore(request, response, paginaOrigine, "Anno di iscrizione non valido.");
                    return;
                }

                Richiedente r = new Richiedente();
                r.setNome(nome.trim());
                r.setCognome(cognome.trim());
                r.setEmail(email.trim());
                r.setPassword(passwordHash);
                r.setDataDiNascita(dataDiNascita);
                r.setBio(bio);
                r.setCorsoDiLaurea(corsoDiLaurea.trim());
                r.setAnnoIscrizione(annoIscrizione);

                registrato = utenteDAO.registraRichiedente(r);

            } else if ("TUTOR".equalsIgnoreCase(ruolo)) {
                String tariffaStr = request.getParameter("tariffaOraria");
                String modalita = request.getParameter("modalitaSupportate");

                if (ValidationUtil.isBlank(tariffaStr)) {
                    tornaConErrore(request, response, paginaOrigine, "Inserisci la tariffa oraria.");
                    return;
                }

                BigDecimal tariffa;
                try {
                    tariffa = new BigDecimal(tariffaStr);
                } catch (NumberFormatException e) {
                    tornaConErrore(request, response, paginaOrigine, "Formato tariffa oraria non valido.");
                    return;
                }

                // Controlli specifici Tutor tramite ValidationUtil
                if (!ValidationUtil.isValidTariffa(tariffa)) {
                    tornaConErrore(request, response, paginaOrigine, "La tariffa oraria deve essere compresa tra 0.01 e 9999.99 €.");
                    return;
                }

                if (!ValidationUtil.isValidModalita(modalita)) {
                    tornaConErrore(request, response, paginaOrigine, "Seleziona una modalità supportata valida.");
                    return;
                }

                Tutor t = new Tutor();
                t.setNome(nome.trim());
                t.setCognome(cognome.trim());
                t.setEmail(email.trim());
                t.setPassword(passwordHash);
                t.setDataDiNascita(dataDiNascita);
                t.setBio(bio);
                t.setTariffaOraria(tariffa);
                t.setModalitaSupportate(modalita);

                registrato = utenteDAO.registraTutor(t);
            }

            if (registrato) {
                response.sendRedirect(request.getContextPath() + "/login.jsp?msg=registrato");
            } else {
                tornaConErrore(request, response, paginaOrigine, "Errore durante il salvataggio dei dati. Riprova.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            tornaConErrore(request, response, paginaOrigine, "Errore di connessione al database.");
        }
    }

    private void tornaConErrore(HttpServletRequest req, HttpServletResponse resp, String jsp, String msg)
            throws ServletException, IOException {
        req.setAttribute("errore", msg);
        req.getRequestDispatcher(jsp).forward(req, resp);
    }
}