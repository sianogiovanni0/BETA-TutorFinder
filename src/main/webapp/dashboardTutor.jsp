<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<c:if test="${empty sessionScope.utente or sessionScope.ruolo != 'TUTOR'}">
  <c:redirect url="/login.jsp"/>
</c:if>

<!DOCTYPE html>
<html lang="it">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Dashboard Tutor - TutorFinder</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=2">
</head>
<body>

<header class="navbar">
  <div class="navbar-inner" style="max-width: 1180px;">
    <a href="${pageContext.request.contextPath}/DashboardTutorServlet" class="brand-logo" style="display: flex; align-items: center;">
      <img src="${pageContext.request.contextPath}/images/Logo_TutorFinder.jpeg" alt="TutorFinder" style="height: 100px; width: auto; object-fit: contain;">
    </a>

    <div class="nav-actions" style="margin-right: 0; gap: 0.75rem; display: flex; align-items: center;">
      <div class="user-menu" style="position: relative;">
        <button type="button" id="userMenuBtn" class="btn btn-outline-primary nav-btn"
                style="display: flex; width: auto; white-space: nowrap; align-items: center; gap: 0.4rem;">
          <span>${sessionScope.utente.nome} ${sessionScope.utente.cognome}</span>
          <span style="font-size: 0.75rem;">▾</span>
        </button>

        <div id="userDropdown" class="user-dropdown">
          <span class="active-page">Dashboard</span>
          <a href="${pageContext.request.contextPath}/modificaProfiloTutor.jsp">Il mio Profilo</a>
          <a href="${pageContext.request.contextPath}/RecensioniTutorServlet">Recensioni Ricevute</a>
          <div style="height: 1px; background-color: var(--border-subtle); margin: 0.35rem 0;"></div>
          <a href="${pageContext.request.contextPath}/LogoutServlet" style="color: #B91C1C; font-weight: 600;">Esci</a>
        </div>
      </div>
    </div>
  </div>
</header>

