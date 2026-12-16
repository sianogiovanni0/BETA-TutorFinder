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
    <title>Modifica Profilo - TutorFinder</title>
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
                    <span class="active-page">Il mio Profilo</span>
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
                Il mio Profilo
            </h1>
            <p style="font-size: 0.92rem; color: var(--text-muted); font-weight: 400;">
                Aggiorna i tuoi dati personali e universitari.
            </p>
        </div>

        <%-- Messaggi dal server (ModificaProfiloServlet) --%>
        <c:if test="${not empty requestScope.errore}">
            <div class="alert alert-error">${requestScope.errore}</div>
        </c:if>
        <c:if test="${param.msg == 'aggiornato'}">
            <div class="alert alert-success">Profilo aggiornato con successo!</div>
        </c:if>

        <%-- Errore lato client (JS) se le nuove password non coincidono --%>
        <div id="clientErrorAlert" class="alert alert-error" style="display: none;"></div>

        <form id="modificaProfiloForm" action="${pageContext.request.contextPath}/ModificaProfiloServlet" method="POST">
            <div class="form-group">
                <label for="nome">Nome *</label>
                <input type="text" id="nome" name="nome" class="form-control"
                       maxlength="50" value="${sessionScope.utente.nome}" required>
            </div>

            <div class="form-group">
                <label for="cognome">Cognome *</label>
                <input type="text" id="cognome" name="cognome" class="form-control"
                       maxlength="50" value="${sessionScope.utente.cognome}" required>
            </div>

            <div class="form-group">
                <label for="dataDiNascita">Data di nascita *</label>
                <input type="date" id="dataDiNascita" name="dataDiNascita" class="form-control"
                       value="${sessionScope.utente.dataDiNascita}" required>
            </div>

            <div class="form-group">
                <label for="email">E-mail *</label>
                <input type="email" id="email" name="email" class="form-control"
                       maxlength="100" value="${sessionScope.utente.email}" required>
            </div>

            <div class="form-group">
                <label for="corsoDiLaurea">Corso di Laurea *</label>
                <input type="text" id="corsoDiLaurea" name="corsoDiLaurea" class="form-control"
                       maxlength="100" value="${sessionScope.utente.corsoDiLaurea}" required>
            </div>

            <div class="form-group">
                <label for="annoIscrizione">Anno di iscrizione *</label>
                <input type="number" id="annoIscrizione" name="annoIscrizione" class="form-control"
                       min="1990" max="2026" value="${sessionScope.utente.annoIscrizione}" required>
            </div>

            <div class="form-group">
                <label for="bio">Bio <span style="color: var(--text-muted); font-weight: 400;">(opzionale)</span></label>
                <textarea id="bio" name="bio" class="form-control" rows="3"
                          style="resize: vertical;">${sessionScope.utente.bio}</textarea>
            </div>

            <div class="divider">Cambio Password (lascia vuoto per non modificare)</div>

            <div class="form-group">
                <label for="nuovaPassword">Nuova Password</label>
                <input type="password" id="nuovaPassword" name="nuovaPassword" class="form-control"
                       minlength="6" placeholder="Minimo 6 caratteri">
            </div>

            <div class="form-group">
                <label for="confermaPassword">Conferma Nuova Password</label>
                <input type="password" id="confermaPassword" name="confermaPassword" class="form-control">
            </div>

            <button type="submit" class="btn btn-primary" style="margin-top: 0.75rem;">
                Salva Modifiche
            </button>
        </form>
    </section>
</main>

<script>
    // Gestione menu a tendina utente
    const userMenuBtn = document.getElementById("userMenuBtn");
    const userDropdown = document.getElementById("userDropdown");
    userMenuBtn.addEventListener("click", (e) => {
        e.stopPropagation();
        userDropdown.classList.toggle("open");
    });
    document.addEventListener("click", () => userDropdown.classList.remove("open"));

    // Validazione corrispondenza nuove password
    const form = document.getElementById("modificaProfiloForm");
    const nuovaPass = document.getElementById("nuovaPassword");
    const confermaPass = document.getElementById("confermaPassword");
    const errorAlert = document.getElementById("clientErrorAlert");

    form.addEventListener("submit", function (event) {
        if (nuovaPass.value !== "" || confermaPass.value !== "") {
            if (nuovaPass.value !== confermaPass.value) {
                event.preventDefault();
                errorAlert.textContent = "Le nuove password inserite non coincidono.";
                errorAlert.style.display = "block";
                confermaPass.style.borderColor = "#B91C1C";
                confermaPass.focus();
            } else {
                errorAlert.style.display = "none";
                confermaPass.style.borderColor = "";
            }
        }
    });
</script>

</body>
</html>