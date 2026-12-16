<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Registrazione Richiedente - TutorFinder</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=2">
</head>
<body>

<main class="auth-wrapper">
    <section class="auth-card" style="max-width: 500px;">

        <div style="text-align: center; margin-bottom: 1rem;">
            <a href="${pageContext.request.contextPath}/CercaTutorServlet" class="brand-logo" style="display: flex; align-items: center;">
                <img src="${pageContext.request.contextPath}/images/Logo_TutorFinder.jpeg" alt="TutorFinder" style="height: 100px; width: auto; object-fit: contain;">
            </a>
        </div>

        <div style="margin-bottom: 1.25rem;">
            <a href="${pageContext.request.contextPath}/login.jsp" style="color: var(--text-muted); text-decoration: none; font-size: 0.9rem; font-weight: 500;">
                ‹ Torna indietro
            </a>
        </div>

        <div class="auth-card-header" style="margin-bottom: 1.5rem;">
            <h1 style="font-size: 1.45rem; font-weight: 700; color: var(--text-dark); margin-bottom: 0.35rem;">
                Registrazione Richiedente
            </h1>
            <p style="font-size: 0.92rem; color: var(--text-muted); font-weight: 400;">
                Inserisci i tuoi dati per cercare il tutor perfetto.
            </p>
        </div>

        <%-- Errore restituito dalla Servlet --%>
        <c:if test="${not empty requestScope.errore}">
            <div class="alert alert-error">${requestScope.errore}</div>
        </c:if>

        <%-- Errore lato client (JS) se le password non coincidono --%>
        <div id="clientErrorAlert" class="alert alert-error" style="display: none;"></div>

        <form id="regRichiedenteForm" action="${pageContext.request.contextPath}/RegistrazioneServlet" method="POST">
            <input type="hidden" name="ruolo" value="RICHIEDENTE">

            <div class="form-group">
                <label for="nome">Nome *</label>
                <input type="text" id="nome" name="nome" class="form-control"
                       maxlength="50" value="${param.nome}" required>
            </div>

            <div class="form-group">
                <label for="cognome">Cognome *</label>
                <input type="text" id="cognome" name="cognome" class="form-control"
                       maxlength="50" value="${param.cognome}" required>
            </div>

            <div class="form-group">
                <label for="dataDiNascita">Data di nascita *</label>
                <input type="date" id="dataDiNascita" name="dataDiNascita" class="form-control"
                       value="${param.dataDiNascita}" required>
            </div>

            <div class="form-group">
                <label for="email">E-mail *</label>
                <input type="email" id="email" name="email" class="form-control"
                       maxlength="100" placeholder="esempio@mail.com" value="${param.email}" required>
            </div>

            <div class="form-group">
                <label for="corsoDiLaurea">Corso di Laurea *</label>
                <input type="text" id="corsoDiLaurea" name="corsoDiLaurea" class="form-control"
                       maxlength="100" placeholder="Es. Informatica (L-31)" value="${param.corsoDiLaurea}" required>
            </div>

            <div class="form-group">
                <label for="annoIscrizione">Anno di iscrizione *</label>
                <input type="number" id="annoIscrizione" name="annoIscrizione" class="form-control"
                       min="1990" max="2026" placeholder="Es. 2023" value="${param.annoIscrizione}" required>
            </div>

            <!-- Campo opzionale Tabella UTENTE -->
            <div class="form-group">
                <label for="bio">Bio <span style="color: var(--text-muted); font-weight: 400;">(opzionale)</span></label>
                <textarea id="bio" name="bio" class="form-control" rows="3"
                          placeholder="Racconta brevemente i tuoi obiettivi di studio o gli esami che stai preparando..."
                          style="resize: vertical;">${param.bio}</textarea>
            </div>

            <!-- Password e Conferma Password -->
            <div class="form-group">
                <label for="password">Password *</label>
                <input type="password" id="password" name="password" class="form-control"
                       minlength="6" required>
            </div>

            <div class="form-group">
                <label for="confermaPassword">Conferma Password *</label>
                <input type="password" id="confermaPassword" name="confermaPassword" class="form-control"
                       minlength="6" required>
            </div>

            <button type="submit" class="btn btn-primary" style="margin-top: 0.75rem; text-transform: uppercase; letter-spacing: 0.5px;">
                REGISTRATI
            </button>
        </form>

    </section>
</main>

<!-- Controllo lato client: verifica uguaglianza password prima dell'invio -->
<script>
    const form = document.getElementById("regRichiedenteForm");
    const passwordInput = document.getElementById("password");
    const confermaInput = document.getElementById("confermaPassword");
    const errorAlert = document.getElementById("clientErrorAlert");

    form.addEventListener("submit", function (event) {
        if (passwordInput.value !== confermaInput.value) {
            event.preventDefault(); // Blocca l'invio alla Servlet
            errorAlert.textContent = "Le password inserite non coincidono.";
            errorAlert.style.display = "block";
            confermaInput.style.borderColor = "#B91C1C";
            confermaInput.focus();
        } else {
            errorAlert.style.display = "none";
            confermaInput.style.borderColor = "";
        }
    });

    // Ripristina lo stile normale mentre l'utente corregge
    confermaInput.addEventListener("input", function () {
        if (passwordInput.value === confermaInput.value) {
            errorAlert.style.display = "none";
            confermaInput.style.borderColor = "";
        }
    });
</script>

</body>
</html>