<main style="max-width: 1140px; margin: 2rem auto; padding: 0 1.25rem;">

  <%-- Intestazione Benvenuto --%>
  <div style="display: flex; flex-wrap: wrap; justify-content: space-between; align-items: center; gap: 1rem; margin-bottom: 1.5rem;">
    <div>
      <h1 style="font-size: 1.55rem; font-weight: 700; color: var(--text-dark); margin-bottom: 0.2rem;">
        Area Tutor — ${sessionScope.utente.nome} ${sessionScope.utente.cognome}
      </h1>
      <p style="font-size: 0.9rem; color: var(--text-muted);">
        Tariffa: <strong><fmt:formatNumber value="${sessionScope.utente.tariffaOraria}" minFractionDigits="2" maxFractionDigits="2"/> €/h</strong>
        • Modalità: <strong>${sessionScope.utente.modalitaSupportate}</strong>
      </p>
    </div>
  </div>

  <%-- Messaggi di conferma / errore --%>
  <c:if test="${not empty requestScope.errore}">
    <div class="alert alert-error">${requestScope.errore}</div>
  </c:if>
  <c:if test="${param.msg == 'slot_aggiunto'}">
    <div class="alert alert-success">Nuovo slot di disponibilità aggiunto al calendario.</div>
  </c:if>
  <c:if test="${param.msg == 'slot_eliminato'}">
    <div class="alert alert-success">Slot rimosso con successo.</div>
  </c:if>
  <c:if test="${param.msg == 'stato_aggiornato'}">
    <div class="alert alert-success">Stato della prenotazione aggiornato con successo.</div>
  </c:if>
  <c:if test="${param.msg == 'materia_aggiunta' or param.msg == 'materia_rimossa'}">
    <div class="alert alert-success">Elenco materie insegnate aggiornato.</div>
  </c:if>
  <c:if test="${param.msg == 'materiale_caricato' or param.msg == 'materiale_eliminato'}">
    <div class="alert alert-success">Archivio materiali didattici aggiornato.</div>
  </c:if>

  <c:if test="${param.err == 'slot_passato'}">
    <div class="alert alert-error">Non puoi inserire uno slot in una data o orario già trascorsi.</div>
  </c:if>
  <c:if test="${param.err == 'orario_inverso'}">
    <div class="alert alert-error">L'orario di fine deve essere successivo all'orario di inizio.</div>
  </c:if>
  <c:if test="${param.err == 'slot_sovrapposto'}">
    <div class="alert alert-error">Esiste già uno slot sovrapposto in quella fascia oraria.</div>
  </c:if>
  <c:if test="${param.err == 'slot_non_eliminabile'}">
    <div class="alert alert-error">Impossibile eliminare uno slot già occupato da una prenotazione.</div>
  </c:if>

  <%-- 1. REPORT STORICO ORE & KPI --%>
  <section style="display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 1rem; margin-bottom: 1.75rem;">
    <div class="auth-card" style="max-width: 100%; margin: 0; padding: 1.25rem;">
      <div style="font-size: 0.82rem; color: var(--text-muted); font-weight: 600;">Lezioni Completate</div>
      <div style="font-size: 1.65rem; font-weight: 700; color: var(--text-dark); margin-top: 0.25rem;">
        ${reportOre.lezioniCompletate}
      </div>
    </div>
    <div class="auth-card" style="max-width: 100%; margin: 0; padding: 1.25rem;">
      <div style="font-size: 0.82rem; color: var(--text-muted); font-weight: 600;">Totale Ore Erogate</div>
      <div style="font-size: 1.65rem; font-weight: 700; color: var(--primary-color); margin-top: 0.25rem;">
        ${reportOre.totaleOre} h
      </div>
    </div>
    <div class="auth-card" style="max-width: 100%; margin: 0; padding: 1.25rem;">
      <div style="font-size: 0.82rem; color: var(--text-muted); font-weight: 600;">Compenso Maturato</div>
      <div style="font-size: 1.65rem; font-weight: 700; color: #059669; margin-top: 0.25rem;">
        <fmt:formatNumber value="${reportOre.guadagnoTotale}" minFractionDigits="2" maxFractionDigits="2"/> €
      </div>
    </div>
    <div class="auth-card" style="max-width: 100%; margin: 0; padding: 1.25rem;">
      <div style="font-size: 0.82rem; color: var(--text-muted); font-weight: 600;">Media Valutazioni</div>
      <div style="font-size: 1.65rem; font-weight: 700; color: #D97706; margin-top: 0.25rem;">
        ★ <fmt:formatNumber value="${sessionScope.utente.mediaValutazione}" minFractionDigits="1" maxFractionDigits="1"/> / 5.0
      </div>
    </div>
  </section>

  <%-- 2. GESTIONE RICHIESTE DI PRENOTAZIONE --%>
  <section class="auth-card" style="max-width: 100%; margin: 0 0 1.75rem 0; padding: 1.5rem;">
    <h2 style="font-size: 1.2rem; font-weight: 700; color: var(--text-dark); margin-bottom: 1rem;">
      Richieste e Storico Prenotazioni
    </h2>

    <c:choose>
      <c:when test="${empty prenotazioniList}">
        <p style="font-size: 0.9rem; color: var(--text-muted);">Nessuna richiesta di prenotazione ricevuta al momento.</p>
      </c:when>
      <c:otherwise>
        <div style="display: flex; flex-direction: column; gap: 0.85rem;">
          <c:forEach var="p" items="${prenotazioniList}">
            <div style="border: 1px solid var(--border-color); border-radius: 10px; padding: 1rem 1.25rem;
                        display: flex; flex-wrap: wrap; justify-content: space-between; align-items: center; gap: 1rem;">
              <div>
                <div style="display: flex; align-items: center; gap: 0.6rem; margin-bottom: 0.25rem;">
                  <strong style="font-size: 1rem; color: var(--text-dark);">${p.nomeMateria}</strong>
                  <span style="font-size: 0.78rem; font-weight: 700; padding: 0.15rem 0.6rem; border-radius: 999px;
                          background: ${p.stato == 'In Attesa' ? '#FEF3C7' : (p.stato == 'Confermata' ? '#DBEAFE' : (p.stato == 'Completata' ? '#D1FAE5' : '#FEE2E2'))};
                          color: ${p.stato == 'In Attesa' ? '#92400E' : (p.stato == 'Confermata' ? '#1E40AF' : (p.stato == 'Completata' ? '#065F46' : '#991B1B'))};">
                      ${p.stato}
                  </span>
                </div>
                <div style="font-size: 0.88rem; color: var(--text-muted);">
                  Studente: <strong style="color: var(--text-dark);">${p.nomeRichiedente} ${p.cognomeRichiedente}</strong> (${p.emailRichiedente})
                  • Data: <strong>${p.dataLezione}</strong> (${p.oraInizio} - ${p.oraFine})
                  • Modalità: <strong>${p.modalitaScelta}</strong>
                </div>
              </div>

              <div style="display: flex; flex-wrap: wrap; align-items: center; gap: 0.5rem;">
                  <%-- Servizio MostraDatiRichiedente --%>
                <button type="button" class="btn btn-outline-neutral"
                        style="width: auto; padding: 0.4rem 0.75rem; font-size: 0.82rem; white-space: nowrap;"
                        onclick="apriDatiStudente(this)"
                        data-nome="${fn:escapeXml(p.nomeRichiedente)} ${fn:escapeXml(p.cognomeRichiedente)}"
                        data-email="${fn:escapeXml(p.emailRichiedente)}"
                        data-nascita="${p.dataDiNascitaRichiedente}"
                        data-cdl="${fn:escapeXml(p.corsoDiLaureaRichiedente)}"
                        data-anno="${p.annoIscrizioneRichiedente}"
                        data-bio="${not empty p.bioRichiedente ? fn:escapeXml(p.bioRichiedente) : 'Nessuna biografia inserita.'}">
                  Dati Studente
                </button>

                <c:if test="${p.stato == 'In Attesa'}">
                  <form action="${pageContext.request.contextPath}/GestionePrenotazioniTutorServlet" method="POST">
                    <input type="hidden" name="idPrenotazione" value="${p.idPrenotazione}">
                    <input type="hidden" name="nuovoStato" value="Confermata">
                    <button type="submit" class="btn btn-primary" style="width: auto; padding: 0.4rem 0.85rem; font-size: 0.84rem;">
                      Conferma
                    </button>
                  </form>
                  <form action="${pageContext.request.contextPath}/GestionePrenotazioniTutorServlet" method="POST">
                    <input type="hidden" name="idPrenotazione" value="${p.idPrenotazione}">
                    <input type="hidden" name="nuovoStato" value="Annullata">
                    <button type="submit" class="btn btn-outline-neutral"
                            style="width: auto; padding: 0.4rem 0.85rem; font-size: 0.84rem; color: #B91C1C;">
                      Rifiuta
                    </button>
                  </form>
                </c:if>

                <c:if test="${p.stato == 'Confermata'}">
                  <form action="${pageContext.request.contextPath}/GestionePrenotazioniTutorServlet" method="POST">
                    <input type="hidden" name="idPrenotazione" value="${p.idPrenotazione}">
                    <input type="hidden" name="nuovoStato" value="Completata">
                    <button type="submit" class="btn btn-primary"
                            style="width: auto; padding: 0.4rem 0.85rem; font-size: 0.84rem; background-color: #059669;">
                      Segna Completata
                    </button>
                  </form>
                  <form action="${pageContext.request.contextPath}/GestionePrenotazioniTutorServlet" method="POST">
                    <input type="hidden" name="idPrenotazione" value="${p.idPrenotazione}">
                    <input type="hidden" name="nuovoStato" value="Annullata">
                    <button type="submit" class="btn btn-outline-neutral"
                            style="width: auto; padding: 0.4rem 0.85rem; font-size: 0.84rem; color: #B91C1C;">
                      Annulla
                    </button>
                  </form>
                </c:if>
              </div>
            </div>
          </c:forEach>
        </div>
      </c:otherwise>
    </c:choose>
  </section>

  <%-- 3. GRIGLIA CENTRALE: CALENDARIO SLOT + MATERIE INSEGNATE --%>
  <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(340px, 1fr)); gap: 1.5rem; margin-bottom: 1.75rem; align-items: start;">

    <%-- CALENDARIO DISPONIBILITÀ --%>
    <section class="auth-card" style="max-width: 100%; margin: 0; padding: 1.5rem;">
      <h2 style="font-size: 1.15rem; font-weight: 700; color: var(--text-dark); margin-bottom: 1rem;">
        Calendario Disponibilità
      </h2>

      <form action="${pageContext.request.contextPath}/GestioneSlotServlet" method="POST" style="margin-bottom: 1.25rem;">
        <input type="hidden" name="azione" value="aggiungiSlot">
        <div class="form-group">
          <label for="data">Data *</label>
          <input type="date" id="data" name="data" class="form-control" required>
        </div>
        <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 0.75rem;">
          <div class="form-group">
            <label for="oraInizio">Ora Inizio *</label>
            <input type="time" id="oraInizio" name="oraInizio" class="form-control" required>
          </div>
          <div class="form-group">
            <label for="oraFine">Ora Fine *</label>
            <input type="time" id="oraFine" name="oraFine" class="form-control" required>
          </div>
        </div>
        <button type="submit" class="btn btn-primary">Aggiungi Slot</button>
      </form>

      <div class="divider">I tuoi Slot</div>
      <div style="display: flex; flex-direction: column; gap: 0.5rem; max-height: 260px; overflow-y: auto;">
        <c:forEach var="s" items="${slotsList}">
          <div style="display: flex; justify-content: space-between; align-items: center;
                      padding: 0.55rem 0.75rem; border: 1px solid var(--border-color); border-radius: 8px; font-size: 0.88rem;">
            <div>
              <strong>${s.data}</strong> • ${s.oraInizio} - ${s.oraFine}
              <span style="margin-left: 0.4rem; font-size: 0.75rem; font-weight: 700;
                      color: ${s.statoSlot == 'Disponibile' ? '#059669' : '#B91C1C'};">
                [${s.statoSlot}]
              </span>
            </div>
            <c:if test="${s.statoSlot == 'Disponibile'}">
              <form action="${pageContext.request.contextPath}/GestioneSlotServlet" method="POST">
                <input type="hidden" name="azione" value="eliminaSlot">
                <input type="hidden" name="idSlot" value="${s.idSlot}">
                <button type="submit" style="background: none; border: none; color: #B91C1C; font-weight: 600; cursor: pointer;">
                  Elimina
                </button>
              </form>
            </c:if>
          </div>
        </c:forEach>
        <c:if test="${empty slotsList}">
          <p style="font-size: 0.86rem; color: var(--text-muted);">Nessuno slot inserito.</p>
        </c:if>
      </div>
    </section>

    <%-- MATERIE INSEGNATE --%>
    <section class="auth-card" style="max-width: 100%; margin: 0; padding: 1.5rem;">
      <h2 style="font-size: 1.15rem; font-weight: 700; color: var(--text-dark); margin-bottom: 1rem;">
        Materie Insegnate
      </h2>

      <form action="${pageContext.request.contextPath}/GestioneSlotServlet" method="POST" style="margin-bottom: 1.25rem;">
        <input type="hidden" name="azione" value="aggiungiMateria">
        <div class="form-group">
          <label for="idMateria">Aggiungi Materia dal Catalogo</label>
          <select id="idMateria" name="idMateria" class="form-control" required>
            <option value="">-- Seleziona una materia --</option>
            <c:forEach var="m" items="${tutteMaterie}">
              <option value="${m.idMateria}">${m.nomeMateria} (${m.corsoDiLaurea})</option>
            </c:forEach>
          </select>
        </div>
        <button type="submit" class="btn btn-primary">Associa Materia</button>
      </form>

      <div class="divider">Materie Attive</div>
      <div style="display: flex; flex-direction: column; gap: 0.5rem;">
        <c:forEach var="mi" items="${materieInsegnate}">
          <div style="display: flex; justify-content: space-between; align-items: center;
                      padding: 0.55rem 0.75rem; border: 1px solid var(--border-color); border-radius: 8px; font-size: 0.88rem;">
            <span><strong>${mi.nomeMateria}</strong> <span style="color: var(--text-muted);">(${mi.corsoDiLaurea})</span></span>
            <form action="${pageContext.request.contextPath}/GestioneSlotServlet" method="POST">
              <input type="hidden" name="azione" value="rimuoviMateria">
              <input type="hidden" name="idMateria" value="${mi.idMateria}">
              <button type="submit" style="background: none; border: none; color: #B91C1C; font-weight: 600; cursor: pointer;">
                Rimuovi
              </button>
            </form>
          </div>
        </c:forEach>
        <c:if test="${empty materieInsegnate}">
          <p style="font-size: 0.86rem; color: var(--text-muted);">Nessuna materia associata. Aggiungine almeno una per ricevere prenotazioni.</p>
        </c:if>
      </div>
    </section>
  </div>

  <%-- 4. GESTIONE MATERIALI DIDATTICI --%>
  <section class="auth-card" style="max-width: 100%; margin: 0; padding: 1.5rem;">
    <h2 style="font-size: 1.15rem; font-weight: 700; color: var(--text-dark); margin-bottom: 1rem;">
      Materiali Didattici per gli Studenti
    </h2>

    <c:choose>
      <c:when test="${empty studentiList}">
        <p style="font-size: 0.88rem; color: var(--text-muted); margin-bottom: 1rem;">
          Potrai caricare materiali didattici non appena avrai almeno uno studente con una prenotazione attiva o completata.
        </p>
      </c:when>
      <c:otherwise>
        <form action="${pageContext.request.contextPath}/GestioneMaterialiServlet" method="POST" enctype="multipart/form-data"
              style="display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 0.85rem; align-items: end; margin-bottom: 1.25rem;">
          <input type="hidden" name="azione" value="carica">

          <div class="form-group" style="margin-bottom: 0;">
            <label for="idRichiedente">Studente Destinatario *</label>
            <select id="idRichiedente" name="idRichiedente" class="form-control" required>
              <option value="">-- Seleziona studente --</option>
              <c:forEach var="st" items="${studentiList}">
                <option value="${st.idRichiedente}">${st.nome} ${st.cognome} (${st.corsoDiLaurea})</option>
              </c:forEach>
            </select>
          </div>

          <div class="form-group" style="margin-bottom: 0;">
            <label for="titolo">Titolo Materiale *</label>
            <input type="text" id="titolo" name="titolo" class="form-control" maxlength="150" placeholder="Es. Appunti Analisi 1" required>
          </div>

          <div class="form-group" style="margin-bottom: 0;">
            <label for="fileMateriale">File (PDF, DOCX, ZIP, max 10MB) *</label>
            <input type="file" id="fileMateriale" name="fileMateriale" class="form-control" required>
          </div>

          <button type="submit" class="btn btn-primary">Carica Materiale</button>
        </form>
      </c:otherwise>
    </c:choose>

    <c:if test="${not empty materialiList}">
      <div class="divider">Materiali Caricati</div>
      <div style="display: flex; flex-direction: column; gap: 0.5rem;">
        <c:forEach var="mat" items="${materialiList}">
          <div style="display: flex; flex-wrap: wrap; justify-content: space-between; align-items: center; gap: 0.75rem;
                      padding: 0.6rem 0.85rem; border: 1px solid var(--border-color); border-radius: 8px; font-size: 0.88rem;">
            <div>
              <strong>${mat.titolo}</strong> <span style="color: var(--text-muted);">[${mat.formato}]</span>
              • Destinatario: <strong>${mat.nomeRichiedente} ${mat.cognomeRichiedente}</strong>
            </div>
            <div style="display: flex; gap: 0.75rem; align-items: center;">
              <a href="${pageContext.request.contextPath}/DownloadMaterialeServlet?idMateriale=${mat.idMateriale}"
                 style="color: var(--primary-color); font-weight: 600; text-decoration: none;">
                Scarica
              </a>
              <form action="${pageContext.request.contextPath}/GestioneMaterialiServlet" method="POST">
                <input type="hidden" name="azione" value="elimina">
                <input type="hidden" name="idMateriale" value="${mat.idMateriale}">
                <button type="submit" style="background: none; border: none; color: #B91C1C; font-weight: 600; cursor: pointer;">
                  Elimina
                </button>
              </form>
            </div>
          </div>
        </c:forEach>
      </div>
    </c:if>
  </section>

