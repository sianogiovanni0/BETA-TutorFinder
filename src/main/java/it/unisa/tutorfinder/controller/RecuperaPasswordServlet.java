package it.unisa.tutorfinder.controller;

import it.unisa.tutorfinder.model.dao.UtenteDAO;
import it.unisa.tutorfinder.util.PasswordHasher;
import it.unisa.tutorfinder.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;

@WebServlet("/RecuperaPasswordServlet")
public class RecuperaPasswordServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String azione = request.getParameter("azione");
        UtenteDAO utenteDAO = new UtenteDAO();

        try {
            if ("richiedi".equals(azione)) {
                String email = request.getParameter("email");

                if (!ValidationUtil.isValidEmail(email)) {
                    request.setAttribute("errore", "Inserisci un indirizzo e-mail valido.");
                    request.getRequestDispatcher("/recuperaPassword.jsp").forward(request, response);
                    return;
                }

                if (!utenteDAO.emailEsistente(email.trim())) {
                    request.setAttribute("errore", "Nessun account trovato con questa e-mail.");
                    request.getRequestDispatcher("/recuperaPassword.jsp").forward(request, response);
                    return;
                }

                // Genera token univoco e lo salva in sessione associato all'email
                String token = UUID.randomUUID().toString();
                HttpSession session = request.getSession(true);
                session.setAttribute("resetToken", token);
                session.setAttribute("resetEmail", email.trim());

                String linkReset = request.getContextPath() + "/resetPassword.jsp?token=" + token;
                request.setAttribute("linkReset", linkReset);
                request.getRequestDispatcher("/recuperaPassword.jsp").forward(request, response);

            } else if ("reset".equals(azione)) {
                String token = request.getParameter("token");
                String nuovaPassword = request.getParameter("nuovaPassword");
                String confermaPassword = request.getParameter("confermaPassword");

                HttpSession session = request.getSession(false);
                String sessionToken = (session != null) ? (String) session.getAttribute("resetToken") : null;
                String sessionEmail = (session != null) ? (String) session.getAttribute("resetEmail") : null;

                if (sessionToken == null || !sessionToken.equals(token) || sessionEmail == null) {
                    request.setAttribute("errore", "Link di recupero non valido o scaduto. Richiedilo di nuovo.");
                    request.getRequestDispatcher("/recuperaPassword.jsp").forward(request, response);
                    return;
                }

                if (!ValidationUtil.isValidPassword(nuovaPassword)) {
                    request.setAttribute("errore", "La nuova password deve contenere almeno 6 caratteri.");
                    request.getRequestDispatcher("/resetPassword.jsp?token=" + token).forward(request, response);
                    return;
                }

                if (!ValidationUtil.passwordsMatch(nuovaPassword, confermaPassword)) {
                    request.setAttribute("errore", "Le password inserite non coincidono.");
                    request.getRequestDispatcher("/resetPassword.jsp?token=" + token).forward(request, response);
                    return;
                }

                boolean aggiornata = utenteDAO.aggiornaPasswordByEmail(
                        sessionEmail, PasswordHasher.hash(nuovaPassword)
                );

                if (aggiornata) {
                    session.removeAttribute("resetToken");
                    session.removeAttribute("resetEmail");
                    response.sendRedirect(request.getContextPath() + "/login.jsp?msg=password_aggiornata");
                } else {
                    request.setAttribute("errore", "Impossibile aggiornare la password. Riprova.");
                    request.getRequestDispatcher("/resetPassword.jsp?token=" + token).forward(request, response);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errore", "Errore di connessione al database.");
            request.getRequestDispatcher("/recuperaPassword.jsp").forward(request, response);
        }
    }
}