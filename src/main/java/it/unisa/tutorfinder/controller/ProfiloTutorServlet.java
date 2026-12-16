package it.unisa.tutorfinder.controller;

import it.unisa.tutorfinder.model.bean.Materia;
import it.unisa.tutorfinder.model.bean.Richiedente;
import it.unisa.tutorfinder.model.bean.SlotDisponibilita;
import it.unisa.tutorfinder.model.bean.Tutor;
import it.unisa.tutorfinder.model.bean.Utente;
import it.unisa.tutorfinder.model.dao.MateriaDAO;
import it.unisa.tutorfinder.model.dao.SlotDAO;
import it.unisa.tutorfinder.model.dao.TutorDAO;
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
import java.util.List;

@WebServlet("/ProfiloTutorServlet")
public class ProfiloTutorServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Utente utente = (session != null) ? (Utente) session.getAttribute("utente") : null;

        if (!(utente instanceof Richiedente)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String idTutorStr = request.getParameter("idTutor");
        if (ValidationUtil.isBlank(idTutorStr)) {
            response.sendRedirect(request.getContextPath() + "/CercaTutorServlet");
            return;
        }

        int idTutor;
        try {
            idTutor = Integer.parseInt(idTutorStr);
        } catch (NumberFormatException e) {
            ErrorManager.notificaAnomalia(
                    request, response, "ProfiloTutorServlet",
                    "Identificativo del tutor non valido.", "400", e
            );
            return;
        }

        TutorDAO tutorDAO = new TutorDAO();
        MateriaDAO materiaDAO = new MateriaDAO();
        SlotDAO slotDAO = new SlotDAO();

        try {
            Tutor tutor = tutorDAO.doRetrieveByKey(idTutor);
            if (tutor == null) {
                ErrorManager.notificaAnomalia(
                        request, response, "ProfiloTutorServlet",
                        "Il tutor selezionato non è stato trovato.", "404", null
                );
                return;
            }

            List<Materia> materieTutor = materiaDAO.doRetrieveByTutor(idTutor);
            List<SlotDisponibilita> slotDisponibili = slotDAO.doRetrieveDisponibiliByTutor(idTutor);

            request.setAttribute("tutor", tutor);
            request.setAttribute("materieTutor", materieTutor);
            request.setAttribute("slotDisponibili", slotDisponibili);

            request.getRequestDispatcher("/profiloTutor.jsp").forward(request, response);

        } catch (SQLException e) {
            ErrorManager.notificaAnomalia(
                    request, response, "ProfiloTutorServlet",
                    "Errore durante il caricamento del profilo del tutor.", "500", e
            );
        }
    }
}