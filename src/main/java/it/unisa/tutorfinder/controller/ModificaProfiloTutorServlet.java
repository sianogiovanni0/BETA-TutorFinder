package it.unisa.tutorfinder.controller;

import it.unisa.tutorfinder.model.bean.Tutor;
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
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;

@WebServlet("/ModificaProfiloTutorServlet")
public class ModificaProfiloTutorServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        Utente utenteSessione = (session != null) ? (Utente) session.getAttribute("utente") : null;

        if (!(utenteSessione instanceof Tutor tutorCorrente)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String nome = request.getParameter("nome");
        String cognome = request.getParameter("cognome");
        String dataNascitaStr = request.getParameter("dataDiNascita");
        String email = request.getParameter("email");
        String tariffaStr = request.getParameter("tariffaOraria");
        String modalitaSupportate = request.getParameter("modalitaSupportate");
        String bio = request.getParameter("bio");
        String nuovaPassword = request.getParameter("nuovaPassword");
        String confermaPassword = request.getParameter("confermaPassword");

        Date dataDiNascita;
        BigDecimal tariffaOraria;
        try {
            dataDiNascita = Date.valueOf(dataNascitaStr);
            tariffaOraria = new BigDecimal(tariffaStr.replace(",", "."));
        } catch (IllegalArgumentException e) {
            request.setAttribute("errore", "Formato data di nascita o tariffa oraria non valido.");
            request.getRequestDispatcher("/modificaProfiloTutor.jsp").forward(request, response);
            return;
        }

        // Gestione password opzionale
        String passwordFinaleHash = tutorCorrente.getPassword();
        String passwordPerValidazione = "placeholder123";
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
            request.getRequestDispatcher("/modificaProfiloTutor.jsp").forward(request, response);
            return;
        }

        String errTutor = ValidationUtil.validaDatiTutor(tariffaOraria, modalitaSupportate);
        if (errTutor != null) {
            request.setAttribute("errore", errTutor);
            request.getRequestDispatcher("/modificaProfiloTutor.jsp").forward(request, response);
            return;
        }

        if (!ValidationUtil.isBlank(nuovaPassword)) {
            passwordFinaleHash = PasswordHasher.hash(nuovaPassword);
        }

        UtenteDAO utenteDAO = new UtenteDAO();

        try {
            if (utenteDAO.emailEsistenteAltroUtente(email.trim(), tutorCorrente.getIdUtente())) {
                request.setAttribute("errore", "Questa e-mail è già utilizzata da un altro account.");
                request.getRequestDispatcher("/modificaProfiloTutor.jsp").forward(request, response);
                return;
            }

            Tutor aggiornato = new Tutor(
                    tutorCorrente.getIdUtente(),
                    nome.trim(),
                    cognome.trim(),
                    email.trim(),
                    passwordFinaleHash,
                    dataDiNascita,
                    bio,
                    tariffaOraria,
                    modalitaSupportate,
                    tutorCorrente.getMediaValutazione()
            );

            if (utenteDAO.aggiornaProfiloTutor(aggiornato)) {
                session.setAttribute("utente", aggiornato);
                response.sendRedirect(request.getContextPath() + "/modificaProfiloTutor.jsp?msg=aggiornato");
            } else {
                request.setAttribute("errore", "Nessuna modifica salvata. Riprova.");
                request.getRequestDispatcher("/modificaProfiloTutor.jsp").forward(request, response);
            }

        } catch (SQLException e) {
            ErrorManager.notificaAnomalia(
                    request, response, "ModificaProfiloTutorServlet",
                    "Errore durante l'aggiornamento del profilo Tutor nel database.", "500", e
            );
        }
    }
}