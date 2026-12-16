<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <title>Dashboard Tutor - TutorFinder</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <style>
        .dashboard-container { max-width: 1100px; margin: 24px auto; padding: 0 16px; }
        .card { background: #fff; border: 1px solid #ddd; border-radius: 8px; padding: 20px; margin-bottom: 24px; }
        .card h2 { margin-top: 0; border-bottom: 1px solid #eee; padding-bottom: 8px; }
        .alert-ok { background: #e6f4ea; color: #137333; padding: 10px 14px; border-radius: 6px; margin-bottom: 16px; }
        .alert-err { background: #fce8e6; color: #c5221f; padding: 10px 14px; border-radius: 6px; margin-bottom: 16px; }
        table { width: 100%; border-collapse: collapse; margin-top: 12px; }
        th, td { border: 1px solid #e0e0e0; padding: 8px 10px; text-align: left; }
        th { background: #f8f9fa; }
        .badge { padding: 3px 8px; border-radius: 12px; font-size: 0.85em; font-weight: bold; }
        .inline-form { display: inline-flex; gap: 6px; align-items: center; flex-wrap: wrap; }
        .stats-bar { display: flex; gap: 20px; flex-wrap: wrap; margin-bottom: 16px; }
        .stat-box { background: #f1f5f9; padding: 12px 18px; border-radius: 8px; font-weight: bold; }
    </style>
</head>
<body>
<div class="dashboard-container">

    <div style="display:flex; justify-content:space-between; align-items:center;">
        <h1>Area Personale Tutor — Benvenuto, <c:out value="${sessionScope.utente.nome}"/>!</h1>
        <a href="${pageContext.request.contextPath}/LogoutServlet">Esci</a>
    </div>

    <c:if test="${not empty param.msg}">
        <div class="alert-ok"><c:out value="${param.msg}"/></div>
    </c:if>
    <c:if test="${not empty param.err}">
        <div class="alert-err"><c:out value="${param.err}"/></div>
    </c:if>

    <div class="stats-bar">
        <div class="stat-box">Valutazione Media: ${mediaValutazioni} / 5 ★</div>
        <div class="stat-box">Ore di Tutoraggio Confermate: ${totaleOre} h</div>
        <div class="stat-box">Recensioni Ricevute: ${recensioni.size()}</div>
    </div>

    <!-- 1. AGGIORNAMENTO MATERIE TRATTATE -->
    <div class="card" id="sezione-materie">
        <h2>1. Materie Trattate</h2>
        <form action="${pageContext.request.contextPath}/GestioneMaterieTutorServlet" method="post" class="inline-form">
            <input type="hidden" name="azione" value="aggiungi">
            <select name="idMateria" required>
                <option value="">-- Seleziona una materia da aggiungere --</option>
                <c:forEach items="${tutteLeMaterie}" var="m">
                    <option value="${m.idMateria}">${m.nomeMateria} (${m.corsoDiLaurea})</option>
                </c:forEach>
            </select>
            <button type="submit">Aggiungi Materia</button>
        </form>

        <table>
            <thead>
            <tr><th>Materia</th><th>Corso di Laurea</th><th>Azione</th></tr>
            </thead>
            <tbody>
            <c:forEach items="${materieInsegnate}" var="mi">
                <tr>
                    <td><c:out value="${mi.nomeMateria}"/></td>
                    <td><c:out value="${mi.corsoDiLaurea}"/></td>
                    <td>
                        <form action="${pageContext.request.contextPath}/GestioneMaterieTutorServlet" method="post" style="display:inline;">
                            <input type="hidden" name="azione" value="rimuovi">
                            <input type="hidden" name="idMateria" value="${mi.idMateria}">
                            <button type="submit">Rimuovi</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>

    <!-- 2. INSERIMENTO E MODIFICA DATE/SLOT DI DISPONIBILITÀ -->
    <div class="card" id="sezione-slot">
        <h2>2. Calendario Disponibilità</h2>
        <form action="${pageContext.request.contextPath}/GestioneSlotServlet" method="post" class="inline-form">
            <input type="hidden" name="azione" value="inserisci">
            <label>Data: <input type="date" name="data" required></label>
            <label>Inizio: <input type="time" name="oraInizio" required></label>
            <label>Fine: <input type="time" name="oraFine" required></label>
            <button type="submit">Inserisci Slot</button>
        </form>

        <table>
            <thead>
            <tr><th>Data</th><th>Ora Inizio</th><th>Ora Fine</th><th>Stato</th><th>Modifica / Elimina</th></tr>
            </thead>
            <tbody>
            <c:forEach items="${slots}" var="s">
                <tr>
                    <td>${s.data}</td>
                    <td>${s.oraInizio}</td>
                    <td>${s.oraFine}</td>
                    <td><span class="badge">${s.statoSlot}</span></td>
                    <td>
                        <c:choose>
                            <c:when test="${s.statoSlot == 'Libero'}">
                                <form action="${pageContext.request.contextPath}/GestioneSlotServlet" method="post" class="inline-form">
                                    <input type="hidden" name="azione" value="modifica">
                                    <input type="hidden" name="idSlot" value="${s.idSlot}">
                                    <input type="date" name="data" value="${s.data}" required>
                                    <input type="time" name="oraInizio" value="${s.oraInizio}" required>
                                    <input type="time" name="oraFine" value="${s.oraFine}" required>
                                    <button type="submit">Salva</button>
                                </form>
                                <form action="${pageContext.request.contextPath}/GestioneSlotServlet" method="post" style="display:inline;">
                                    <input type="hidden" name="azione" value="elimina">
                                    <input type="hidden" name="idSlot" value="${s.idSlot}">
                                    <button type="submit">Elimina</button>
                                </form>
                            </c:when>
                            <c:otherwise>Slot già prenotato</c:otherwise>
                        </c:choose>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>

    <!-- 3. RICHIESTE DI PRENOTAZIONE E STORICO -->
    <div class="card" id="sezione-prenotazioni">
        <h2>3. Prenotazioni e Storico Lezioni</h2>
        <table>
            <thead>
            <tr>
                <th>Studente</th>
                <th>Materia</th>
                <th>Data e Orario</th>
                <th>Modalità</th>
                <th>Stato</th>
                <th>Gestione</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${prenotazioni}" var="p">
                <tr>
                    <td><c:out value="${p.nomeRichiedente} ${p.cognomeRichiedente}"/><br><small>${p.emailRichiedente}</small></td>
                    <td><c:out value="${p.nomeMateria}"/></td>
                    <td>${p.dataLezione} (${p.oraInizio} - ${p.oraFine})</td>
                    <td>${p.modalitaScelta}</td>
                    <td><strong>${p.stato}</strong></td>
                    <td>
                        <c:if test="${p.stato == 'In Attesa'}">
                            <form action="${pageContext.request.contextPath}/GestionePrenotazioniTutorServlet" method="post" style="display:inline;">
                                <input type="hidden" name="idPrenotazione" value="${p.idPrenotazione}">
                                <input type="hidden" name="esito" value="Confermata">
                                <button type="submit">Accetta</button>
                            </form>
                            <form action="${pageContext.request.contextPath}/GestionePrenotazioniTutorServlet" method="post" style="display:inline;">
                                <input type="hidden" name="idPrenotazione" value="${p.idPrenotazione}">
                                <input type="hidden" name="esito" value="Rifiutata">
                                <button type="submit">Rifiuta</button>
                            </form>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>

    <!-- 4. MATERIALE DIDATTICO RISERVATO AL SINGOLO RICHIEDENTE -->
    <div class="card" id="sezione-materiali">
        <h2>4. Materiale Didattico (Riservato per singolo Studente)</h2>
        <form action="${pageContext.request.contextPath}/CaricaMaterialeServlet" method="post" enctype="multipart/form-data" class="inline-form">
            <input type="hidden" name="azione" value="carica">
            <select name="idRichiedente" required>
                <option value="">-- Destinatario (Studente) --</option>
                <c:forEach items="${studentiCollegati}" var="st">
                    <option value="${st.idRichiedente}">${st.nome} ${st.cognome} (${st.email})</option>
                </c:forEach>
            </select>
            <input type="text" name="titolo" placeholder="Titolo dispensa/appunti" required>
            <input type="file" name="fileMateriale" required>
            <button type="submit">Carica e Invia</button>
        </form>

        <div style="margin-top:14px;">
            <form action="${pageContext.request.contextPath}/DashboardTutorServlet#sezione-materiali" method="get" class="inline-form">
                <label>Filtra per studente:
                    <select name="filtroRichiedente" onchange="this.form.submit()">
                        <option value="">Tutti gli studenti</option>
                        <c:forEach items="${studentiCollegati}" var="st">
                            <option value="${st.idRichiedente}" ${filtroRichiedenteSelezionato == st.idRichiedente ? 'selected' : ''}>
                                    ${st.nome} ${st.cognome}
                            </option>
                        </c:forEach>
                    </select>
                </label>
            </form>
        </div>

        <table>
            <thead>
            <tr><th>Titolo</th><th>Studente Destinatario</th><th>Formato</th><th>Data</th><th>Azioni</th></tr>
            </thead>
            <tbody>
            <c:forEach items="${materiali}" var="mat">
                <tr>
                    <td><c:out value="${mat.titolo}"/></td>
                    <td><c:out value="${mat.nomeRichiedente} ${mat.cognomeRichiedente}"/></td>
                    <td>${mat.formato}</td>
                    <td>${mat.dataCaricamento}</td>
                    <td>
                        <a href="${pageContext.request.contextPath}/DownloadMaterialeServlet?idMateriale=${mat.idMateriale}">Scarica</a>
                        <form action="${pageContext.request.contextPath}/CaricaMaterialeServlet" method="post" style="display:inline; margin-left:8px;">
                            <input type="hidden" name="azione" value="elimina">
                            <input type="hidden" name="idMateriale" value="${mat.idMateriale}">
                            <button type="submit">Elimina</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>

    <!-- 5. RECENSIONI RICEVUTE E MEDIA -->
    <div class="card" id="sezione-recensioni">
        <h2>5. Recensioni Ricevute (Media: ${mediaValutazioni} / 5 ★)</h2>
        <table>
            <thead>
            <tr><th>Studente</th><th>Materia</th><th>Voto</th><th>Commento</th><th>Data</th></tr>
            </thead>
            <tbody>
            <c:forEach items="${recensioni}" var="rec">
                <tr>
                    <td><c:out value="${rec.nomeRichiedente} ${rec.cognomeRichiedente}"/></td>
                    <td><c:out value="${rec.nomeMateria}"/></td>
                    <td>${rec.voto} / 5 ★</td>
                    <td><c:out value="${rec.commento}"/></td>
                    <td>${rec.data}</td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>

</div>
</body>
</html>