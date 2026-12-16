package it.unisa.tutorfinder.controller;

import it.unisa.tutorfinder.model.bean.Richiedente;
import it.unisa.tutorfinder.model.bean.Utente;
import it.unisa.tutorfinder.model.dao.MaterialeDidatticoDAO;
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

@WebServlet("/MaterialiRichiedenteServlet")
public class MaterialiRichiedenteServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Utente utente = (session != null) ? (Utente) session.getAttribute("utente") : null;

        if (!(utente instanceof Richiedente richiedente)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        MaterialeDidatticoDAO materialeDAO = new MaterialeDidatticoDAO();

        try {
            List<Map<String, Object>> materiali = materialeDAO.doRetrieveByRichiedente(richiedente.getIdUtente());
            request.setAttribute("materialiList", materiali);
            request.getRequestDispatcher("/materialiRichiedente.jsp").forward(request, response);
        } catch (SQLException e) {
            ErrorManager.notificaAnomalia(
                    request, response, "MaterialiRichiedenteServlet",
                    "Errore durante il recupero dei materiali didattici.", "500", e
            );
        }
    }
}