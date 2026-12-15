<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="it">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Errore - TutorFinder</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=2">
</head>
<body>

<main class="auth-wrapper">
  <section class="auth-card" style="max-width: 480px; text-align: center;">
    <a href="${pageContext.request.contextPath}/CercaTutorServlet" class="brand-logo" style="display: flex; align-items: center;">
      <img src="${pageContext.request.contextPath}/images/Logo_TutorFinder.jpeg" alt="TutorFinder" style="height: 100px; width: auto; object-fit: contain;">
    </a>

    <div style="display: inline-block; background-color: #FEF2F2; color: #B91C1C; font-weight: 700;
                        font-size: 0.85rem; padding: 0.35rem 0.85rem; border-radius: 999px; margin-bottom: 1rem;">
      Errore ${not empty requestScope.codiceErrore ? requestScope.codiceErrore : pageContext.errorData.statusCode}
    </div>

    <h1 style="font-size: 1.45rem; font-weight: 700; color: var(--text-dark); margin-bottom: 0.65rem;">
      Si è verificato un problema
    </h1>

    <p style="font-size: 0.95rem; color: var(--text-muted); line-height: 1.55; margin-bottom: 1.75rem;">
      <c:choose>
        <c:when test="${not empty requestScope.messaggioErrore}">
          ${requestScope.messaggioErrore}
        </c:when>
        <c:when test="${pageContext.errorData.statusCode == 404}">
          La pagina o la risorsa richiesta non è stata trovata.
        </c:when>
        <c:otherwise>
          Impossibile completare l'operazione richiesta in questo momento. Riprova più tardi.
        </c:otherwise>
      </c:choose>
    </p>
    <c:choose>
      <c:when test="${sessionScope.ruolo == 'TUTOR'}">
        <a href="${pageContext.request.contextPath}/DashboardTutorServlet" class="btn btn-primary">
          Torna alla Dashboard
        </a>
      </c:when>
      <c:when test="${sessionScope.ruolo == 'RICHIEDENTE'}">
        <a href="${pageContext.request.contextPath}/CercaTutorServlet" class="btn btn-primary">
          Torna alla Home
        </a>
      </c:when>
      <c:otherwise>
        <a href="${pageContext.request.contextPath}/index.jsp" class="btn btn-primary">
          Torna alla Home
        </a>
      </c:otherwise>
    </c:choose>
  </section>
</main>

</body>
</html>