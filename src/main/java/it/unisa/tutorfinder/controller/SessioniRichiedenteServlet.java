package it.unisa.tutorfinder.controller;

import it.unisa.tutorfinder.model.bean.Richiedente;
import it.unisa.tutorfinder.model.bean.Utente;
import it.unisa.tutorfinder.model.dao.PrenotazioneDAO;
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

@WebServlet("/SessioniRichiedenteServlet")
public class SessioniRichiedenteServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Utente utente = (session != null) ? (Utente) session.getAttribute("utente") : null;

        if (!(utente instanceof Richiedente richiedente)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        PrenotazioneDAO prenotazioneDAO = new PrenotazioneDAO();

        try {
            List<Map<String, Object>> prenotazioni = prenotazioneDAO.doRetrieveByRichiedente(richiedente.getIdUtente());
            request.setAttribute("prenotazioniList", prenotazioni);
            request.getRequestDispatcher("/leMieSessioni.jsp").forward(request, response);
        } catch (SQLException e) {
            ErrorManager.notificaAnomalia(
                    request, response, "SessioniRichiedenteServlet",
                    "Errore durante il recupero dello storico prenotazioni.", "500", e
            );
        }
    }
}