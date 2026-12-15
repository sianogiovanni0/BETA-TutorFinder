package it.unisa.tutorfinder.controller;

import it.unisa.tutorfinder.model.bean.Richiedente;
import it.unisa.tutorfinder.model.bean.Utente;
import it.unisa.tutorfinder.model.dao.UtenteDAO;
import it.unisa.tutorfinder.util.ErrorManager;
import it.unisa.tutorfinder.util.PasswordHasher;
import it.unisa.tutorfinder.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;

@WebServlet("/ModificaProfiloServlet")
public class ModificaProfiloServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        Utente utenteSessione = (session != null) ? (Utente) session.getAttribute("utente") : null;

        if (!(utenteSessione instanceof Richiedente richiedenteCorrente)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String nome = request.getParameter("nome");
        String cognome = request.getParameter("cognome");
        String dataNascitaStr = request.getParameter("dataDiNascita");
        String email = request.getParameter("email");
        String corsoDiLaurea = request.getParameter("corsoDiLaurea");
        String annoStr = request.getParameter("annoIscrizione");
        String bio = request.getParameter("bio");
        String nuovaPassword = request.getParameter("nuovaPassword");
        String confermaPassword = request.getParameter("confermaPassword");

        Date dataDiNascita;
        int annoIscrizione;
        try {
            dataDiNascita = Date.valueOf(dataNascitaStr);
            annoIscrizione = Integer.parseInt(annoStr);
        } catch (IllegalArgumentException e) {
            request.setAttribute("errore", "Formato data di nascita o anno di iscrizione non valido.");
            request.getRequestDispatcher("/modificaProfilo.jsp").forward(request, response);
            return;
        }

        // Gestione password: se lasciata vuota mantiene l'hash attuale, altrimenti valida la nuova
        String passwordFinaleHash = richiedenteCorrente.getPassword();
        String passwordPerValidazione = "placeholder123"; // soddisfa isValidPassword se non cambiata
        String confermaPerValidazione = "placeholder123";

        if (!ValidationUtil.isBlank(nuovaPassword) || !ValidationUtil.isBlank(confermaPassword)) {
            passwordPerValidazione = nuovaPassword;
            confermaPerValidazione = confermaPassword;
        }

        String errUtente = ValidationUtil.validaDatiUtente(
                nome, cognome, email, dataDiNascita, passwordPerValidazione, confermaPerValidazione
        );
        if (errUtente != null) {
            request.setAttribute("errore", errUtente);
            request.getRequestDispatcher("/modificaProfilo.jsp").forward(request, response);
            return;
        }

        String errRichiedente = ValidationUtil.validaDatiRichiedente(corsoDiLaurea, annoIscrizione);
        if (errRichiedente != null) {
            request.setAttribute("errore", errRichiedente);
            request.getRequestDispatcher("/modificaProfilo.jsp").forward(request, response);
            return;
        }

        if (!ValidationUtil.isBlank(nuovaPassword)) {
            passwordFinaleHash = PasswordHasher.hash(nuovaPassword);
        }

        UtenteDAO utenteDAO = new UtenteDAO();

        try {
            if (utenteDAO.emailEsistenteAltroUtente(email.trim(), richiedenteCorrente.getIdUtente())) {
                request.setAttribute("errore", "Questa e-mail è già utilizzata da un altro account.");
                request.getRequestDispatcher("/modificaProfilo.jsp").forward(request, response);
                return;
            }

            Richiedente aggiornato = new Richiedente(
                    richiedenteCorrente.getIdUtente(),
                    nome.trim(),
                    cognome.trim(),
                    email.trim(),
                    passwordFinaleHash,
                    dataDiNascita,
                    bio,
                    annoIscrizione,
                    corsoDiLaurea.trim()
            );

            if (utenteDAO.aggiornaProfiloRichiedente(aggiornato)) {
                session.setAttribute("utente", aggiornato);
                response.sendRedirect(request.getContextPath() + "/modificaProfilo.jsp?msg=aggiornato");
            } else {
                request.setAttribute("errore", "Nessuna modifica salvata. Riprova.");
                request.getRequestDispatcher("/modificaProfilo.jsp").forward(request, response);
            }

        } catch (SQLException e) {
            ErrorManager.notificaAnomalia(
                    request, response, "ModificaProfiloServlet",
                    "Errore durante l'aggiornamento del profilo nel database.", "500", e
            );
        }
    }
}