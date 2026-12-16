<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="it">
  <head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Nuova Password - TutorFinder</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=2">
  </head>
  <body>
    <main class="auth-wrapper">
      <section class="auth-card">
        <div class="auth-card-header">
          <a href="${pageContext.request.contextPath}/CercaTutorServlet" class="brand-logo" style="display: flex; align-items: center;">
            <img src="${pageContext.request.contextPath}/images/Logo_TutorFinder.jpeg" alt="TutorFinder" style="height: 100px; width: auto; object-fit: contain;">
          </a>
          <p>Imposta una nuova password</p>
        </div>

        <c:if test="${not empty requestScope.errore}">
          <div class="alert alert-error">${requestScope.errore}</div>
        </c:if>

        <form action="${pageContext.request.contextPath}/RecuperaPasswordServlet" method="POST">
          <input type="hidden" name="azione" value="reset">
          <input type="hidden" name="token" value="${param.token}">

          <div class="form-group">
            <label for="nuovaPassword">Nuova Password *</label>
            <input type="password" id="nuovaPassword" name="nuovaPassword" class="form-control"
                   minlength="6" required>
          </div>

          <div class="form-group">
            <label for="confermaPassword">Conferma Nuova Password *</label>
            <input type="password" id="confermaPassword" name="confermaPassword" class="form-control"
                   minlength="6" required>
          </div>

          <button type="submit" class="btn btn-primary">Salva nuova password</button>
        </form>
      </section>
    </main>
  </body>
</html>