package it.unisa.tutorfinder.controller;

import it.unisa.tutorfinder.model.bean.MaterialeDidattico;
import it.unisa.tutorfinder.model.bean.Tutor;
import it.unisa.tutorfinder.model.dao.MaterialeDidatticoDAO;
import it.unisa.tutorfinder.model.dao.PrenotazioneDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.UUID;

@WebServlet("/CaricaMaterialeServlet")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,      // 1 MB
        maxFileSize = 15 * 1024 * 1024,       // 15 MB
        maxRequestSize = 20 * 1024 * 1024     // 20 MB
)
public class CaricaMaterialeServlet extends HttpServlet {

    private static final String UPLOAD_DIR = "uploads_materiali";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !"TUTOR".equals(session.getAttribute("ruolo"))) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        int idTutor = ((Tutor) session.getAttribute("utente")).getIdUtente();
        String azione = request.getParameter("azione");
        MaterialeDidatticoDAO matDAO = new MaterialeDidatticoDAO();

        try {
            if ("elimina".equals(azione)) {
                int idMateriale = Integer.parseInt(request.getParameter("idMateriale"));
                MaterialeDidattico m = matDAO.doRetrieveById(idMateriale);
                if (m != null && m.getIdTutor() == idTutor) {
                    File f = new File(getServletContext().getRealPath("") + File.separator + m.getPercorsoFile());
                    if (f.exists()) f.delete();
                    matDAO.doDelete(idMateriale, idTutor);
                }
                response.sendRedirect(request.getContextPath() + "/DashboardTutorServlet?msg=Materiale+rimosso#sezione-materiali");
                return;
            }

            String titolo = request.getParameter("titolo");
            int idRichiedente = Integer.parseInt(request.getParameter("idRichiedente"));
            Part filePart = request.getPart("fileMateriale");

            // Controllo di dominio: il tutor può caricare file solo per un richiedente che ha prenotato con lui
            PrenotazioneDAO prenDAO = new PrenotazioneDAO();
            boolean studenteValido = prenDAO.doRetrieveStudentiByTutor(idTutor).stream()
                    .anyMatch(s -> s.getIdUtente() == idRichiedente);

            if (!studenteValido || filePart == null || filePart.getSize() == 0) {
                response.sendRedirect(request.getContextPath() + "/DashboardTutorServlet?err=Destinatario+o+file+non+valido#sezione-materiali");
                return;
            }

            String originalName = Paths.get(filePart.getSubmittedFileName()).getFileName().toString();
            String ext = originalName.contains(".")
                    ? originalName.substring(originalName.lastIndexOf('.') + 1).toLowerCase()
                    : "bin";

            String uploadPath = getServletContext().getRealPath("") + File.separator + UPLOAD_DIR;
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) uploadDir.mkdirs();

            String savedFileName = UUID.randomUUID() + "_" + originalName;
            filePart.write(uploadPath + File.separator + savedFileName);

            MaterialeDidattico mat = new MaterialeDidattico();
            mat.setTitolo(titolo);
            mat.setPercorsoFile(UPLOAD_DIR + "/" + savedFileName);
            mat.setFormato(ext);
            mat.setIdTutor(idTutor);
            mat.setIdRichiedente(idRichiedente);

            matDAO.doSave(mat);
            response.sendRedirect(request.getContextPath() + "/DashboardTutorServlet?msg=Materiale+inviato#sezione-materiali");

        } catch (SQLException e) {
            throw new ServletException("Errore caricamento materiale didattico", e);
        }
    }
}