package it.unisa.tutorfinder.controller;

import it.unisa.tutorfinder.model.bean.Materia;
import it.unisa.tutorfinder.model.bean.Richiedente;
import it.unisa.tutorfinder.model.bean.Tutor;
import it.unisa.tutorfinder.model.bean.Utente;
import it.unisa.tutorfinder.model.dao.MateriaDAO;
import it.unisa.tutorfinder.model.dao.TutorDAO;
import it.unisa.tutorfinder.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/CercaTutorServlet")
public class CercaTutorServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Utente utente = (session != null) ? (Utente) session.getAttribute("utente") : null;

        if (!(utente instanceof Richiedente richiedente)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String idMateriaStr = request.getParameter("idMateria");
        String keyword = request.getParameter("keyword");
        String modalita = request.getParameter("modalita");
        String tariffaMaxStr = request.getParameter("tariffaMax");
        String ordinamento = request.getParameter("ordinamento");
        String mostraTutti = request.getParameter("mostraTutti");

        // Validazione e parsing ID Materia
        Integer idMateria = null;
        if (!ValidationUtil.isBlank(idMateriaStr)) {
            try {
                int parsedId = Integer.parseInt(idMateriaStr);
                if (parsedId > 0) {
                    idMateria = parsedId;
                }
            } catch (NumberFormatException ignored) {}
        }

        // Validazione e parsing Tariffa Massima tramite ValidationUtil
        BigDecimal tariffaMax = null;
        if (!ValidationUtil.isBlank(tariffaMaxStr)) {
            try {
                BigDecimal parsedTariffa = new BigDecimal(tariffaMaxStr);
                if (ValidationUtil.isValidTariffa(parsedTariffa)) {
                    tariffaMax = parsedTariffa;
                }
            } catch (NumberFormatException ignored) {}
        }

        // Validazione Modalità (ammesse solo 'Online' o 'In Presenza' nei filtri)
        if (!ValidationUtil.isBlank(modalita)
                && !"Online".equalsIgnoreCase(modalita)
                && !"In Presenza".equalsIgnoreCase(modalita)) {
            modalita = null;
        }

        // Verifica se l'utente ha applicato almeno un filtro manuale
        boolean filtriAttivi = (idMateria != null)
                || !ValidationUtil.isBlank(keyword)
                || !ValidationUtil.isBlank(modalita)
                || (tariffaMax != null)
                || "true".equalsIgnoreCase(mostraTutti);

        // Se non ci sono filtri manuali, filtra di default per il Corso di Laurea del richiedente
        String filtroFacoltaDefault = filtriAttivi ? null : richiedente.getCorsoDiLaurea();

        TutorDAO tutorDAO = new TutorDAO();
        MateriaDAO materiaDAO = new MateriaDAO();

        try {
            List<Tutor> tutorTrovati = tutorDAO.cercaTutor(
                    filtroFacoltaDefault, idMateria, keyword, modalita, tariffaMax, ordinamento
            );

            // Fallback: se al primo accesso non ci sono tutor per quella facoltà, mostra comunque tutti
            boolean filtroFacoltaApplicato = (filtroFacoltaDefault != null && !tutorTrovati.isEmpty());
            if (filtroFacoltaDefault != null && tutorTrovati.isEmpty()) {
                tutorTrovati = tutorDAO.cercaTutor(null, null, null, null, null, ordinamento);
            }

            List<Materia> listaMaterie = materiaDAO.doRetrieveAll();

            request.setAttribute("tutorList", tutorTrovati);
            request.setAttribute("materieList", listaMaterie);
            request.setAttribute("filtroFacoltaApplicato", filtroFacoltaApplicato);

            request.getRequestDispatcher("/cercaTutor.jsp").forward(request, response);

        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errore", "Errore durante il caricamento dei tutor.");
            request.getRequestDispatcher("/cercaTutor.jsp").forward(request, response);
        }
    }
}