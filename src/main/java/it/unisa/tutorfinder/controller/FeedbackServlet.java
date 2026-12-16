package it.unisa.tutorfinder.controller;

import it.unisa.tutorfinder.model.bean.Recensione;
import it.unisa.tutorfinder.model.bean.Richiedente;
import it.unisa.tutorfinder.model.bean.Utente;
import it.unisa.tutorfinder.model.dao.RecensioneDAO;
import it.unisa.tutorfinder.util.ErrorManager;
import it.unisa.tutorfinder.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

@WebServlet("/FeedbackServlet")
public class FeedbackServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Utente utente = (session != null) ? (Utente) session.getAttribute("utente") : null;

        if (!(utente instanceof Richiedente richiedente)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        int idPrenotazione;
        try {
            idPrenotazione = Integer.parseInt(request.getParameter("idPrenotazione"));
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/SessioniRichiedenteServlet");
            return;
        }

        RecensioneDAO recensioneDAO = new RecensioneDAO();

        try {
            Map<String, Object> dettagli = recensioneDAO.getDettagliPrenotazioneValutabile(
                    idPrenotazione, richiedente.getIdUtente()
            );

            if (dettagli == null || !"Completata".equals(dettagli.get("stato"))
                    || Boolean.TRUE.equals(dettagli.get("giaRecensita"))) {
                response.sendRedirect(request.getContextPath() + "/SessioniRichiedenteServlet");
                return;
            }

            request.setAttribute("sessione", dettagli);
            request.getRequestDispatcher("/valutazioneSessione.jsp").forward(request, response);

        } catch (SQLException e) {
            ErrorManager.notificaAnomalia(
                    request, response, "FeedbackServlet",
                    "Errore durante il caricamento della sessione da valutare.", "500", e
            );
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        Utente utente = (session != null) ? (Utente) session.getAttribute("utente") : null;

        if (!(utente instanceof Richiedente richiedente)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        int idPrenotazione;
        int valutazione;
        try {
            idPrenotazione = Integer.parseInt(request.getParameter("idPrenotazione"));
            valutazione = Integer.parseInt(request.getParameter("valutazione"));
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/SessioniRichiedenteServlet");
            return;
        }

        String commento = request.getParameter("commento");
        RecensioneDAO recensioneDAO = new RecensioneDAO();

        try {
            Map<String, Object> dettagli = recensioneDAO.getDettagliPrenotazioneValutabile(
                    idPrenotazione, richiedente.getIdUtente()
            );

            if (dettagli == null || !"Completata".equals(dettagli.get("stato"))
                    || Boolean.TRUE.equals(dettagli.get("giaRecensita"))) {
                response.sendRedirect(request.getContextPath() + "/SessioniRichiedenteServlet");
                return;
            }

            String erroreValidazione = ValidationUtil.validaDatiFeedback(idPrenotazione, valutazione, commento);
            if (erroreValidazione != null) {
                request.setAttribute("errore", erroreValidazione);
                request.setAttribute("sessione", dettagli);
                request.getRequestDispatcher("/valutazioneSessione.jsp").forward(request, response);
                return;
            }

            int idTutor = (int) dettagli.get("idTutor");
            Recensione recensione = new Recensione(
                    valutazione,
                    commento,
                    new java.sql.Date(System.currentTimeMillis()),
                    idPrenotazione
            );

            if (recensioneDAO.doSaveAndUpdateMedia(recensione, idTutor)) {
                response.sendRedirect(request.getContextPath() + "/SessioniRichiedenteServlet?msg=recensita");
            } else {
                request.setAttribute("errore", "Impossibile salvare la recensione. Riprova.");
                request.setAttribute("sessione", dettagli);
                request.getRequestDispatcher("/valutazioneSessione.jsp").forward(request, response);
            }

        } catch (SQLException e) {
            ErrorManager.notificaAnomalia(
                    request, response, "FeedbackServlet",
                    "Errore durante il salvataggio della recensione.", "500", e
            );
        }
    }
}