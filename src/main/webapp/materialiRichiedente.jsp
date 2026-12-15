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
    <title>Materiali Didattici - TutorFinder</title>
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
                    <span class="active-page">Materiali Didattici</span>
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
            I miei Materiali Didattici
        </h1>
        <p style="font-size: 0.92rem; color: var(--text-muted);">
            Scarica gli appunti, le dispense e gli esercizi condivisi dai tuoi tutor.
        </p>
    </div>

    <c:choose>
        <c:when test="${empty materialiList}">
            <section class="auth-card" style="max-width: 540px; text-align: center;">
                <p style="color: var(--text-muted); margin-bottom: 1.25rem;">
                    Non hai ancora ricevuto alcun materiale didattico dai tuoi tutor.
                </p>
                <a href="${pageContext.request.contextPath}/SessioniRichiedenteServlet" class="btn btn-primary">
                    Vai alle mie Sessioni
                </a>
            </section>
        </c:when>
        <c:otherwise>
            <div style="display: flex; flex-direction: column; gap: 1rem;">
                <c:forEach var="mat" items="${materialiList}">
                    <article class="auth-card" style="max-width: 100%; margin: 0; padding: 1.25rem 1.5rem;">
                        <div style="display: flex; flex-wrap: wrap; justify-content: space-between; align-items: center; gap: 1rem;">

                            <div>
                                <div style="display: flex; align-items: center; gap: 0.65rem; margin-bottom: 0.35rem;">
                                    <h2 style="font-size: 1.1rem; font-weight: 700; color: var(--text-dark); margin: 0;">
                                            ${mat.titolo}
                                    </h2>
                                    <span style="background: #EFF6FF; color: var(--primary-blue); font-size: 0.78rem;
                                                     font-weight: 700; padding: 0.2rem 0.65rem; border-radius: 999px;">
                                            ${mat.formato}
                                    </span>
                                </div>

                                <div style="font-size: 0.9rem; color: var(--text-muted);">
                                    Caricato da: <strong style="color: var(--text-dark);">${mat.nomeTutor} ${mat.cognomeTutor}</strong>
                                    • Data:
                                    <strong>
                                        <fmt:formatDate value="${mat.dataCaricamento}" pattern="dd/MM/yyyy HH:mm"/>
                                    </strong>
                                </div>
                            </div>

                            <div>
                                <a href="${pageContext.request.contextPath}/DownloadMaterialeServlet?idMateriale=${mat.idMateriale}"
                                   class="btn btn-primary" style="width: auto; padding: 0.5rem 1.1rem; font-size: 0.88rem;">
                                    Scarica File
                                </a>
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