</main>

<%-- MODALE DETTAGLI RICHIEDENTE (Servizio MostraDatiRichiedente) --%>
<div id="studenteModal" onclick="if(event.target===this) this.style.display='none'"
     style="display: none; position: fixed; inset: 0; background: rgba(15, 23, 42, 0.45); z-index: 2000;
            align-items: center; justify-content: center; padding: 1rem;">
  <div class="auth-card" style="max-width: 460px; width: 100%; position: relative; margin: 0; padding: 1.5rem;">
    <h2 id="modNome" style="font-size: 1.25rem; font-weight: 700; margin-bottom: 0.85rem; color: var(--text-dark);"></h2>
    <div style="display: flex; flex-direction: column; gap: 0.45rem; font-size: 0.92rem; color: var(--text-dark);">
      <div><strong>Email:</strong> <span id="modEmail"></span></div>
      <div><strong>Data di nascita:</strong> <span id="modNascita"></span></div>
      <div><strong>Corso di Laurea:</strong> <span id="modCdl"></span></div>
      <div><strong>Anno di iscrizione:</strong> <span id="modAnno"></span></div>
    </div>
    <div style="margin-top: 0.9rem;">
      <div style="font-size: 0.82rem; font-weight: 600; color: var(--text-muted); margin-bottom: 0.25rem;">Biografia</div>
      <p id="modBio" style="margin: 0; padding: 0.75rem; background: #F8FAFC; border: 1px solid var(--border-color);
                            border-radius: 8px; font-size: 0.88rem; color: var(--text-dark); line-height: 1.45;"></p>
    </div>
    <button type="button" class="btn btn-primary" style="margin-top: 1.15rem;"
            onclick="document.getElementById('studenteModal').style.display='none'">
      Chiudi
    </button>
  </div>
</div>

<script>
  // Apertura/chiusura menu profilo
  const userMenuBtn = document.getElementById("userMenuBtn");
  const userDropdown = document.getElementById("userDropdown");
  userMenuBtn.addEventListener("click", (e) => {
    e.stopPropagation();
    userDropdown.classList.toggle("open");
  });
  document.addEventListener("click", () => userDropdown.classList.remove("open"));

  // Apertura modale MostraDatiRichiedente
  function apriDatiStudente(btn) {
    document.getElementById("modNome").textContent = btn.dataset.nome;
    document.getElementById("modEmail").textContent = btn.dataset.email;
    document.getElementById("modNascita").textContent = btn.dataset.nascita;
    document.getElementById("modCdl").textContent = btn.dataset.cdl;
    document.getElementById("modAnno").textContent = btn.dataset.anno;
    document.getElementById("modBio").textContent = btn.dataset.bio;
    document.getElementById("studenteModal").style.display = "flex";
  }
</script>
</body>
</html>