package it.unisa.tutorfinder.controller;

import it.unisa.tutorfinder.model.bean.MaterialeDidattico;
import it.unisa.tutorfinder.model.dao.MaterialeDidatticoDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.nio.file.Files;
import java.sql.SQLException;

@WebServlet("/DownloadMaterialeServlet")
public class DownloadMaterialeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("idUtente") == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        int idUtenteLoggato = (Integer) session.getAttribute("idUtente");
        int idMateriale = Integer.parseInt(request.getParameter("idMateriale"));

        try {
            MaterialeDidatticoDAO dao = new MaterialeDidatticoDAO();
            MaterialeDidattico mat = dao.doRetrieveById(idMateriale);

            if (mat == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            // SICUREZZA: solo il Tutor autore o il singolo Richiedente destinatario possono scaricarlo
            if (idUtenteLoggato != mat.getIdTutor() && idUtenteLoggato != mat.getIdRichiedente()) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Non sei autorizzato ad accedere a questo materiale.");
                return;
            }

            File file = new File(getServletContext().getRealPath("") + File.separator + mat.getPercorsoFile());
            if (!file.exists()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "File non trovato sul server.");
                return;
            }

            String mimeType = getServletContext().getMimeType(file.getName());
            response.setContentType(mimeType != null ? mimeType : "application/octet-stream");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + file.getName() + "\"");
            Files.copy(file.toPath(), response.getOutputStream());

        } catch (SQLException e) {
            throw new ServletException("Errore durante il download del materiale", e);
        }
    }
}