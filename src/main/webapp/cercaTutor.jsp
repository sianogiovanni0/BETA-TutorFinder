<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<c:if test="${empty sessionScope.utente or sessionScope.ruolo != 'RICHIEDENTE'}">
    <c:redirect url="/login.jsp"/>
</c:if>

<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Cerca Tutor - TutorFinder</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <style>
        /* Stili dedicati alla dashboard di ricerca (MU_03) */
        .top-search-form {
            flex: 1;
            max-width: 440px;
            margin: 0 1.5rem;
        }
        .top-search-input {
            width: 100%;
            padding: 0.55rem 1rem;
            border: 1px solid var(--border-light);
            border-radius: 999px;
            background-color: #F9FAFB;
            font-size: 0.9rem;
        }
        .top-search-input:focus {
            outline: none;
            border-color: var(--primary-blue);
            background-color: #FFFFFF;
        }

        /* Menu a tendina profilo */
        .profile-menu-container {
            position: relative;
        }
        .profile-trigger {
            display: flex;
            align-items: center;
            gap: 0.7rem;
            background: transparent;
            border: 1px solid transparent;
            padding: 0.35rem 0.6rem;
            border-radius: 10px;
            cursor: pointer;
            text-align: right;
        }
        .profile-trigger:hover {
            background-color: #F3F4F6;
        }
        .profile-info-text strong {
            display: block;
            font-size: 0.9rem;
            color: var(--text-dark);
        }
        .profile-info-text span {
            display: block;
            font-size: 0.76rem;
            color: var(--text-muted);
        }
        .avatar-circle {
            width: 38px;
            height: 38px;
            border-radius: 50%;
            background-color: var(--primary-blue);
            color: #FFFFFF;
            font-weight: 700;
            font-size: 0.88rem;
            display: flex;
            align-items: center;
            justify-content: center;
            text-transform: uppercase;
            flex-shrink: 0;
        }
        .profile-dropdown {
            display: none;
            position: absolute;
            right: 0;
            top: calc(100% + 8px);
            width: 260px;
            background-color: var(--bg-card);
            border: 1px solid var(--border-subtle);
            border-radius: 12px;
            box-shadow: 0 10px 25px rgba(0,0,0,0.08);
            padding: 1rem;
            z-index: 100;
        }
        .profile-dropdown.open {
            display: block;
        }
        .dropdown-header {
            padding-bottom: 0.75rem;
            margin-bottom: 0.75rem;
            border-bottom: 1px solid var(--border-subtle);
            font-size: 0.85rem;
        }
        .dropdown-header p {
            color: var(--text-muted);
            margin-top: 0.2rem;
            font-size: 0.8rem;
        }
        .dropdown-link {
            display: block;
            padding: 0.55rem 0.75rem;
            color: var(--text-dark);
            text-decoration: none;
            font-size: 0.88rem;
            border-radius: 6px;
            margin-bottom: 0.25rem;
        }
        .dropdown-link:hover {
            background-color: #F3F4F6;
        }

        /* Layout principale con sidebar + risultati */
        .search-layout {
            max-width: 1180px;
            width: 100%;
            margin: 0 auto;
            padding: 2rem 1.5rem;
            flex: 1;
        }
        .page-header-box {
            margin-bottom: 1.75rem;
        }
        .page-header-box h1 {
            font-size: 1.75rem;
            font-weight: 800;
            margin-bottom: 0.35rem;
        }
        .page-header-box p {
            color: var(--text-muted);
            font-size: 0.95rem;
        }
        .content-columns {
            display: grid;
            grid-template-columns: 280px 1fr;
            gap: 1.75rem;
            align-items: start;
        }
        .filter-sidebar {
            background-color: var(--bg-card);
            border: 1px solid var(--border-subtle);
            border-radius: 14px;
            padding: 1.4rem;
        }
        .filter-sidebar-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 1.25rem;
        }
        .filter-sidebar-header h2 {
            font-size: 1rem;
            font-weight: 700;
        }
        .reset-link {
            font-size: 0.82rem;
            color: var(--primary-blue);
            text-decoration: none;
            font-weight: 600;
        }
        .filter-section-label {
            display: block;
            font-size: 0.75rem;
            font-weight: 700;
            text-transform: uppercase;
            letter-spacing: 0.4px;
            color: var(--text-muted);
            margin-bottom: 0.5rem;
            margin-top: 1.1rem;
        }

        /* Toolbar risultati */
        .results-toolbar {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 1rem;
            flex-wrap: wrap;
            gap: 0.75rem;
        }
        .badge-pill {
            display: inline-block;
            background-color: #EEF2FF;
            color: var(--primary-blue);
            font-size: 0.78rem;
            font-weight: 600;
            padding: 0.25rem 0.65rem;
            border-radius: 6px;
        }

        /* Card Tutor */
        .tutor-card {
            background-color: var(--bg-card);
            border: 1px solid var(--border-subtle);
            border-radius: 14px;
            padding: 1.5rem;
            margin-bottom: 1.15rem;
            box-shadow: 0 2px 8px rgba(0, 0, 0, 0.02);
        }
        .tutor-card-top {
            display: flex;
            justify-content: space-between;
            align-items: flex-start;
            gap: 1rem;
        }
        .tutor-identity {
            display: flex;
            gap: 1rem;
            align-items: flex-start;
        }
        .tutor-avatar {
            width: 50px;
            height: 50px;
            border-radius: 50%;
            background-color: var(--primary-blue);
            color: #FFFFFF;
            font-weight: 700;
            font-size: 1.05rem;
            display: flex;
            align-items: center;
            justify-content: center;
            text-transform: uppercase;
            flex-shrink: 0;
        }
        .tutor-name-row {
            display: flex;
            align-items: center;
            gap: 0.6rem;
            flex-wrap: wrap;
        }
        .tutor-name-row h3 {
            font-size: 1.12rem;
            font-weight: 700;
        }
        .tutor-meta {
            font-size: 0.85rem;
            color: var(--text-muted);
            margin-top: 0.25rem;
        }
        .star-rating {
            color: #F59E0B;
            font-weight: 700;
        }
        .tutor-price-box {
            text-align: right;
            flex-shrink: 0;
        }
        .tutor-price-box .price {
            font-size: 1.35rem;
            font-weight: 800;
            color: var(--primary-blue);
        }
        .tutor-price-box .unit {
            font-size: 0.85rem;
            color: var(--text-muted);
        }
        .tutor-price-box .modality {
            display: block;
            font-size: 0.78rem;
            color: var(--text-muted);
            margin-top: 0.15rem;
        }

        /* Riquadro Bio (sempre presente, vuoto se assente) */
        .tutor-bio-box {
            margin-top: 1rem;
            padding: 0.85rem 1rem;
            background-color: #F8FAFC;
            border: 1px solid var(--border-subtle);
            border-radius: 8px;
            min-height: 54px;
            font-size: 0.9rem;
            line-height: 1.5;
            color: var(--text-dark);
        }

        /* Tag Materie e Azioni */
        .tutor-card-footer {
            margin-top: 1rem;
            display: flex;
            justify-content: space-between;
            align-items: center;
            flex-wrap: wrap;
            gap: 0.75rem;
        }
        .materie-tags {
            display: flex;
            flex-wrap: wrap;
            gap: 0.4rem;
            align-items: center;
        }
        .materia-tag {
            background-color: #F3F4F6;
            color: var(--text-dark);
            font-size: 0.78rem;
            font-weight: 500;
            padding: 0.25rem 0.6rem;
            border-radius: 6px;
        }
        .card-actions {
            display: flex;
            gap: 0.6rem;
        }
        .card-actions .btn {
            width: auto;
            padding: 0.5rem 1rem;
            font-size: 0.86rem;
        }

        @media (max-width: 850px) {
            .content-columns {
                grid-template-columns: 1fr;
            }
            .top-search-form {
                display: none;
            }
        }
    </style>
