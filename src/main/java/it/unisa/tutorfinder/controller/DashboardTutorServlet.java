package it.unisa.tutorfinder.controller;

import it.unisa.tutorfinder.model.bean.Materia;
import it.unisa.tutorfinder.model.bean.SlotDisponibilita;
import it.unisa.tutorfinder.model.bean.Tutor;
import it.unisa.tutorfinder.model.bean.Utente;
import it.unisa.tutorfinder.model.dao.MateriaDAO;
import it.unisa.tutorfinder.model.dao.MaterialeDidatticoDAO;
import it.unisa.tutorfinder.model.dao.PrenotazioneDAO;
import it.unisa.tutorfinder.model.dao.SlotDAO;
import it.unisa.tutorfinder.model.dao.TutorDAO;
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

@WebServlet("/DashboardTutorServlet")
public class DashboardTutorServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Utente utente = (session != null) ? (Utente) session.getAttribute("utente") : null;

        if (!(utente instanceof Tutor tutorSessione)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        int idTutor = tutorSessione.getIdUtente();

        TutorDAO tutorDAO = new TutorDAO();
        MateriaDAO materiaDAO = new MateriaDAO();
        SlotDAO slotDAO = new SlotDAO();
        PrenotazioneDAO prenotazioneDAO = new PrenotazioneDAO();
        MaterialeDidatticoDAO materialeDAO = new MaterialeDidatticoDAO();

        try {
            // Aggiorna eventuali variazioni su media valutazione / profilo
            Tutor tutorAggiornato = tutorDAO.doRetrieveByKey(idTutor);
            if (tutorAggiornato != null) {
                session.setAttribute("utente", tutorAggiornato);
            }

            List<Materia> tutteMaterie = materiaDAO.doRetrieveAll();
            List<Materia> materieInsegnate = materiaDAO.doRetrieveByTutor(idTutor);
            List<SlotDisponibilita> slots = slotDAO.doRetrieveAllByTutor(idTutor);
            List<Map<String, Object>> prenotazioni = prenotazioneDAO.doRetrieveByTutor(idTutor);
            Map<String, Object> reportOre = prenotazioneDAO.generaReportOreTutor(idTutor);
            List<Map<String, Object>> studenti = prenotazioneDAO.doRetrieveStudentiByTutor(idTutor);
            List<Map<String, Object>> materiali = materialeDAO.doRetrieveByTutor(idTutor, null);

            request.setAttribute("tutteMaterie", tutteMaterie);
            request.setAttribute("materieInsegnate", materieInsegnate);
            request.setAttribute("slotsList", slots);
            request.setAttribute("prenotazioniList", prenotazioni);
            request.setAttribute("reportOre", reportOre);
            request.setAttribute("studentiList", studenti);
            request.setAttribute("materialiList", materiali);

            request.getRequestDispatcher("/dashboardTutor.jsp").forward(request, response);

        } catch (SQLException e) {
            ErrorManager.notificaAnomalia(
                    request, response, "DashboardTutorServlet",
                    "Errore durante il caricamento della dashboard del tutor.", "500", e
            );
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}