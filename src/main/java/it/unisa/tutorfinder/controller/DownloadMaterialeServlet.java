package it.unisa.tutorfinder.controller;

import it.unisa.tutorfinder.model.bean.MaterialeDidattico;
import it.unisa.tutorfinder.model.bean.Utente;
import it.unisa.tutorfinder.model.dao.MaterialeDidatticoDAO;
import it.unisa.tutorfinder.util.ErrorManager;
import it.unisa.tutorfinder.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.sql.SQLException;

@WebServlet("/DownloadMaterialeServlet")
public class DownloadMaterialeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Utente utente = (session != null) ? (Utente) session.getAttribute("utente") : null;

        if (utente == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String idMaterialeStr = request.getParameter("idMateriale");
        if (ValidationUtil.isBlank(idMaterialeStr)) {
            ErrorManager.notificaAnomalia(
                    request, response, "DownloadMaterialeServlet",
                    "Identificativo del materiale mancante.", "400", null
            );
            return;
        }

        int idMateriale;
        try {
            idMateriale = Integer.parseInt(idMaterialeStr);
        } catch (NumberFormatException e) {
            ErrorManager.notificaAnomalia(
                    request, response, "DownloadMaterialeServlet",
                    "Identificativo del materiale non valido.", "400", e
            );
            return;
        }

        int idUtenteLoggato = utente.getIdUtente();

        try {
            MaterialeDidatticoDAO dao = new MaterialeDidatticoDAO();
            MaterialeDidattico mat = dao.doRetrieveByKey(idMateriale);

            if (mat == null) {
                ErrorManager.notificaAnomalia(
                        request, response, "DownloadMaterialeServlet",
                        "Il materiale didattico richiesto non esiste.", "404", null
                );
                return;
            }

            // SICUREZZA: solo il Tutor autore o il singolo Richiedente destinatario possono scaricarlo
            if (idUtenteLoggato != mat.getIdTutor() && idUtenteLoggato != mat.getIdRichiedente()) {
                ErrorManager.notificaAnomalia(
                        request, response, "DownloadMaterialeServlet",
                        "Non sei autorizzato ad accedere a questo materiale.", "403", null
                );
                return;
            }

            String basePath = getServletContext().getRealPath("");
            File file = new File(basePath + File.separator + mat.getPercorsoFile());
            if (!file.exists()) {
                ErrorManager.notificaAnomalia(
                        request, response, "DownloadMaterialeServlet",
                        "File non trovato sul server.", "404", null
                );
                return;
            }

            String mimeType = getServletContext().getMimeType(file.getName());
            response.setContentType(mimeType != null ? mimeType : "application/octet-stream");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + file.getName() + "\"");
            Files.copy(file.toPath(), response.getOutputStream());

        } catch (SQLException e) {
            ErrorManager.notificaAnomalia(
                    request, response, "DownloadMaterialeServlet",
                    "Errore di database durante il download del materiale.", "500", e
            );
        }
    }
}