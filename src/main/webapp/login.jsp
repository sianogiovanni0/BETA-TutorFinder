<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Accedi - TutorFinder</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=2">
</head>
<body>

<main class="auth-wrapper">
    <section class="auth-card">
        <div class="auth-card-header">
            <a href="${pageContext.request.contextPath}/CercaTutorServlet" class="brand-logo" style="display: flex; align-items: center;">
                <img src="${pageContext.request.contextPath}/images/Logo_TutorFinder.jpeg" alt="TutorFinder" style="height: 100px; width: auto; object-fit: contain;">
            </a>
            <p>Accedi al tuo account</p>
        </div>

        <%-- Messaggi di errore o conferma dalla Servlet --%>
        <c:if test="${not empty requestScope.errore}">
            <div class="alert alert-error">${requestScope.errore}</div>
        </c:if>
        <c:if test="${param.msg == 'registrato'}">
            <div class="alert alert-success">Registrazione completata! Ora puoi accedere.</div>
        </c:if>
        <%-- Messaggi di aggiornamento password con successo --%>
        <c:if test="${param.msg == 'password_aggiornata'}">
            <div class="alert alert-success">Password aggiornata con successo! Accedi con la nuova password.</div>
        </c:if>

        <form action="${pageContext.request.contextPath}/LoginServlet" method="POST">
            <div class="form-group">
                <label for="email">E-mail</label>
                <input type="email" id="email" name="email" class="form-control"
                       placeholder="Inserisci e-mail" value="${param.email}" required>
            </div>

            <div class="form-group">
                <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 0.4rem;">
                    <label for="password" style="margin-bottom: 0;">Password</label>
                    <a href="${pageContext.request.contextPath}/recuperaPassword.jsp"
                       style="font-size: 0.82rem; color: var(--primary-blue); text-decoration: none; font-weight: 500;">
                        Password dimenticata?
                    </a>
                </div>
                <input type="password" id="password" name="password" class="form-control"
                       placeholder="Inserisci password" required>
            </div>
            <button type="submit" class="btn btn-primary" style="margin-top: 0.5rem;">Accedi</button>
        </form>

        <div class="divider">Non hai un account?</div>

        <a href="${pageContext.request.contextPath}/registrazioneRichiedente.jsp" class="btn btn-outline-primary" style="margin-bottom: 0.65rem;">
            Registrati come Richiedente
        </a>
        <a href="${pageContext.request.contextPath}/registrazioneTutor.jsp" class="btn btn-outline-neutral">
            Registrati come Tutor
        </a>
    </section>
</main>

</body>
</html>