package it.unisa.tutorfinder.controller;

import it.unisa.tutorfinder.model.bean.Tutor;
import it.unisa.tutorfinder.model.bean.Utente;
import it.unisa.tutorfinder.model.dao.PrenotazioneDAO;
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

@WebServlet("/GestionePrenotazioniTutorServlet")
public class GestionePrenotazioniTutorServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        Utente utente = (session != null) ? (Utente) session.getAttribute("utente") : null;

        if (!(utente instanceof Tutor tutor)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String idPrenotazioneStr = request.getParameter("idPrenotazione");
        String nuovoStato = request.getParameter("nuovoStato");

        int idPrenotazione = 0;
        if (!ValidationUtil.isBlank(idPrenotazioneStr)) {
            try {
                idPrenotazione = Integer.parseInt(idPrenotazioneStr.trim());
            } catch (NumberFormatException ignored) {}
        }

        boolean statoAmmesso = "Confermata".equals(nuovoStato)
                || "Completata".equals(nuovoStato)
                || "Annullata".equals(nuovoStato);

        if (idPrenotazione <= 0 || !statoAmmesso) {
            response.sendRedirect(request.getContextPath() + "/DashboardTutorServlet?err=stato_non_valido");
            return;
        }

        PrenotazioneDAO prenotazioneDAO = new PrenotazioneDAO();

        try {
            if (prenotazioneDAO.aggiornaStatoPrenotazione(idPrenotazione, tutor.getIdUtente(), nuovoStato)) {
                response.sendRedirect(request.getContextPath() + "/DashboardTutorServlet?msg=stato_aggiornato");
            } else {
                response.sendRedirect(request.getContextPath() + "/DashboardTutorServlet?err=transizione_non_consentita");
            }
        } catch (SQLException e) {
            ErrorManager.notificaAnomalia(
                    request, response, "GestionePrenotazioniTutorServlet",
                    "Errore durante l'aggiornamento dello stato della prenotazione.", "500", e
            );
        }
    }
}