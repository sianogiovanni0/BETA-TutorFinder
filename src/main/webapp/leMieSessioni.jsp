<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<c:if test="${empty sessionScope.utente or sessionScope.ruolo != 'RICHIEDENTE'}">
  <c:redirect url="/login.jsp"/>
</c:if>

<!DOCTYPE html>
<html lang="it">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Le mie Sessioni - TutorFinder</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=2">
</head>
<body>

<header class="navbar">
  <div class="navbar-inner" style="max-width: 1180px;">
    <a href="${pageContext.request.contextPath}/CercaTutorServlet" class="brand-logo" style="display: flex; align-items: center;">
      <img src="${pageContext.request.contextPath}/images/Logo_TutorFinder.jpeg" alt="TutorFinder" style="height: 100px; width: auto; object-fit: contain;">
    </a>

    <div class="nav-actions" style="margin-right: 0; gap: 0.75rem; display: flex; align-items: center;">
      <a href="${pageContext.request.contextPath}/CercaTutorServlet" class="btn btn-outline-neutral nav-btn">
        ‹ Cerca Tutor
      </a>

      <div class="user-menu" style="position: relative;">
        <button type="button" id="userMenuBtn" class="btn btn-outline-primary nav-btn"
                style="display: flex; width: auto; align-items: center; gap: 0.4rem;">
          <span>${sessionScope.utente.nome} ${sessionScope.utente.cognome}</span>
          <span style="font-size: 0.75rem;">▾</span>
        </button>

        <div id="userDropdown" class="user-dropdown">
          <a href="${pageContext.request.contextPath}/modificaProfilo.jsp">Il mio Profilo</a>
          <a href="${pageContext.request.contextPath}/CercaTutorServlet">Cerca Tutor</a>
          <span class="active-page">Le mie Sessioni</span>
          <a href="${pageContext.request.contextPath}/MaterialiRichiedenteServlet">Materiali Didattici</a>
          <div style="height: 1px; background-color: var(--border-subtle); margin: 0.35rem 0;"></div>
          <a href="${pageContext.request.contextPath}/LogoutServlet" style="color: #B91C1C; font-weight: 600;">Esci</a>
        </div>
      </div>
    </div>
  </div>
</header>