</head>
<body>

<!-- Navbar (stile MU_03 con menu profilo a tendina) -->
<header class="navbar">
    <div class="navbar-inner" style="max-width: 1180px;">
        <a href="${pageContext.request.contextPath}/CercaTutorServlet" class="brand-logo">TutorFinder</a>

        <form action="${pageContext.request.contextPath}/CercaTutorServlet" method="GET" class="top-search-form">
            <input type="text" name="keyword" class="top-search-input"
                   placeholder="Cerca per materia, nome tutor o parola chiave..."
                   value="${fn:escapeXml(param.keyword)}">
        </form>

        <!-- Menu Profilo Utente -->
        <div class="profile-menu-container">
            <button type="button" id="profileMenuBtn" class="profile-trigger">
                <div class="profile-info-text">
                    <strong>${sessionScope.utente.nome} ${sessionScope.utente.cognome}</strong>
                    <span>${sessionScope.utente.corsoDiLaurea} • Imm. ${sessionScope.utente.annoIscrizione}</span>
                </div>
                <div class="avatar-circle">
                    ${fn:substring(sessionScope.utente.nome, 0, 1)}${fn:substring(sessionScope.utente.cognome, 0, 1)}
                </div>
            </button>

            <div id="profileDropdown" class="profile-dropdown">
                <div class="dropdown-header">
                    <strong>${sessionScope.utente.nome} ${sessionScope.utente.cognome}</strong>
                    <p>${sessionScope.utente.email}</p>
                    <p>${sessionScope.utente.corsoDiLaurea} (${sessionScope.utente.annoIscrizione})</p>
                </div>
                <a href="${pageContext.request.contextPath}/SessioniRichiedenteServlet" class="dropdown-link">
                    Le mie Sessioni
                </a>
                <a href="${pageContext.request.contextPath}/modificaProfilo.jsp" class="btn btn-outline-primary" style="margin: 0.5rem 0; padding: 0.45rem 0.75rem; font-size: 0.85rem;">
                    Gestisci Profilo
                </a>
                <a href="${pageContext.request.contextPath}/LogoutServlet" class="dropdown-link" style="color: #B91C1C; margin-top: 0.25rem;">
                    Esci dall'account
                </a>
            </div>
        </div>
    </div>
