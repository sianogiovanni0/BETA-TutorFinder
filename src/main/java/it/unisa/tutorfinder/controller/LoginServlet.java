package it.unisa.tutorfinder.controller;

import it.unisa.tutorfinder.model.bean.Richiedente;
import it.unisa.tutorfinder.model.bean.Tutor;
import it.unisa.tutorfinder.model.bean.Utente;
import it.unisa.tutorfinder.model.dao.UtenteDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import it.unisa.tutorfinder.util.ValidationUtil; // <-- IMPORTA ValidationUtil
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        if (!ValidationUtil.isValidEmail(email) || ValidationUtil.isBlank(password)) {
            request.setAttribute("errore", "Inserisci un'e-mail valida e la password.");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        UtenteDAO utenteDAO = new UtenteDAO();

        try {
            Utente utente = utenteDAO.doLogin(email.trim(), password);

            if (utente == null) {
                request.setAttribute("errore", "E-mail o password non validi.");
                request.getRequestDispatcher("/login.jsp").forward(request, response);
                return;
            }

            HttpSession session = request.getSession(true);
            session.setAttribute("utente", utente);

            if (utente instanceof Richiedente) {
                session.setAttribute("ruolo", "RICHIEDENTE");
                response.sendRedirect(request.getContextPath() + "/CercaTutorServlet");
            } else if (utente instanceof Tutor) {
                session.setAttribute("ruolo", "TUTOR");
                response.sendRedirect(request.getContextPath() + "/DashboardTutorServlet");
            } else {
                response.sendRedirect(request.getContextPath() + "/index.jsp");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errore", "Errore interno del server durante l'accesso.");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
        }
    }
}