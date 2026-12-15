package it.unisa.tutorfinder.controller;

import it.unisa.tutorfinder.model.bean.SlotDisponibilita;
import it.unisa.tutorfinder.model.bean.Tutor;
import it.unisa.tutorfinder.model.bean.Utente;
import it.unisa.tutorfinder.model.dao.MateriaDAO;
import it.unisa.tutorfinder.model.dao.SlotDAO;
import it.unisa.tutorfinder.util.ErrorManager;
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
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@WebServlet("/GestioneSlotServlet")
public class GestioneSlotServlet extends HttpServlet {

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

        String azione = request.getParameter("azione");
        SlotDAO slotDAO = new SlotDAO();
        MateriaDAO materiaDAO = new MateriaDAO();

        try {
            if ("aggiungiSlot".equals(azione)) {
                String dataStr = request.getParameter("data");
                String oraInizioStr = request.getParameter("oraInizio");
                String oraFineStr = request.getParameter("oraFine");

                if (ValidationUtil.isBlank(dataStr) || ValidationUtil.isBlank(oraInizioStr) || ValidationUtil.isBlank(oraFineStr)) {
                    response.sendRedirect(request.getContextPath() + "/DashboardTutorServlet?err=dati_slot_mancanti");
                    return;
                }

                Date dataSlot;
                Time oraInizio;
                Time oraFine;
                try {
                    dataSlot = Date.valueOf(dataStr);
                    // Gli input type="time" inviano HH:mm -> aggiungiamo :00 per Time.valueOf
                    oraInizio = Time.valueOf(oraInizioStr.length() == 5 ? oraInizioStr + ":00" : oraInizioStr);
                    oraFine = Time.valueOf(oraFineStr.length() == 5 ? oraFineStr + ":00" : oraFineStr);
                } catch (IllegalArgumentException e) {
                    response.sendRedirect(request.getContextPath() + "/DashboardTutorServlet?err=formato_slot_non_valido");
                    return;
                }

                // Controllo data/ora futura e coerenza oraria
                LocalDate oggi = LocalDate.now();
                if (dataSlot.toLocalDate().isBefore(oggi)
                        || (dataSlot.toLocalDate().isEqual(oggi) && !oraInizio.toLocalTime().isAfter(LocalTime.now()))) {
                    response.sendRedirect(request.getContextPath() + "/DashboardTutorServlet?err=slot_passato");
                    return;
                }
                if (!oraFine.after(oraInizio)) {
                    response.sendRedirect(request.getContextPath() + "/DashboardTutorServlet?err=orario_inverso");
                    return;
                }

                // Controllo sovrapposizione con slot già esistenti nella stessa data
                List<SlotDisponibilita> esistenti = slotDAO.doRetrieveAllByTutor(tutor.getIdUtente());
                for (SlotDisponibilita s : esistenti) {
                    if (s.getData().equals(dataSlot) && !"Annullato".equals(s.getStatoSlot())) {
                        boolean sovrapposto = oraInizio.before(s.getOraFine()) && oraFine.after(s.getOraInizio());
                        if (sovrapposto) {
                            response.sendRedirect(request.getContextPath() + "/DashboardTutorServlet?err=slot_sovrapposto");
                            return;
                        }
                    }
                }

                SlotDisponibilita nuovoSlot = new SlotDisponibilita();
                nuovoSlot.setData(dataSlot);
                nuovoSlot.setOraInizio(oraInizio);
                nuovoSlot.setOraFine(oraFine);
                nuovoSlot.setIdTutor(tutor.getIdUtente());

                if (slotDAO.doSave(nuovoSlot)) {
                    response.sendRedirect(request.getContextPath() + "/DashboardTutorServlet?msg=slot_aggiunto");
                } else {
                    response.sendRedirect(request.getContextPath() + "/DashboardTutorServlet?err=errore_salvataggio_slot");
                }

            } else if ("eliminaSlot".equals(azione)) {
                int idSlot = parseIntSafe(request.getParameter("idSlot"));
                if (idSlot > 0 && slotDAO.doDelete(idSlot, tutor.getIdUtente())) {
                    response.sendRedirect(request.getContextPath() + "/DashboardTutorServlet?msg=slot_eliminato");
                } else {
                    response.sendRedirect(request.getContextPath() + "/DashboardTutorServlet?err=slot_non_eliminabile");
                }

            } else if ("aggiungiMateria".equals(azione)) {
                int idMateria = parseIntSafe(request.getParameter("idMateria"));
                if (idMateria > 0) {
                    materiaDAO.assegnaMateriaTutor(tutor.getIdUtente(), idMateria);
                }
                response.sendRedirect(request.getContextPath() + "/DashboardTutorServlet?msg=materia_aggiunta");

            } else if ("rimuoviMateria".equals(azione)) {
                int idMateria = parseIntSafe(request.getParameter("idMateria"));
                if (idMateria > 0) {
                    materiaDAO.rimuoviMateriaTutor(tutor.getIdUtente(), idMateria);
                }
                response.sendRedirect(request.getContextPath() + "/DashboardTutorServlet?msg=materia_rimossa");
            }

        } catch (SQLException e) {
            ErrorManager.notificaAnomalia(
                    request, response, "GestioneSlotServlet",
                    "Errore di database durante la gestione degli slot o delle materie.", "500", e
            );
        }
    }

    private int parseIntSafe(String val) {
        if (ValidationUtil.isBlank(val)) return 0;
        try {
            return Integer.parseInt(val.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}