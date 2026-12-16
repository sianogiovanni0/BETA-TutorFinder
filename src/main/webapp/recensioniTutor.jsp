<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<c:if test="${empty sessionScope.utente or sessionScope.ruolo != 'TUTOR'}">
    <c:redirect url="/login.jsp"/>
</c:if>

<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Recensioni Ricevute - TutorFinder</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=2">
</head>
<body>

<header class="navbar">
    <div class="navbar-inner" style="max-width: 1180px;">
        <a href="${pageContext.request.contextPath}/DashboardTutorServlet" class="brand-logo" style="display: flex; align-items: center;">
            <img src="${pageContext.request.contextPath}/images/Logo_TutorFinder.jpeg" alt="TutorFinder" style="height: 48px; width: auto; object-fit: contain;">
        </a>

        <div class="nav-actions" style="margin-right: 0; gap: 0.75rem; display: flex; align-items: center;">
            <a href="${pageContext.request.contextPath}/DashboardTutorServlet" class="btn btn-outline-neutral nav-btn" style="white-space: nowrap;">
                ‹ Dashboard
            </a>

            <div class="user-menu" style="position: relative;">
                <button type="button" id="userMenuBtn" class="btn btn-outline-primary nav-btn"
                        style="width: auto; white-space: nowrap; display: flex; align-items: center; gap: 0.4rem;">
                    <span>${sessionScope.utente.nome} ${sessionScope.utente.cognome}</span>
                    <span style="font-size: 0.75rem;">▾</span>
                </button>

                <div id="userDropdown" class="user-dropdown">
                    <a href="${pageContext.request.contextPath}/DashboardTutorServlet">Dashboard</a>
                    <a href="${pageContext.request.contextPath}/modificaProfiloTutor.jsp">Il mio Profilo</a>
                    <span class="active-page">Recensioni Ricevute</span>
                    <div style="height: 1px; background-color: var(--border-subtle); margin: 0.35rem 0;"></div>
                    <a href="${pageContext.request.contextPath}/LogoutServlet" style="color: #B91C1C; font-weight: 600;">Esci</a>
                </div>
            </div>
        </div>
    </div>
</header>

<main style="max-width: 1080px; margin: 2rem auto; padding: 0 1.25rem;">

    <div style="display: flex; flex-wrap: wrap; justify-content: space-between; align-items: center; gap: 1rem; margin-bottom: 1.5rem;">
        <div>
            <h1 style="font-size: 1.55rem; font-weight: 700; color: var(--text-dark); margin-bottom: 0.25rem;">
                Recensioni Ricevute
            </h1>
            <p style="font-size: 0.92rem; color: var(--text-muted);">
                Consulta i feedback lasciati dagli studenti al termine delle sessioni completate.
            </p>
        </div>

        <%-- Riepilogo Media Valutazione --%>
        <div style="background: #FFFFFF; border: 1px solid var(--border-subtle); border-radius: 14px; padding: 0.85rem 1.25rem; text-align: right;">
            <div style="font-size: 0.8rem; color: var(--text-muted); font-weight: 600; text-transform: uppercase;">
                Media Valutazione
            </div>
            <div style="font-size: 1.35rem; font-weight: 800; color: var(--primary-blue);">
                ★ <fmt:formatNumber value="${sessionScope.utente.mediaValutazione}" type="number" minFractionDigits="2" maxFractionDigits="2"/> / 5.00
            </div>
        </div>
    </div>

    <c:choose>
        <c:when test="${empty recensioniList}">
            <section class="auth-card" style="max-width: 540px; text-align: center;">
                <p style="color: var(--text-muted); margin-bottom: 1.25rem;">
                    Non hai ancora ricevuto alcuna recensione dagli studenti.
                </p>
                <a href="${pageContext.request.contextPath}/DashboardTutorServlet" class="btn btn-primary">
                    Torna alla Dashboard
                </a>
            </section>
        </c:when>
        <c:otherwise>
            <div style="display: flex; flex-direction: column; gap: 1rem;">
                <c:forEach var="rec" items="${recensioniList}">
                    <article class="auth-card" style="max-width: 100%; margin: 0; padding: 1.25rem 1.5rem;">
                        <div style="display: flex; flex-wrap: wrap; justify-content: space-between; align-items: flex-start; gap: 0.75rem; margin-bottom: 0.5rem;">
                            <div>
                                    <span style="font-weight: 700; color: var(--text-dark); font-size: 1rem;">
                                        ${rec.nomeRichiedente} ${rec.cognomeRichiedente}
                                    </span>
                                <span style="color: var(--text-muted); font-size: 0.88rem;">
                                        • Materia: <strong>${rec.nomeMateria}</strong>
                                    </span>
                            </div>

                            <div style="display: flex; align-items: center; gap: 0.75rem;">
                                    <span style="background: #FEF3C7; color: #92400E; font-weight: 700; font-size: 0.85rem; padding: 0.2rem 0.65rem; border-radius: 999px;">
                                        ★ ${rec.valutazione} / 5
                                    </span>
                                <span style="font-size: 0.82rem; color: var(--text-muted);">
                                        <fmt:formatDate value="${rec.dataRecensione}" pattern="dd/MM/yyyy HH:mm"/>
                                    </span>
                            </div>
                        </div>

                        <c:choose>
                            <c:when test="${not empty rec.commento}">
                                <p style="margin: 0.4rem 0 0 0; color: var(--text-dark); font-size: 0.94rem; line-height: 1.5;">
                                    "${rec.commento}"
                                </p>
                            </c:when>
                            <c:otherwise>
                                <p style="margin: 0.4rem 0 0 0; color: var(--text-muted); font-size: 0.88rem; font-style: italic;">
                                    Nessun commento testuale aggiunto dallo studente.
                                </p>
                            </c:otherwise>
                        </c:choose>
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