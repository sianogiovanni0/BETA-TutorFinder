<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Nota: se usi Tomcat 9 o precedente (javax.servlet), sostituisci l'URI sopra con:
     uri="http://java.sun.com/jsp/jstl/core" --%>

<%-- Reindirizzamento automatico se l'utente è già autenticato in sessione --%>
<c:if test="${not empty sessionScope.utente}">
    <c:choose>
        <c:when test="${sessionScope.ruolo == 'RICHIEDENTE'}">
            <c:redirect url="/cercaTutorServlet"/>
        </c:when>
        <c:when test="${sessionScope.ruolo == 'TUTOR'}">
            <c:redirect url="/DashboardTutorServlet"/>
        </c:when>
    </c:choose>
</c:if>

<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>TutorFinder - Piattaforma di Tutorato Universitario</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=2">
</head>
<body>

<!-- Navbar con Login e Registrati affiancati -->
<header class="navbar">
    <div class="navbar-inner">
        <a href="${pageContext.request.contextPath}/CercaTutorServlet" class="brand-logo" style="display: flex; align-items: center;">
            <img src="${pageContext.request.contextPath}/images/Logo_TutorFinder.jpeg" alt="TutorFinder" style="height: 100px; width: auto; object-fit: contain;">
        </a>
        <nav class="nav-actions">
            <a href="${pageContext.request.contextPath}/registrazioneRichiedente.jsp" class="btn btn-primary nav-btn">
                Registrazione Richiedente
            </a>
            <a href="${pageContext.request.contextPath}/registrazioneTutor.jsp" class="btn btn-primary nav-btn">
                Registrazione Tutor
            </a>
            <a href="${pageContext.request.contextPath}/login.jsp" class="btn btn-outline-primary nav-btn">
                Accedi
            </a>
        </nav>
    </div>
</header>

<!-- Contenuto Principale -->
<main class="landing-wrapper">

    <%-- Eventuale notifica di logout avvenuto --%>
    <c:if test="${param.msg == 'logout'}">
        <div class="alert alert-success" style="max-width: 500px; margin: 0 auto 2rem auto;">
            Disconnessione effettuata con successo.
        </div>
    </c:if>

    <!-- Hero Section -->
    <section class="hero-banner">
        <span class="hero-badge">Supporto Universitario 1-a-1</span>
        <h1>Prepara al meglio i tuoi esami con <span>TutorFinder</span></h1>
        <p>
            Il portale dedicato agli studenti universitari per trovare rapidamente tutor,
            prenotare lezioni mirate su argomenti d'esame e condividere materiale di studio in modo semplice e trasparente.
        </p>
        <div class="hero-cta-group">
                        <a href="${pageContext.request.contextPath}/registrazioneRichiedente.jsp" class="btn btn-outline-neutral" style="width: auto; padding: 0.85rem 1.8rem;">
                Crea un account gratuito come Richiedente
            </a>
            <a href="${pageContext.request.contextPath}/registrazioneTutor.jsp" class="btn btn-outline-neutral" style="width: auto; padding: 0.85rem 1.8rem;">
                Crea un account gratuito come Tutor
            </a>
            <a href="${pageContext.request.contextPath}/login.jsp" class="btn btn-primary" style="width: auto; padding: 0.85rem 1.8rem;">
                Accedi alla piattaforma
            </a>
        </div>
    </section>

    <!-- Sezione: Come funziona -->
    <h2 class="section-title">Come funziona TutorFinder</h2>
    <p class="section-subtitle">Tre semplici passaggi per organizzare il tuo percorso di studio</p>

    <section class="info-grid">
        <article class="info-card">
            <span class="step-pill">01 • Ricerca</span>
            <h3>Filtra per esame e obiettivo</h3>
            <p>
                Cerca il tutor più adatto per materia, preparazione dell'orale, simulazione di domande
                d'esame o revisione di progetti e codice, confrontando tariffe orarie e qualifiche.
            </p>
        </article>

        <article class="info-card">
            <span class="step-pill">02 • Prenotazione</span>
            <h3>Scegli modalità, data e durata</h3>
            <p>
                Invia una richiesta di sessione indicando gli argomenti da trattare. Puoi scegliere
                tra incontri in presenza in biblioteca o lezioni online con calcolo immediato del costo.
            </p>
        </article>

        <article class="info-card">
            <span class="step-pill">03 • Valutazione</span>
            <h3>Recensioni</h3>
            <p>
                Al termine di ogni sessione completata puoi lasciare una valutazione da 1 a 5 stelle
                e un commento per aiutare gli altri studenti a scegliere con sicurezza.
            </p>
        </article>
    </section>

    <!-- Sezione: A chi si rivolge -->
    <h2 class="section-title">Un unico portale, due modalità di utilizzo</h2>
    <p class="section-subtitle">Scegli il profilo più adatto alle tue esigenze accademiche</p>

    <section class="roles-grid">
        <div class="role-box">
            <h3>Per gli Studenti</h3>
            <ul>
                <li>Accesso ai profili di dottorandi, laureati magistrali e senior student.</li>
                <li>Gestione centralizzata delle prenotazioni attive e dello storico lezioni.</li>
                <li>Condivisione diretta di dubbi, esercizi e programmi d'esame prima dell'incontro.</li>
            </ul>
        </div>

        <div class="role-box">
            <h3>Per i Tutor</h3>
            <ul>
                <li>Profilo personalizzabile con materie insegnate, titolo di studio e tariffa oraria.</li>
                <li>Gestione delle richieste di sessione in arrivo e della propria disponibilità.</li>
                <li>Reputazione costruita tramite feedback reali rilasciati dagli studenti seguiti.</li>
            </ul>
        </div>
    </section>

</main>

<!-- Footer -->
<footer class="footer">
    TutorFinder Platform © 2026
</footer>

</body>
</html>