<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:if test="${empty sessionScope.utente or sessionScope.ruolo != 'RICHIEDENTE'}">
    <c:redirect url="/login.jsp"/>
</c:if>

<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Valuta Sessione - TutorFinder</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=2">
</head>
<body>

<header class="navbar">
    <div class="navbar-inner" style="max-width: 1180px;">
        <a href="${pageContext.request.contextPath}/CercaTutorServlet" class="brand-logo" style="display: flex; align-items: center;">
            <img src="${pageContext.request.contextPath}/images/Logo_TutorFinder.jpeg" alt="TutorFinder" style="height: 100px; width: auto; object-fit: contain;">
        </a>

        <div class="nav-actions" style="margin-right: 0; gap: 0.75rem; display: flex; align-items: center;">
            <a href="${pageContext.request.contextPath}/SessioniRichiedenteServlet" class="btn btn-outline-neutral nav-btn" style="white-space: nowrap;">
                ‹ Le mie Sessioni
            </a>

            <div class="user-menu" style="position: relative;">
                <button type="button" id="userMenuBtn" class="btn btn-outline-primary nav-btn"
                        style="width: auto; white-space: nowrap; display: flex; align-items: center; gap: 0.4rem;">
                    <span>${sessionScope.utente.nome} ${sessionScope.utente.cognome}</span>
                    <span style="font-size: 0.75rem;">▾</span>
                </button>

                <div id="userDropdown" class="user-dropdown">
                    <a href="${pageContext.request.contextPath}/modificaProfilo.jsp">Il mio Profilo</a>
                    <a href="${pageContext.request.contextPath}/CercaTutorServlet">Cerca Tutor</a>
                    <a href="${pageContext.request.contextPath}/SessioniRichiedenteServlet">Le mie Sessioni</a>
                    <a href="${pageContext.request.contextPath}/MaterialiRichiedenteServlet">Materiali Didattici</a>
                    <div style="height: 1px; background-color: var(--border-subtle); margin: 0.35rem 0;"></div>
                    <a href="${pageContext.request.contextPath}/LogoutServlet" style="color: #B91C1C; font-weight: 600;">Esci</a>
                </div>
            </div>
        </div>
    </div>
</header>

<main class="auth-wrapper">
    <section class="auth-card" style="max-width: 540px;">
        <div class="auth-card-header" style="margin-bottom: 1.5rem;">
            <h1 style="font-size: 1.45rem; font-weight: 700; color: var(--text-dark); margin-bottom: 0.35rem;">
                Valuta la Sessione
            </h1>
            <p style="font-size: 0.92rem; color: var(--text-muted); font-weight: 400;">
                Condividi la tua esperienza per aiutare gli altri studenti a scegliere il tutor adatto.
            </p>
        </div>

        <%-- Riepilogo sessione completata --%>
        <div style="background: #F8FAFC; border: 1px solid var(--border-subtle); border-radius: 12px; padding: 1rem; margin-bottom: 1.25rem;">
            <div style="font-weight: 700; color: var(--text-dark); font-size: 1.02rem; margin-bottom: 0.25rem;">
                ${sessione.nomeMateria}
            </div>
            <div style="font-size: 0.88rem; color: var(--text-muted);">
                Tutor: <strong style="color: var(--text-dark);">${sessione.nomeTutor} ${sessione.cognomeTutor}</strong>
                • Data: <strong>${sessione.dataLezione}</strong> (${sessione.oraInizio} - ${sessione.oraFine})
            </div>
        </div>

        <c:if test="${not empty requestScope.errore}">
            <div class="alert alert-error">${requestScope.errore}</div>
        </c:if>

        <form action="${pageContext.request.contextPath}/FeedbackServlet" method="POST">
            <input type="hidden" name="idPrenotazione" value="${sessione.idPrenotazione}">

            <div class="form-group">
                <label for="valutazione">Valutazione complessiva (da 1 a 5 stelle) *</label>
                <select id="valutazione" name="valutazione" class="form-control" required>
                    <option value="">-- Seleziona un voto --</option>
                    <option value="5" ${param.valutazione == '5' ? 'selected' : ''}>★★★★★ (5 - Eccellente)</option>
                    <option value="4" ${param.valutazione == '4' ? 'selected' : ''}>★★★★☆ (4 - Molto buono)</option>
                    <option value="3" ${param.valutazione == '3' ? 'selected' : ''}>★★★☆☆ (3 - Buono)</option>
                    <option value="2" ${param.valutazione == '2' ? 'selected' : ''}>★★☆☆☆ (2 - Sufficiente)</option>
                    <option value="1" ${param.valutazione == '1' ? 'selected' : ''}>★☆☆☆☆ (1 - Scarso)</option>
                </select>
            </div>

            <div class="form-group">
                <label for="commento">Commento <span style="color: var(--text-muted); font-weight: 400;">(facoltativo, max 1000 caratteri)</span></label>
                <textarea id="commento" name="commento" class="form-control" rows="4" maxlength="1000"
                          style="resize: vertical;" placeholder="Scrivi un breve commento sulla chiarezza delle spiegazioni, puntualità e disponibilità...">${param.commento}</textarea>
            </div>

            <button type="submit" class="btn btn-primary" style="margin-top: 0.5rem;">
                Invia Recensione
            </button>
        </form>
    </section>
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