<main style="max-width: 1080px; margin: 2rem auto; padding: 0 1.25rem;">

  <div style="margin-bottom: 1.5rem;">
    <h1 style="font-size: 1.55rem; font-weight: 700; color: var(--text-dark); margin-bottom: 0.25rem;">
      Le mie Sessioni
    </h1>
    <p style="font-size: 0.92rem; color: var(--text-muted);">
      Monitora lo stato delle tue prenotazioni. Puoi annullare una lezione fino a 24 ore prima dell'inizio.
    </p>
  </div>

  <c:if test="${param.msg == 'prenotata'}">
    <div class="alert alert-success">Richiesta di prenotazione inviata con successo! In attesa di conferma dal tutor.</div>
  </c:if>
  <c:if test="${param.msg == 'annullata'}">
    <div class="alert alert-success">Prenotazione annullata con successo. Lo slot è stato liberato.</div>
  </c:if>
  <c:if test="${param.err == 'annullamento_negato'}">
    <div class="alert alert-error">Impossibile annullare: devono mancare almeno 24 ore all'inizio della lezione.</div>
  </c:if>

  <c:choose>
    <c:when test="${empty prenotazioniList}">
      <section class="auth-card" style="max-width: 540px; text-align: center;">
        <p style="color: var(--text-muted); margin-bottom: 1.25rem;">
          Non hai ancora effettuato alcuna prenotazione.
        </p>
        <a href="${pageContext.request.contextPath}/CercaTutorServlet" class="btn btn-primary">
          Trova un Tutor
        </a>
      </section>
    </c:when>
    <c:otherwise>
      <div style="display: flex; flex-direction: column; gap: 1rem;">
        <c:forEach var="p" items="${prenotazioniList}">
          <article class="auth-card" style="max-width: 100%; margin: 0; padding: 1.25rem 1.5rem;">
            <div style="display: flex; flex-wrap: wrap; justify-content: space-between; align-items: center; gap: 1rem;">

              <div>
                <div style="display: flex; align-items: center; gap: 0.65rem; margin-bottom: 0.35rem;">
                  <h2 style="font-size: 1.1rem; font-weight: 700; color: var(--text-dark); margin: 0;">
                      ${p.nomeMateria}
                  </h2>
                  <c:choose>
                    <c:when test="${p.stato == 'In Attesa'}">
                      <span style="background: #FEF3C7; color: #92400E; font-size: 0.78rem; font-weight: 700; padding: 0.2rem 0.65rem; border-radius: 999px;">
                        In Attesa
                      </span>
                    </c:when>
                    <c:when test="${p.stato == 'Confermata'}">
                      <span style="background: #DBEAFE; color: #1E40AF; font-size: 0.78rem; font-weight: 700; padding: 0.2rem 0.65rem; border-radius: 999px;">
                        Confermata
                      </span>
                    </c:when>
                    <c:when test="${p.stato == 'Completata'}">
                      <span style="background: #D1FAE5; color: #065F46; font-size: 0.78rem; font-weight: 700; padding: 0.2rem 0.65rem; border-radius: 999px;">
                        Completata
                      </span>
                    </c:when>
                    <c:otherwise>
                      <span style="background: #FEE2E2; color: #991B1B; font-size: 0.78rem; font-weight: 700; padding: 0.2rem 0.65rem; border-radius: 999px;">
                        Annullata
                      </span>
                    </c:otherwise>
                  </c:choose>
                </div>

                <div style="font-size: 0.9rem; color: var(--text-muted);">
                  Tutor: <strong style="color: var(--text-dark);">${p.nomeTutor} ${p.cognomeTutor}</strong>
                  • Data: <strong>${p.dataLezione}</strong> (${p.oraInizio} - ${p.oraFine})
                  • Modalità: <strong>${p.modalitaScelta}</strong>
                </div>
              </div>

              <div style="display: flex; align-items: center; gap: 1rem;">
                <div style="text-align: right;">
                  <div style="font-size: 1.05rem; font-weight: 700; color: var(--primary-blue);">
                    <fmt:formatNumber value="${p.tariffa}" type="number" minFractionDigits="2" maxFractionDigits="2"/> €/h
                  </div>
                  <div style="font-size: 0.8rem; color: var(--text-muted);">
                    Durata: ${p.oreLezione} h
                  </div>
                </div>

                  <%-- Azione Annulla (solo se mancano >= 24 ore) --%>
                <c:if test="${p.annullabile24h}">
                  <form action="${pageContext.request.contextPath}/PrenotaSessioneServlet" method="POST"
                        onsubmit="return confirm('Vuoi davvero annullare questa prenotazione?');">
                    <input type="hidden" name="azione" value="annulla">
                    <input type="hidden" name="idPrenotazione" value="${p.idPrenotazione}">
                    <button type="submit" class="btn btn-outline-neutral"
                            style="width: auto; padding: 0.45rem 0.9rem; font-size: 0.85rem; color: #B91C1C; border-color: #FCA5A5;">
                      Annulla
                    </button>
                  </form>
                </c:if>

                  <%-- Rimando alla pagina separata dei Feedback se Completata --%>
                <c:if test="${p.stato == 'Completata' and not p.giaRecensita}">
                  <a href="${pageContext.request.contextPath}/FeedbackServlet?idPrenotazione=${p.idPrenotazione}"
                     class="btn btn-primary" style="width: auto; padding: 0.45rem 0.9rem; font-size: 0.85rem;">
                    Lascia Recensione
                  </a>
                </c:if>
              </div>

            </div>
          </article>
        </c:forEach>
      </div>
    </c:otherwise>
  </c:choose>
</main>

<script>
  const userMenuBtn = document.getElementById("userMenuBtn");
  const userDropdown = document.getElementById("userDropdown");
  userMenuBtn.addEventListener("click", (e) => {
    e.stopPropagation();
    userDropdown.classList.toggle("open");
  });
  document.addEventListener("click", () => userDropdown.classList.remove("open"));
</script>

</body>
</html>