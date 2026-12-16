<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="it">
  <head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Recupera Password - TutorFinder</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=2">
  </head>
  <body>
    <main class="auth-wrapper">
      <section class="auth-card">
        <div style="text-align: center; margin-bottom: 1rem;">
          <a href="${pageContext.request.contextPath}/CercaTutorServlet" class="brand-logo" style="display: flex; align-items: center;">
            <img src="${pageContext.request.contextPath}/images/Logo_TutorFinder.jpeg" alt="TutorFinder" style="height: 100px; width: auto; object-fit: contain;">
          </a>
        </div>

        <div style="margin-bottom: 1.25rem;">
          <a href="${pageContext.request.contextPath}/login.jsp" style="color: var(--text-muted); text-decoration: none; font-size: 0.9rem;">
            ‹ Torna al login
          </a>
        </div>

        <div class="auth-card-header">
          <h1 style="font-size: 1.4rem; font-weight: 700; margin-bottom: 0.35rem;">Recupera Password</h1>
          <p style="font-size: 0.9rem; color: var(--text-muted); font-weight: 400;">
            Inserisci la tua e-mail per ricevere il link di reimpostazione.
          </p>
        </div>

        <c:if test="${not empty requestScope.errore}">
          <div class="alert alert-error">${requestScope.errore}</div>
        </c:if>

        <%-- Simulazione invio e-mail con link diretto al form di reset --%>
        <c:if test="${not empty requestScope.linkReset}">
          <div class="alert alert-success" style="text-align: left; line-height: 1.5;">
            <strong>E-mail inviata!</strong><br>
            Per reimpostare la password clicca sul seguente link:<br>
            <a href="${requestScope.linkReset}" style="color: var(--primary-blue); font-weight: 600; word-break: break-all;">
              Reimposta la tua password ora →
            </a>
          </div>
        </c:if>

        <form action="${pageContext.request.contextPath}/RecuperaPasswordServlet" method="POST">
          <input type="hidden" name="azione" value="richiedi">

          <div class="form-group">
            <label for="email">E-mail registrata</label>
            <input type="email" id="email" name="email" class="form-control"
                   placeholder="esempio@mail.com" value="${param.email}" required>
          </div>

          <button type="submit" class="btn btn-primary">Invia link di recupero</button>
        </form>
      </section>
    </main>
  </body>
</html>