package it.unisa.tutorfinder.controller;

import it.unisa.tutorfinder.model.bean.Tutor;
import it.unisa.tutorfinder.model.bean.Utente;
import it.unisa.tutorfinder.model.dao.RecensioneDAO;
import it.unisa.tutorfinder.model.dao.UtenteDAO;
import it.unisa.tutorfinder.util.ErrorManager;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@WebServlet("/RecensioniTutorServlet")
public class RecensioniTutorServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Utente utente = (session != null) ? (Utente) session.getAttribute("utente") : null;

        if (!(utente instanceof Tutor tutor)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        RecensioneDAO recensioneDAO = new RecensioneDAO();
        UtenteDAO utenteDAO = new UtenteDAO();

        try {
            // Aggiorna la media valutazione del tutor in sessione con il dato più recente dal DB
            Utente aggiornato = utenteDAO.selezionaProfiloUtente(tutor.getIdUtente());
            if (aggiornato instanceof Tutor tutorAggiornato) {
                session.setAttribute("utente", tutorAggiornato);
            }

            List<Map<String, Object>> recensioni = recensioneDAO.doRetrieveByTutor(tutor.getIdUtente());
            request.setAttribute("recensioniList", recensioni);
            request.getRequestDispatcher("/recensioniTutor.jsp").forward(request, response);

        } catch (SQLException e) {
            ErrorManager.notificaAnomalia(
                    request, response, "RecensioniTutorServlet",
                    "Errore durante il recupero delle recensioni ricevute.", "500", e
            );
        }
    }
}