</header>

<!-- Contenuto Principale -->
<main class="search-layout">

    <div class="page-header-box">
        <h1>
            <c:choose>
                <c:when test="${filtroFacoltaApplicato}">
                    Tutor per ${sessionScope.utente.corsoDiLaurea}
                </c:when>
                <c:otherwise>
                    Esplora i Tutor disponibili
                </c:otherwise>
            </c:choose>
        </h1>
        <p>
            Ciao <strong>${sessionScope.utente.nome}</strong>, scegli il tutor più adatto per preparare i tuoi prossimi esami.
        </p>
    </div>

    <c:if test="${not empty requestScope.errore}">
        <div class="alert alert-error">${requestScope.errore}</div>
    </c:if>

    <div class="content-columns">

        <!-- Sidebar Filtri -->
        <aside class="filter-sidebar">
            <div class="filter-sidebar-header">
                <h2>Filtra Tutor</h2>
                <a href="${pageContext.request.contextPath}/CercaTutorServlet?mostraTutti=true" class="reset-link">
                    Mostra tutti
                </a>
            </div>

            <form action="${pageContext.request.contextPath}/CercaTutorServlet" method="GET">
                <input type="hidden" name="mostraTutti" value="true">

                <label for="idMateria" class="filter-section-label" style="margin-top: 0;">Materia</label>
                <select id="idMateria" name="idMateria" class="form-control" style="padding: 0.55rem 0.7rem; font-size: 0.88rem;">
                    <option value="">Tutte le materie</option>
                    <c:forEach var="mat" items="${requestScope.materieList}">
                        <option value="${mat.idMateria}" ${param.idMateria == mat.idMateria ? 'selected' : ''}>
                                ${mat.nomeMateria} (${mat.corsoDiLaurea})
                        </option>
                    </c:forEach>
                </select>

                <label for="modalita" class="filter-section-label">Modalità Lezione</label>
                <select id="modalita" name="modalita" class="form-control" style="padding: 0.55rem 0.7rem; font-size: 0.88rem;">
                    <option value="">Qualsiasi modalità</option>
                    <option value="Online" ${param.modalita == 'Online' ? 'selected' : ''}>Online</option>
                    <option value="In Presenza" ${param.modalita == 'In Presenza' ? 'selected' : ''}>In Presenza</option>
                </select>

                <label for="tariffaMax" class="filter-section-label">Tariffa Massima (€/ora)</label>
                <input type="number" id="tariffaMax" name="tariffaMax" class="form-control"
                       style="padding: 0.55rem 0.7rem; font-size: 0.88rem;"
                       min="1" step="1" placeholder="Es. 25" value="${param.tariffaMax}">

                <button type="submit" class="btn btn-primary" style="margin-top: 1.25rem; padding: 0.65rem;">
                    Applica Filtri
                </button>
            </form>
        </aside>

        <!-- Lista Risultati Tutor -->
        <section>
            <div class="results-toolbar">
                <div style="display: flex; align-items: center; gap: 0.6rem;">
                    <strong>${fn:length(requestScope.tutorList)} Tutor trovati</strong>
                    <c:if test="${filtroFacoltaApplicato}">
                        <span class="badge-pill">Filtro Facoltà: ${sessionScope.utente.corsoDiLaurea}</span>
                    </c:if>
                </div>

                <form action="${pageContext.request.contextPath}/CercaTutorServlet" method="GET" style="display: flex; align-items: center; gap: 0.5rem;">
                    <input type="hidden" name="idMateria" value="${param.idMateria}">
                    <input type="hidden" name="modalita" value="${param.modalita}">
                    <input type="hidden" name="tariffaMax" value="${param.tariffaMax}">
                    <input type="hidden" name="keyword" value="${param.keyword}">
                    <c:if test="${not filtroFacoltaApplicato}">
                        <input type="hidden" name="mostraTutti" value="true">
                    </c:if>

                    <label for="ordinamento" style="font-size: 0.85rem; color: var(--text-muted);">Ordina per:</label>
                    <select id="ordinamento" name="ordinamento" onchange="this.form.submit()"
                            class="form-control" style="width: auto; padding: 0.4rem 0.7rem; font-size: 0.85rem;">
                        <option value="valutazione" ${empty param.ordinamento or param.ordinamento == 'valutazione' ? 'selected' : ''}>
                            Valutazione più alta
                        </option>
                        <option value="tariffa_asc" ${param.ordinamento == 'tariffa_asc' ? 'selected' : ''}>
                            Tariffa crescente
                        </option>
                        <option value="tariffa_desc" ${param.ordinamento == 'tariffa_desc' ? 'selected' : ''}>
                            Tariffa decrescente
                        </option>
                    </select>
                </form>
            </div>

            <c:choose>
                <c:when test="${empty requestScope.tutorList}">
                    <div class="tutor-card" style="text-align: center; padding: 3rem 1.5rem;">
                        <h3 style="margin-bottom: 0.5rem;">Nessun tutor trovato con questi criteri</h3>
                        <p style="color: var(--text-muted); font-size: 0.92rem; margin-bottom: 1.25rem;">
                            Prova ad ampliare i filtri di ricerca o a visualizzare tutti i tutor iscritti.
                        </p>
                        <a href="${pageContext.request.contextPath}/CercaTutorServlet?mostraTutti=true"
                           class="btn btn-outline-primary" style="width: auto; display: inline-block;">
                            Visualizza tutti i Tutor
                        </a>
                    </div>
                </c:when>

                <c:otherwise>
                    <c:forEach var="tutor" items="${requestScope.tutorList}">
                        <article class="tutor-card">
                            <div class="tutor-card-top">
                                <div class="tutor-identity">
                                    <div class="tutor-avatar">
                                            ${fn:substring(tutor.nome, 0, 1)}${fn:substring(tutor.cognome, 0, 1)}
                                    </div>
                                    <div>
                                        <div class="tutor-name-row">
                                            <h3>${tutor.nome} ${tutor.cognome}</h3>
                                            <span class="badge-pill">${tutor.modalitaSupportate}</span>
                                        </div>
                                        <div class="tutor-meta">
                                            <span class="star-rating">★ ${tutor.mediaValutazione}</span> / 5.00
                                        </div>
                                    </div>
                                </div>

                                <div class="tutor-price-box">
                                    <span class="price">€${tutor.tariffaOraria}</span><span class="unit">/ora</span>
                                    <span class="modality">${tutor.modalitaSupportate}</span>
                                </div>
                            </div>

                            <!-- Riquadro Bio (sempre visibile, vuoto se il tutor non ha inserito bio) -->
                            <div class="tutor-bio-box">${fn:escapeXml(tutor.bio)}</div>

                            <div class="tutor-card-footer">
                                <div class="materie-tags">
                                    <span style="font-size: 0.8rem; color: var(--text-muted); font-weight: 600;">Materie:</span>
                                    <c:choose>
                                        <c:when test="${not empty tutor.materieInsegnate}">
                                            <c:forEach var="nomeMat" items="${tutor.materieInsegnate}">
                                                <span class="materia-tag">${nomeMat}</span>
                                            </c:forEach>
                                        </c:when>
                                        <c:otherwise>
                                            <span style="font-size: 0.82rem; color: var(--text-muted);">Nessuna materia associata</span>
                                        </c:otherwise>
                                    </c:choose>
                                </div>

                                <div class="card-actions">
                                    <a href="${pageContext.request.contextPath}/ProfiloTutorServlet?idTutor=${tutor.idUtente}"
                                       class="btn btn-outline-neutral">
                                        Vedi Profilo
                                    </a>
                                    <a href="${pageContext.request.contextPath}/PrenotaSessioneServlet?idTutor=${tutor.idUtente}"
                                       class="btn btn-primary">
                                        Prenota Lezione
                                    </a>
                                </div>
                            </div>
                        </article>
                    </c:forEach>
                </c:otherwise>
            </c:choose>
        </section>

    </div>
</main>

<footer class="footer">
    TutorFinder Platform © 2026 — Modello di Analisi & System Design
</footer>

<!-- Apertura/chiusura menu profilo -->
<script>
    const profileBtn = document.getElementById("profileMenuBtn");
    const profileDropdown = document.getElementById("profileDropdown");

    profileBtn.addEventListener("click", function (e) {
        e.stopPropagation();
        profileDropdown.classList.toggle("open");
    });

    document.addEventListener("click", function () {
        profileDropdown.classList.remove("open");
    });
</script>

</body>
</html>