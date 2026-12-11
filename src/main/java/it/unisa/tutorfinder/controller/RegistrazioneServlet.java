package it.unisa.tutorfinder.controller;

import it.unisa.tutorfinder.model.bean.Richiedente;
import it.unisa.tutorfinder.model.bean.Tutor;
import it.unisa.tutorfinder.model.dao.UtenteDAO;
import it.unisa.tutorfinder.util.PasswordHasher;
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

        if (isBlank(nome) || isBlank(cognome) || isBlank(dataNascitaStr)
                || isBlank(email) || isBlank(password) || isBlank(confermaPassword)) {
            tornaConErrore(request, response, paginaOrigine, "Compila tutti i campi obbligatori.");
            return;
        }

        if (!password.equals(confermaPassword)) {
            tornaConErrore(request, response, paginaOrigine, "Le password inserite non coincidono.");
            return;
        }

        if (password.length() < 6) {
            tornaConErrore(request, response, paginaOrigine, "La password deve contenere almeno 6 caratteri.");
            return;
        }

        UtenteDAO utenteDAO = new UtenteDAO();

        try {
            if (utenteDAO.emailEsistente(email.trim())) {
                tornaConErrore(request, response, paginaOrigine, "Questa e-mail risulta già registrata.");
                return;
            }

            Date dataDiNascita = Date.valueOf(dataNascitaStr);
            String passwordHash = PasswordHasher.hash(password);
            boolean registrato = false;

            if ("RICHIEDENTE".equalsIgnoreCase(ruolo)) {
                String corsoDiLaurea = request.getParameter("corsoDiLaurea");
                String annoStr = request.getParameter("annoIscrizione");

                if (isBlank(corsoDiLaurea) || isBlank(annoStr)) {
                    tornaConErrore(request, response, paginaOrigine, "Inserisci Corso di Laurea e Anno di iscrizione.");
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
                r.setAnnoIscrizione(Integer.parseInt(annoStr));

                registrato = utenteDAO.registraRichiedente(r);

            } else if ("TUTOR".equalsIgnoreCase(ruolo)) {
                String tariffaStr = request.getParameter("tariffaOraria");
                String modalita = request.getParameter("modalitaSupportate");

                if (isBlank(tariffaStr) || isBlank(modalita)) {
                    tornaConErrore(request, response, paginaOrigine, "Inserisci Tariffa Oraria e Modalità supportate.");
                    return;
                }

                BigDecimal tariffa = new BigDecimal(tariffaStr);
                if (tariffa.compareTo(BigDecimal.ZERO) <= 0) {
                    tornaConErrore(request, response, paginaOrigine, "La tariffa oraria deve essere maggiore di zero.");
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

        } catch (IllegalArgumentException e) {
            tornaConErrore(request, response, paginaOrigine, "Formato data o numero non valido.");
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

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}