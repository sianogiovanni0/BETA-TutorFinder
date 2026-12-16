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
    <title>${tutor.nome} ${tutor.cognome} - TutorFinder</title>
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
                    <a href="${pageContext.request.contextPath}/SessioniRichiedenteServlet">Le mie Sessioni</a>
                    <a href="${pageContext.request.contextPath}/MaterialiRichiedenteServlet">Materiali Didattici</a>
                    <div style="height: 1px; background-color: var(--border-subtle); margin: 0.35rem 0;"></div>
                    <a href="${pageContext.request.contextPath}/LogoutServlet" style="color: #B91C1C; font-weight: 600;">Esci</a>
                </div>
            </div>
        </div>
    </div>
</header>

<main style="max-width: 1080px; margin: 2rem auto; padding: 0 1.25rem;">

    <c:if test="${not empty requestScope.errore}">
        <div class="alert alert-error">${requestScope.errore}</div>
    </c:if>

    <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(320px, 1fr)); gap: 1.5rem; align-items: start;">

        <%-- COLONNA SINISTRA: DETTAGLIO TUTOR --%>
        <section class="auth-card" style="max-width: 100%; margin: 0;">
            <div style="display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 1rem;">
                <div>
                    <h1 style="font-size: 1.45rem; font-weight: 700; color: var(--text-dark); margin-bottom: 0.25rem;">
                        ${tutor.nome} ${tutor.cognome}
                    </h1>
                    <span style="font-size: 0.85rem; color: var(--text-muted);">
                            Modalità: <strong>${tutor.modalitaSupportate}</strong>
                        </span>
                </div>
                <div style="text-align: right;">
                    <div style="font-size: 1.35rem; font-weight: 700; color: var(--primary-color);">
                        <fmt:formatNumber value="${tutor.tariffaOraria}" type="number" minFractionDigits="2" maxFractionDigits="2"/> €/h
                    </div>
                    <div style="font-size: 0.85rem; color: #D97706; font-weight: 600;">
                        ★ <fmt:formatNumber value="${tutor.mediaValutazione}" type="number" minFractionDigits="1" maxFractionDigits="1"/> / 5.0
                    </div>
                </div>
            </div>

            <div class="divider">Presentazione</div>
            <p style="font-size: 0.94rem; color: var(--text-dark); line-height: 1.6; margin-bottom: 1.25rem;">
                <c:choose>
                    <c:when test="${not empty tutor.bio}">${tutor.bio}</c:when>
                    <c:otherwise><span style="color: var(--text-muted);">Nessuna descrizione inserita dal tutor.</span></c:otherwise>
                </c:choose>
            </p>

            <div class="divider">Materie Insegnate</div>
            <div style="display: flex; flex-wrap: wrap; gap: 0.5rem;">
                <c:forEach var="mat" items="${materieTutor}">
                        <span style="background-color: #EFF6FF; color: var(--primary-color); font-size: 0.82rem;
                                     font-weight: 600; padding: 0.35rem 0.75rem; border-radius: 999px;">
                                ${mat.nomeMateria}
                        </span>
                </c:forEach>
                <c:if test="${empty materieTutor}">
                    <span style="font-size: 0.88rem; color: var(--text-muted);">Nessuna materia associata.</span>
                </c:if>
            </div>
        </section>

        <%-- COLONNA DESTRA: FORM PRENOTAZIONE SESSIONE --%>
        <section class="auth-card" style="max-width: 100%; margin: 0;">
            <h2 style="font-size: 1.25rem; font-weight: 700; color: var(--text-dark); margin-bottom: 0.35rem;">
                Prenota una Sessione
            </h2>
            <p style="font-size: 0.88rem; color: var(--text-muted); margin-bottom: 1.25rem;">
                Scegli la materia, uno slot libero e la modalità di svolgimento.
            </p>

            <c:choose>
                <c:when test="${empty slotDisponibili}">
                    <div class="alert alert-error" style="margin-bottom: 0;">
                        Questo tutor non ha al momento slot disponibili prenotabili.
                    </div>
                </c:when>
                <c:when test="${empty materieTutor}">
                    <div class="alert alert-error" style="margin-bottom: 0;">
                        Impossibile prenotare: il tutor non ha ancora configurato le materie insegnate.
                    </div>
                </c:when>
                <c:otherwise>
                    <form action="${pageContext.request.contextPath}/PrenotaSessioneServlet" method="POST">
                        <input type="hidden" name="azione" value="prenota">
                        <input type="hidden" name="idTutor" value="${tutor.idUtente}">

                        <div class="form-group">
                            <label for="idMateria">Materia *</label>
                            <select id="idMateria" name="idMateria" class="form-control" required>
                                <option value="">-- Seleziona una materia --</option>
                                <c:forEach var="mat" items="${materieTutor}">
                                    <option value="${mat.idMateria}">${mat.nomeMateria} (${mat.corsoDiLaurea})</option>
                                </c:forEach>
                            </select>
                        </div>

                        <div class="form-group">
                            <label for="idSlot">Data e Fascia Oraria Disponibile *</label>
                            <select id="idSlot" name="idSlot" class="form-control" required>
                                <option value="">-- Seleziona uno slot --</option>
                                <c:forEach var="slot" items="${slotDisponibili}">
                                    <option value="${slot.idSlot}">
                                            ${slot.data} • ${slot.oraInizio} - ${slot.oraFine}
                                    </option>
                                </c:forEach>
                            </select>
                        </div>

                        <div class="form-group">
                            <label for="modalitaScelta">Modalità Lezione *</label>
                            <select id="modalitaScelta" name="modalitaScelta" class="form-control" required>
                                <c:if test="${tutor.modalitaSupportate == 'Online' or tutor.modalitaSupportate == 'Entrambe'}">
                                    <option value="Online">Online</option>
                                </c:if>
                                <c:if test="${tutor.modalitaSupportate == 'In Presenza' or tutor.modalitaSupportate == 'Entrambe'}">
                                    <option value="In Presenza">In Presenza</option>
                                </c:if>
                            </select>
                        </div>

                        <button type="submit" class="btn btn-primary" style="margin-top: 0.5rem;">
                            Invia Richiesta di Prenotazione
                        </button>
                    </form>
                </c:otherwise>
            </c:choose>
        </section>

    </div>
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