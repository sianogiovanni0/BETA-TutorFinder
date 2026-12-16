package it.unisa.tutorfinder.controller;

import it.unisa.tutorfinder.model.bean.Prenotazione;
import it.unisa.tutorfinder.model.bean.Richiedente;
import it.unisa.tutorfinder.model.bean.SlotDisponibilita;
import it.unisa.tutorfinder.model.bean.Tutor;
import it.unisa.tutorfinder.model.bean.Utente;
import it.unisa.tutorfinder.model.dao.PrenotazioneDAO;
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

@WebServlet("/PrenotaSessioneServlet")
public class PrenotaSessioneServlet extends HttpServlet {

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

        String azione = request.getParameter("azione");
        PrenotazioneDAO prenotazioneDAO = new PrenotazioneDAO();

        try {
            if ("prenota".equals(azione)) {
                int idTutor = parseIntSafe(request.getParameter("idTutor"));
                int idSlot = parseIntSafe(request.getParameter("idSlot"));
                int idMateria = parseIntSafe(request.getParameter("idMateria"));
                String modalitaScelta = request.getParameter("modalitaScelta");

                SlotDAO slotDAO = new SlotDAO();
                TutorDAO tutorDAO = new TutorDAO();

                SlotDisponibilita slot = slotDAO.doRetrieveByKey(idSlot);
                Tutor tutor = tutorDAO.doRetrieveByKey(idTutor);

                if (slot == null || tutor == null || slot.getIdTutor() != idTutor) {
                    ErrorManager.notificaAnomalia(
                            request, response, "PrenotaSessioneServlet",
                            "Lo slot o il tutor selezionato non risultano validi.", "400", null
                    );
                    return;
                }

                // Validazione completa tramite ValidationUtil (servizio ValidaDatiPrenotazione)
                String errValidazione = ValidationUtil.validaDatiPrenotazione(
                        idSlot, idMateria, modalitaScelta,
                        tutor.getTariffaOraria(), slot.getData(), slot.getOraInizio(), slot.getOraFine()
                );

                // Verifica compatibilità tra modalità scelta e modalità supportate dal tutor
                if (errValidazione == null && !"Entrambe".equals(tutor.getModalitaSupportate())
                        && !tutor.getModalitaSupportate().equals(modalitaScelta)) {
                    errValidazione = "Il tutor non supporta la modalità selezionata.";
                }

                if (errValidazione != null) {
                    request.setAttribute("errore", errValidazione);
                    request.getRequestDispatcher("/ProfiloTutorServlet?idTutor=" + idTutor).forward(request, response);
                    return;
                }

                Prenotazione p = new Prenotazione();
                p.setModalitaScelta(modalitaScelta);
                p.setTariffa(tutor.getTariffaOraria());
                p.setStato("In Attesa");
                p.setIdRichiedente(richiedente.getIdUtente());
                p.setIdSlot(idSlot);
                p.setIdMateria(idMateria);

                if (prenotazioneDAO.doSave(p)) {
                    response.sendRedirect(request.getContextPath() + "/SessioniRichiedenteServlet?msg=prenotata");
                } else {
                    request.setAttribute("errore", "Lo slot selezionato non è più disponibile. Scegli un altro orario.");
                    request.getRequestDispatcher("/ProfiloTutorServlet?idTutor=" + idTutor).forward(request, response);
                }

            } else if ("annulla".equals(azione)) {
                int idPrenotazione = parseIntSafe(request.getParameter("idPrenotazione"));
                if (idPrenotazione <= 0) {
                    response.sendRedirect(request.getContextPath() + "/SessioniRichiedenteServlet");
                    return;
                }

                if (prenotazioneDAO.annullaPrenotazione24h(idPrenotazione, richiedente.getIdUtente())) {
                    response.sendRedirect(request.getContextPath() + "/SessioniRichiedenteServlet?msg=annullata");
                } else {
                    response.sendRedirect(request.getContextPath() + "/SessioniRichiedenteServlet?err=annullamento_negato");
                }
            }

        } catch (SQLException e) {
            ErrorManager.notificaAnomalia(
                    request, response, "PrenotaSessioneServlet",
                    "Errore di database durante la gestione della prenotazione.", "500", e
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