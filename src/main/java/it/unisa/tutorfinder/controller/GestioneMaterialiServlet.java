package it.unisa.tutorfinder.controller;

import it.unisa.tutorfinder.model.bean.MaterialeDidattico;
import it.unisa.tutorfinder.model.bean.Tutor;
import it.unisa.tutorfinder.model.bean.Utente;
import it.unisa.tutorfinder.model.dao.MaterialeDidatticoDAO;
import it.unisa.tutorfinder.util.ErrorManager;
import it.unisa.tutorfinder.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.UUID;

@WebServlet("/GestioneMaterialiServlet")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,      // 1 MB
        maxFileSize = 1024 * 1024 * 10,       // 10 MB
        maxRequestSize = 1024 * 1024 * 15     // 15 MB
)
public class GestioneMaterialiServlet extends HttpServlet {

    private static final String UPLOAD_DIR = "uploads" + File.separator + "materiali";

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
        MaterialeDidatticoDAO dao = new MaterialeDidatticoDAO();

        try {
            if ("carica".equals(azione)) {
                String titolo = request.getParameter("titolo");
                String idRichiedenteStr = request.getParameter("idRichiedente");
                Part filePart = request.getPart("fileMateriale");

                int idRichiedente = 0;
                try {
                    if (!ValidationUtil.isBlank(idRichiedenteStr)) {
                        idRichiedente = Integer.parseInt(idRichiedenteStr);
                    }
                } catch (NumberFormatException ignored) {}

                String nomeFileOriginale = (filePart != null && filePart.getSubmittedFileName() != null)
                        ? Paths.get(filePart.getSubmittedFileName()).getFileName().toString()
                        : null;
                long dimensioneBytes = (filePart != null) ? filePart.getSize() : 0L;

                // Validazione tramite ValidationUtil (servizio ValidaFileMateriale)
                String erroreValidazione = ValidationUtil.validaFileMateriale(
                        titolo, nomeFileOriginale, dimensioneBytes, idRichiedente
                );
                if (erroreValidazione != null) {
                    request.setAttribute("errore", erroreValidazione);
                    request.getRequestDispatcher("/DashboardTutorServlet").forward(request, response);
                    return;
                }

                // Salvataggio fisico su disco (ManageFileStorage)
                String estensione = nomeFileOriginale.substring(nomeFileOriginale.lastIndexOf('.') + 1).toLowerCase();
                String nomeFileUnivoco = UUID.randomUUID() + "_" + nomeFileOriginale.replaceAll("[^a-zA-Z0-9._-]", "_");

                String appPath = getServletContext().getRealPath("");
                File uploadDir = new File(appPath + File.separator + UPLOAD_DIR);
                if (!uploadDir.exists() && !uploadDir.mkdirs()) {
                    ErrorManager.notificaAnomalia(
                            request, response, "GestioneMaterialiServlet",
                            "Impossibile creare la directory di archiviazione sul server.", "500", null
                    );
                    return;
                }

                String percorsoRelativo = UPLOAD_DIR + File.separator + nomeFileUnivoco;
                filePart.write(appPath + File.separator + percorsoRelativo);

                MaterialeDidattico mat = new MaterialeDidattico();
                mat.setTitolo(titolo.trim());
                mat.setPercorsoFile(percorsoRelativo);
                mat.setFormato(estensione.toUpperCase());
                mat.setIdTutor(tutor.getIdUtente());
                mat.setIdRichiedente(idRichiedente);

                if (dao.doSave(mat)) {
                    response.sendRedirect(request.getContextPath() + "/DashboardTutorServlet?msg=materiale_caricato");
                } else {
                    request.setAttribute("errore", "Errore durante il salvataggio del materiale nel database.");
                    request.getRequestDispatcher("/DashboardTutorServlet").forward(request, response);
                }

            } else if ("aggiorna".equals(azione)) {
                int idMateriale = Integer.parseInt(request.getParameter("idMateriale"));
                String nuovoTitolo = request.getParameter("titolo");

                if (ValidationUtil.isBlank(nuovoTitolo) || nuovoTitolo.trim().length() > 150) {
                    request.setAttribute("errore", "Il titolo del materiale non può essere vuoto o superare 150 caratteri.");
                    request.getRequestDispatcher("/DashboardTutorServlet").forward(request, response);
                    return;
                }

                MaterialeDidattico mat = new MaterialeDidattico();
                mat.setIdMateriale(idMateriale);
                mat.setTitolo(nuovoTitolo.trim());
                mat.setIdTutor(tutor.getIdUtente());

                dao.doUpdate(mat);
                response.sendRedirect(request.getContextPath() + "/DashboardTutorServlet?msg=materiale_aggiornato");

            } else if ("elimina".equals(azione)) {
                int idMateriale = Integer.parseInt(request.getParameter("idMateriale"));
                MaterialeDidattico esistente = dao.doRetrieveByKey(idMateriale);

                if (esistente != null && esistente.getIdTutor() == tutor.getIdUtente()) {
                    if (dao.doDelete(idMateriale, tutor.getIdUtente())) {
                        File fileFisico = new File(getServletContext().getRealPath("") + File.separator + esistente.getPercorsoFile());
                        if (fileFisico.exists()) {
                            fileFisico.delete();
                        }
                    }
                }
                response.sendRedirect(request.getContextPath() + "/DashboardTutorServlet?msg=materiale_eliminato");
            }

        } catch (SQLException e) {
            ErrorManager.notificaAnomalia(
                    request, response, "GestioneMaterialiServlet",
                    "Errore durante la gestione dei materiali didattici.", "500", e
            );
        }
    }
}