-- ============================================================================
-- DATABASE: TutorFinder
-- ============================================================================
DROP DATABASE IF EXISTS tutorfinder;
CREATE DATABASE tutorfinder CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE tutorfinder;
-- ============================================================================
-- 1. CREAZIONE DELLE TABELLE (DDL)
-- ============================================================================
-- Entità: UTENTE
CREATE TABLE Utente (
                        IDUtente INT AUTO_INCREMENT PRIMARY KEY,
                        Nome VARCHAR(50) NOT NULL,
                        Cognome VARCHAR(50) NOT NULL,
                        Email VARCHAR(100) NOT NULL UNIQUE,
                        Password VARCHAR(255) NOT NULL,
                        DataDiNascita DATE NOT NULL,
                        Bio TEXT
);
-- Entità: RICHIEDENTE
CREATE TABLE Richiedente (
                             IDUtente INT PRIMARY KEY,
                             AnnoIscrizione YEAR NOT NULL,
                             CorsoDiLaurea VARCHAR(100) NOT NULL,
                             CONSTRAINT fk_richiedente_utente
                                 FOREIGN KEY (IDUtente) REFERENCES Utente(IDUtente)
                                     ON DELETE CASCADE ON UPDATE CASCADE
);

-- Entità: TUTOR
CREATE TABLE Tutor (
                       IDUtente INT PRIMARY KEY,
                       TariffaOraria DECIMAL(6, 2) NOT NULL CHECK (TariffaOraria > 0),
                       ModalitaSupportate ENUM('Online', 'In Presenza', 'Entrambe') NOT NULL,
                       MediaValutazione DECIMAL(3, 2) DEFAULT 0.00 CHECK (MediaValutazione BETWEEN 0 AND 5),
                       CONSTRAINT fk_tutor_utente
                           FOREIGN KEY (IDUtente) REFERENCES Utente(IDUtente)
                               ON DELETE CASCADE ON UPDATE CASCADE
);
-- Entità: MATERIA
CREATE TABLE Materia (
                         IDMateria INT AUTO_INCREMENT PRIMARY KEY,
                         NomeMateria VARCHAR(100) NOT NULL,
                         CorsoDiLaurea VARCHAR(100) NOT NULL
);
-- Relazione: INSEGNARE (TUTOR (1,N) - MATERIA (0,N))
CREATE TABLE Insegnare (
                           IDTutor INT NOT NULL,
                           IDMateria INT NOT NULL,
                           PRIMARY KEY (IDTutor, IDMateria),
                           CONSTRAINT fk_insegnare_tutor
                               FOREIGN KEY (IDTutor) REFERENCES Tutor(IDUtente)
                                   ON DELETE CASCADE ON UPDATE CASCADE,
                           CONSTRAINT fk_insegnare_materia
                               FOREIGN KEY (IDMateria) REFERENCES Materia(IDMateria)
                                   ON DELETE CASCADE ON UPDATE CASCADE
);
-- Entità: MATERIALE_DIDATTICO
-- Accorpa le relazioni CARICARE (Tutor (0,N) - Materiale (1,1)) e DESTINARE (Richiedente (0,N) - Materiale (1,1))
CREATE TABLE Materiale_Didattico (
                                     IDMateriale INT AUTO_INCREMENT PRIMARY KEY,
                                     Titolo VARCHAR(150) NOT NULL,
                                     PercorsoFile VARCHAR(255) NOT NULL,
                                     Formato VARCHAR(20) NOT NULL,
                                     DataCaricamento DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                     IDTutor INT NOT NULL,
                                     IDRichiedente INT NOT NULL,
                                     CONSTRAINT fk_materiale_tutor
                                         FOREIGN KEY (IDTutor) REFERENCES Tutor(IDUtente)
                                             ON DELETE CASCADE ON UPDATE CASCADE,
                                     CONSTRAINT fk_materiale_richiedente
                                         FOREIGN KEY (IDRichiedente) REFERENCES Richiedente(IDUtente)
                                             ON DELETE CASCADE ON UPDATE CASCADE
);
-- Entità: SLOT_DISPONIBILITA
-- Accorpa la relazione DEFINIRE (Tutor (0,N) - Slot (1,1))
CREATE TABLE Slot_Disponibilita (
                                    IDSlot INT AUTO_INCREMENT PRIMARY KEY,
                                    Data DATE NOT NULL,
                                    OraInizio TIME NOT NULL,
                                    OraFine TIME NOT NULL,
                                    StatoSlot ENUM('Disponibile', 'Occupato', 'Annullato') NOT NULL DEFAULT 'Disponibile',
                                    IDTutor INT NOT NULL,
                                    CONSTRAINT chk_orario_slot CHECK (OraFine > OraInizio),
                                    CONSTRAINT fk_slot_tutor
                                        FOREIGN KEY (IDTutor) REFERENCES Tutor(IDUtente)
                                            ON DELETE CASCADE ON UPDATE CASCADE
);
-- Entità: PRENOTAZIONE
-- Accorpa:
-- 1) EFFETTUARE (Richiedente (0,N) - Prenotazione (1,1))
-- 2) OCCUPARE (Slot_Disponibilita (0,1) - Prenotazione (1,1))
-- 3) RIGUARDARE (Materia (0,N) - Prenotazione (1,1))
CREATE TABLE Prenotazione (
                              IDPrenotazione INT AUTO_INCREMENT PRIMARY KEY,
                              DataPrenotazione DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              ModalitaScelta ENUM('Online', 'In Presenza') NOT NULL,
                              Tariffa DECIMAL(6, 2) NOT NULL CHECK (Tariffa > 0),
                              Stato ENUM('In Attesa', 'Confermata', 'Completata', 'Annullata') NOT NULL DEFAULT 'In Attesa',
                              IDRichiedente INT NOT NULL,
                              IDSlot INT NOT NULL UNIQUE,
                              IDMateria INT NOT NULL,
                              CONSTRAINT fk_prenotazione_richiedente
                                  FOREIGN KEY (IDRichiedente) REFERENCES Richiedente(IDUtente)
                                      ON DELETE CASCADE ON UPDATE CASCADE,
                              CONSTRAINT fk_prenotazione_slot
                                  FOREIGN KEY (IDSlot) REFERENCES Slot_Disponibilita(IDSlot)
                                      ON DELETE RESTRICT ON UPDATE CASCADE,
                              CONSTRAINT fk_prenotazione_materia
                                  FOREIGN KEY (IDMateria) REFERENCES Materia(IDMateria)
                                      ON DELETE RESTRICT ON UPDATE CASCADE
);
-- Entità: RECENSIONE
-- Accorpa VALUTARE (Prenotazione (0,1) - Recensione (1,1))
CREATE TABLE Recensione (
                            IDRecensione INT AUTO_INCREMENT PRIMARY KEY,
                            Voto TINYINT NOT NULL CHECK (Voto BETWEEN 1 AND 5),
                            Commento TEXT,
                            Data DATE NOT NULL,
                            IDPrenotazione INT NOT NULL UNIQUE,
                            CONSTRAINT fk_recensione_prenotazione
                                FOREIGN KEY (IDPrenotazione) REFERENCES Prenotazione(IDPrenotazione)
                                    ON DELETE CASCADE ON UPDATE CASCADE
);

-- Vista per calcolare dinamicamente l'attributo derivato MediaValutazione del Tutor
CREATE VIEW Vista_Media_Tutor AS
SELECT
    t.IDUtente AS IDTutor,
    u.Nome,
    u.Cognome,
    ROUND(COALESCE(AVG(r.Voto), 0), 2) AS MediaCalcolata,
    COUNT(r.IDRecensione) AS TotaleRecensioni
FROM Tutor t
         JOIN Utente u ON t.IDUtente = u.IDUtente
         LEFT JOIN Slot_Disponibilita s ON t.IDUtente = s.IDTutor
         LEFT JOIN Prenotazione p ON s.IDSlot = p.IDSlot
         LEFT JOIN Recensione r ON p.IDPrenotazione = r.IDPrenotazione
GROUP BY t.IDUtente, u.Nome, u.Cognome;


-- ============================================================================
-- 2. POPOLAMENTO DATI DI ESEMPIO (DML - 50 RECORD PER TABELLA/ENTITÀ)
-- ============================================================================

-- ----------------------------------------------------------------------------
-- UTENTE (50 utenti: ID 1..25 Richiedenti, ID 26..50 Tutor)
-- ----------------------------------------------------------------------------
INSERT INTO Utente (IDUtente, Nome, Cognome, Email, Password, DataDiNascita, Bio) VALUES
                                                                                      (1, 'Luca', 'Esposito', 'luca.esposito1@studenti.unisa.it', SHA2('Password123!', 256), '2003-04-12', 'Studente di Informatica appassionato di sviluppo web e basi di dati.'),
                                                                                      (2, 'Giulia', 'Russo', 'giulia.russo2@studenti.unisa.it', SHA2('Password123!', 256), '2004-08-23', 'Cerco supporto per gli esami matematici del primo anno.'),
                                                                                      (3, 'Marco', 'Romano', 'marco.romano3@studenti.unisa.it', SHA2('Password123!', 256), '2002-11-05', 'Fuorisede a Fisciano, amo la programmazione object oriented.'),
                                                                                      (4, 'Chiara', 'Colombo', 'chiara.colombo4@studenti.unisa.it', SHA2('Password123!', 256), '2003-01-19', 'Studentessa di Ingegneria Gestionale.'),
                                                                                      (5, 'Alessandro', 'Ricci', 'alessandro.ricci5@studenti.unisa.it', SHA2('Password123!', 256), '2004-06-30', 'Appassionato di algoritmi e strutture dati.'),
                                                                                      (6, 'Sofia', 'Marino', 'sofia.marino6@studenti.unisa.it', SHA2('Password123!', 256), '2003-09-14', 'Studio Fisica e cerco ripetizioni di Analisi II.'),
                                                                                      (7, 'Matteo', 'Greco', 'matteo.greco7@studenti.unisa.it', SHA2('Password123!', 256), '2002-03-27', 'Cerco tutor per preparazione esame di Reti di Calcolatori.'),
                                                                                      (8, 'Elena', 'Bruno', 'elena.bruno8@studenti.unisa.it', SHA2('Password123!', 256), '2004-12-02', 'Matricola di Economia e Management.'),
                                                                                      (9, 'Davide', 'Gallo', 'davide.gallo9@studenti.unisa.it', SHA2('Password123!', 256), '2003-07-18', 'Studente lavoratore, preferisco lezioni online la sera.'),
                                                                                      (10, 'Martina', 'Conti', 'martina.conti10@studenti.unisa.it', SHA2('Password123!', 256), '2004-02-11', 'Studentessa di Matematica.'),
                                                                                      (11, 'Simone', 'De Luca', 'simone.deluca11@studenti.unisa.it', SHA2('Password123!', 256), '2002-10-09', 'Cerco aiuto per progetti in Java e SQL.'),
                                                                                      (12, 'Sara', 'Mancini', 'sara.mancini12@studenti.unisa.it', SHA2('Password123!', 256), '2003-05-25', 'Studentessa di Chimica e Tecnologie Farmaceutiche.'),
                                                                                      (13, 'Andrea', 'Costa', 'andrea.costa13@studenti.unisa.it', SHA2('Password123!', 256), '2004-03-04', 'Appassionato di intelligenza artificiale e machine learning.'),
                                                                                      (14, 'Federica', 'Giordano', 'federica.giordano14@studenti.unisa.it', SHA2('Password123!', 256), '2003-08-16', 'Cerco ripetizioni di Statistica e Probabilità.'),
                                                                                      (15, 'Lorenzo', 'Rizzo', 'lorenzo.rizzo15@studenti.unisa.it', SHA2('Password123!', 256), '2002-12-29', 'Studente al terzo anno di Informatica.'),
                                                                                      (16, 'Alessia', 'Lombardi', 'alessia.lombardi16@studenti.unisa.it', SHA2('Password123!', 256), '2004-07-07', 'Studentessa di Lingue e Culture Straniere.'),
                                                                                      (17, 'Francesco', 'Moretti', 'francesco.moretti17@studenti.unisa.it', SHA2('Password123!', 256), '2003-02-21', 'Cerco supporto per Sistemi Operativi in C.'),
                                                                                      (18, 'Valentina', 'Barbieri', 'valentina.barbieri18@studenti.unisa.it', SHA2('Password123!', 256), '2004-10-15', 'Studentessa di Scienze Biologiche.'),
                                                                                      (19, 'Gabriele', 'Fontana', 'gabriele.fontana19@studenti.unisa.it', SHA2('Password123!', 256), '2002-06-01', 'Preparazione esami sessione invernale.'),
                                                                                      (20, 'Beatrice', 'Santoro', 'beatrice.santoro20@studenti.unisa.it', SHA2('Password123!', 256), '2003-11-20', 'Studentessa di Ingegneria Informatica.'),
                                                                                      (21, 'Antonio', 'Mariani', 'antonio.mariani21@studenti.unisa.it', SHA2('Password123!', 256), '2004-04-08', 'Cerco ripasso intensivo di Fisica Generale.'),
                                                                                      (22, 'Giorgia', 'Rinaldi', 'giorgia.rinaldi22@studenti.unisa.it', SHA2('Password123!', 256), '2003-09-28', 'Studentessa di Giurisprudenza.'),
                                                                                      (23, 'Filippo', 'Caruso', 'filippo.caruso23@studenti.unisa.it', SHA2('Password123!', 256), '2002-01-13', 'Cerco aiuto per Ricerca Operativa.'),
                                                                                      (24, 'Alice', 'Ferrara', 'alice.ferrara24@studenti.unisa.it', SHA2('Password123!', 256), '2004-05-03', 'Studentessa di Medicina e Chirurgia.'),
                                                                                      (25, 'Emanuele', 'Galli', 'emanuele.galli25@studenti.unisa.it', SHA2('Password123!', 256), '2003-12-17', 'Studente di Informatica interessato alla sicurezza informatica.'),
                                                                                      (26, 'Riccardo', 'Martini', 'riccardo.martini26@tutor.unisa.it', SHA2('Password123!', 256), '1999-03-15', 'Laureato magistrale in Informatica con 110L, 4 anni di esperienza come tutor.'),
                                                                                      (27, 'Camilla', 'Leone', 'camilla.leone27@tutor.unisa.it', SHA2('Password123!', 256), '2000-07-22', 'Dottoranda in Matematica, offro ripetizioni chiare e mirate.'),
                                                                                      (28, 'Stefano', 'Longo', 'stefano.longo28@tutor.unisa.it', SHA2('Password123!', 256), '1998-11-10', 'Ingegnere del software senior, aiuto studenti con Java, C e Python.'),
                                                                                      (29, 'Claudia', 'Gentile', 'claudia.gentile29@tutor.unisa.it', SHA2('Password123!', 256), '2000-02-05', 'Specializzata in Analisi Matematica e Geometria.'),
                                                                                      (30, 'Michele', 'Martinelli', 'michele.martinelli30@tutor.unisa.it', SHA2('Password123!', 256), '1999-09-30', 'Tutor di Basi di Dati, SQL e progettazione concettuale/logica.'),
                                                                                      (31, 'Roberta', 'Vitale', 'roberta.vitale31@tutor.unisa.it', SHA2('Password123!', 256), '2001-01-14', 'Studentessa magistrale di Fisica, metodo pratico con molti esercizi.'),
                                                                                      (32, 'Vincenzo', 'Lombardo', 'vincenzo.lombardo32@tutor.unisa.it', SHA2('Password123!', 256), '1997-06-18', 'Consulente IT e docente privato per Reti e Sistemi Operativi.'),
                                                                                      (33, 'Silvia', 'Serra', 'silvia.serra33@tutor.unisa.it', SHA2('Password123!', 256), '2000-12-03', 'Tutor di Economia Aziendale, Microeconomia e Ragioneria.'),
                                                                                      (34, 'Daniele', 'Coppola', 'daniele.coppola34@tutor.unisa.it', SHA2('Password123!', 256), '1999-05-21', 'Esperto in Algoritmi, Strutture Dati e Programmazione Dinamica.'),
                                                                                      (35, 'Paola', 'De Santis', 'paola.desantis35@tutor.unisa.it', SHA2('Password123!', 256), '1998-08-09', 'Biologa ricercatrice, supporto per Chimica Generale e Organica.'),
                                                                                      (36, 'Roberto', 'Marchetti', 'roberto.marchetti36@tutor.unisa.it', SHA2('Password123!', 256), '1999-10-27', 'Ingegnere Elettronico, tutor di Elettrotecnica e Controlli Automatici.'),
                                                                                      (37, 'Monica', 'Parisi', 'monica.parisi37@tutor.unisa.it', SHA2('Password123!', 256), '2000-04-16', 'Laureata in Statistica, aiuto con R, Python e Calcolo delle Probabilità.'),
                                                                                      (38, 'Giuseppe', 'Villa', 'giuseppe.villa38@tutor.unisa.it', SHA2('Password123!', 256), '1997-09-12', 'Sviluppatore Full Stack, tutor per Tecnologie Web, HTML, CSS, JS e PHP.'),
                                                                                      (39, 'Laura', 'Conte', 'laura.conte39@tutor.unisa.it', SHA2('Password123!', 256), '2001-03-08', 'Tutor di Lingua Inglese (certificazione C2) e Traduzione.'),
                                                                                      (40, 'Fabio', 'Ferraro', 'fabio.ferraro40@tutor.unisa.it', SHA2('Password123!', 256), '1998-12-24', 'Esperto di Ricerca Operativa, Programmazione Lineare e Grafi.'),
                                                                                      (41, 'Cristina', 'Ferri', 'cristina.ferri41@tutor.unisa.it', SHA2('Password123!', 256), '2000-06-11', 'Tutor di Diritto Privato e Diritto Costituzionale.'),
                                                                                      (42, 'Nicola', 'Fabbri', 'nicola.fabbri42@tutor.unisa.it', SHA2('Password123!', 256), '1999-01-29', 'Data Scientist, supporto per Machine Learning e PyTorch.'),
                                                                                      (43, 'Eleonora', 'Bianco', 'eleonora.bianco43@tutor.unisa.it', SHA2('Password123!', 256), '2000-11-17', 'Tutor di Chimica Organica e Biochimica.'),
                                                                                      (44, 'Salvatore', 'Grasso', 'salvatore.grasso44@tutor.unisa.it', SHA2('Password123!', 256), '1998-04-02', 'Ingegnere Gestionale, tutor di Impianti Industriali e Logistica.'),
                                                                                      (45, 'Veronica', 'Pellegrini', 'veronica.pellegrini45@tutor.unisa.it', SHA2('Password123!', 256), '2001-08-26', 'Studentessa magistrale in Matematica Applicata.'),
                                                                                      (46, 'Alberto', 'Palumbo', 'alberto.palumbo46@tutor.unisa.it', SHA2('Password123!', 256), '1997-02-15', 'Esperto di Sicurezza Informatica, Crittografia e Pentesting.'),
                                                                                      (47, 'Ilaria', 'Sartori', 'ilaria.sartori47@tutor.unisa.it', SHA2('Password123!', 256), '2000-09-04', 'Tutor di Anatomia, Fisiologia e Biologia Molecolare.'),
                                                                                      (48, 'Massimo', 'Neri', 'massimo.neri48@tutor.unisa.it', SHA2('Password123!', 256), '1999-07-19', 'Tutor di Architettura degli Elaboratori e Assembly MIPS.'),
                                                                                      (49, 'Serena', 'Monti', 'serena.monti49@tutor.unisa.it', SHA2('Password123!', 256), '2000-05-30', 'Laureata in Lettere Classiche, supporto per Latino e Letteratura.'),
                                                                                      (50, 'Claudio', 'Cattaneo', 'claudio.cattaneo50@tutor.unisa.it', SHA2('Password123!', 256), '1998-10-06', 'Tutor di Ingegneria del Software, UML e Design Patterns.');

-- ----------------------------------------------------------------------------
-- RICHIEDENTE (25 record: Utenti 1..25)
-- ----------------------------------------------------------------------------
INSERT INTO Richiedente (IDUtente, AnnoIscrizione, CorsoDiLaurea) VALUES
                                                                      (1, 2023, 'Informatica'),
                                                                      (2, 2024, 'Ingegneria Informatica'),
                                                                      (3, 2022, 'Informatica'),
                                                                      (4, 2023, 'Ingegneria Gestionale'),
                                                                      (5, 2024, 'Informatica'),
                                                                      (6, 2023, 'Fisica'),
                                                                      (7, 2022, 'Informatica'),
                                                                      (8, 2024, 'Economia e Management'),
                                                                      (9, 2023, 'Informatica'),
                                                                      (10, 2024, 'Matematica'),
                                                                      (11, 2022, 'Informatica'),
                                                                      (12, 2023, 'Chimica e Tecnologie Farmaceutiche'),
                                                                      (13, 2024, 'Data Science'),
                                                                      (14, 2023, 'Statistica'),
                                                                      (15, 2022, 'Informatica'),
                                                                      (16, 2024, 'Lingue e Culture Straniere'),
                                                                      (17, 2023, 'Informatica'),
                                                                      (18, 2024, 'Scienze Biologiche'),
                                                                      (19, 2022, 'Ingegneria Elettronica'),
                                                                      (20, 2023, 'Ingegneria Informatica'),
                                                                      (21, 2024, 'Fisica'),
                                                                      (22, 2023, 'Giurisprudenza'),
                                                                      (23, 2022, 'Ingegneria Gestionale'),
                                                                      (24, 2024, 'Medicina e Chirurgia'),
                                                                      (25, 2023, 'Informatica');

-- ----------------------------------------------------------------------------
-- TUTOR (25 record: Utenti 26..50)
-- ----------------------------------------------------------------------------
INSERT INTO Tutor (IDUtente, TariffaOraria, ModalitaSupportate, MediaValutazione) VALUES
                                                                                      (26, 18.00, 'Entrambe', 4.90),
                                                                                      (27, 20.00, 'Online', 4.85),
                                                                                      (28, 22.00, 'Entrambe', 4.95),
                                                                                      (29, 17.50, 'In Presenza', 4.70),
                                                                                      (30, 19.00, 'Entrambe', 4.80),
                                                                                      (31, 16.00, 'Online', 4.65),
                                                                                      (32, 25.00, 'Online', 4.90),
                                                                                      (33, 15.00, 'Entrambe', 4.50),
                                                                                      (34, 20.00, 'Entrambe', 4.88),
                                                                                      (35, 18.50, 'In Presenza', 4.75),
                                                                                      (36, 21.00, 'Online', 4.80),
                                                                                      (37, 19.50, 'Online', 4.92),
                                                                                      (38, 18.00, 'Entrambe', 4.78),
                                                                                      (39, 15.00, 'Online', 4.95),
                                                                                      (40, 20.00, 'In Presenza', 4.60),
                                                                                      (41, 16.50, 'Entrambe', 4.70),
                                                                                      (42, 24.00, 'Online', 4.98),
                                                                                      (43, 18.00, 'In Presenza', 4.82),
                                                                                      (44, 19.00, 'Entrambe', 4.68),
                                                                                      (45, 17.00, 'Online', 4.74),
                                                                                      (46, 23.00, 'Online', 4.91),
                                                                                      (47, 18.50, 'In Presenza', 4.86),
                                                                                      (48, 17.50, 'Entrambe', 4.79),
                                                                                      (49, 14.00, 'Online', 4.65),
                                                                                      (50, 21.00, 'Entrambe', 4.93);

-- ----------------------------------------------------------------------------
-- MATERIA (50 materie universitarie)
-- ----------------------------------------------------------------------------
INSERT INTO Materia (IDMateria, NomeMateria, CorsoDiLaurea) VALUES
                                                                (1, 'Programmazione I', 'Informatica'),
                                                                (2, 'Programmazione Object Oriented', 'Informatica'),
                                                                (3, 'Basi di Dati', 'Informatica'),
                                                                (4, 'Algoritmi e Strutture Dati', 'Informatica'),
                                                                (5, 'Sistemi Operativi', 'Informatica'),
                                                                (6, 'Reti di Calcolatori', 'Informatica'),
                                                                (7, 'Ingegneria del Software', 'Informatica'),
                                                                (8, 'Architettura degli Elaboratori', 'Informatica'),
                                                                (9, 'Tecnologie Software per il Web', 'Informatica'),
                                                                (10, 'Sicurezza Informatica', 'Informatica'),
                                                                (11, 'Machine Learning', 'Informatica'),
                                                                (12, 'Matematica Discreta', 'Informatica'),
                                                                (13, 'Analisi Matematica I', 'Matematica'),
                                                                (14, 'Analisi Matematica II', 'Matematica'),
                                                                (15, 'Geometria e Algebra Lineare', 'Matematica'),
                                                                (16, 'Calcolo delle Probabilità e Statistica', 'Statistica'),
                                                                (17, 'Ricerca Operativa', 'Ingegneria Gestionale'),
                                                                (18, 'Fisica Generale I', 'Fisica'),
                                                                (19, 'Fisica Generale II', 'Fisica'),
                                                                (20, 'Elettrotecnica', 'Ingegneria Elettronica'),
                                                                (21, 'Controlli Automatici', 'Ingegneria Elettronica'),
                                                                (22, 'Chimica Generale e Inorganica', 'Chimica e Tecnologie Farmaceutiche'),
                                                                (23, 'Chimica Organica', 'Chimica e Tecnologie Farmaceutiche'),
                                                                (24, 'Biochimica', 'Scienze Biologiche'),
                                                                (25, 'Biologia Molecolare', 'Scienze Biologiche'),
                                                                (26, 'Anatomia Umana', 'Medicina e Chirurgia'),
                                                                (27, 'Fisiologia Generale', 'Medicina e Chirurgia'),
                                                                (28, 'Microeconomia', 'Economia e Management'),
                                                                (29, 'Macroeconomia', 'Economia e Management'),
                                                                (30, 'Economia Aziendale', 'Economia e Management'),
                                                                (31, 'Diritto Privato', 'Giurisprudenza'),
                                                                (32, 'Diritto Costituzionale', 'Giurisprudenza'),
                                                                (33, 'Lingua Inglese B2', 'Lingue e Culture Straniere'),
                                                                (34, 'Lingua Inglese C1', 'Lingue e Culture Straniere'),
                                                                (35, 'Letteratura Latina', 'Lettere Classiche'),
                                                                (36, 'Impianti Industriali', 'Ingegneria Gestionale'),
                                                                (37, 'Logistica e Supply Chain', 'Ingegneria Gestionale'),
                                                                (38, 'Intelligenza Artificiale', 'Data Science'),
                                                                (39, 'Deep Learning', 'Data Science'),
                                                                (40, 'Programmazione Distribuita', 'Informatica'),
                                                                (41, 'Grafica ed Interattività', 'Informatica'),
                                                                (42, 'Calcolo Numerico', 'Matematica'),
                                                                (43, 'Crittografia', 'Informatica'),
                                                                (44, 'Fondamenti di Telecomunicazioni', 'Ingegneria Informatica'),
                                                                (45, 'Elettronica Digitale', 'Ingegneria Elettronica'),
                                                                (46, 'Farmacologia', 'Chimica e Tecnologie Farmaceutiche'),
                                                                (47, 'Ragioneria Generale', 'Economia e Management'),
                                                                (48, 'Diritto Commerciale', 'Giurisprudenza'),
                                                                (49, 'Linguaggi e Compilatori', 'Informatica'),
                                                                (50, 'Metodi Matematici per Ingegneria', 'Ingegneria Informatica');

-- ----------------------------------------------------------------------------
-- INSEGNARE (50 associazioni Tutor-Materia; tutti i 25 Tutor hanno >= 1 materia)
-- ----------------------------------------------------------------------------
INSERT INTO Insegnare (IDTutor, IDMateria) VALUES
                                               (26, 1), (26, 2),
                                               (27, 13), (27, 14),
                                               (28, 2), (28, 5),
                                               (29, 13), (29, 15),
                                               (30, 3), (30, 9),
                                               (31, 18), (31, 19),
                                               (32, 5), (32, 6),
                                               (33, 28), (33, 30),
                                               (34, 4), (34, 12),
                                               (35, 22), (35, 23),
                                               (36, 20), (36, 21),
                                               (37, 16), (37, 42),
                                               (38, 9), (38, 3),
                                               (39, 33), (39, 34),
                                               (40, 17), (40, 50),
                                               (41, 31), (41, 32),
                                               (42, 11), (42, 38),
                                               (43, 23), (43, 24),
                                               (44, 36), (44, 37),
                                               (45, 14), (45, 42),
                                               (46, 10), (46, 43),
                                               (47, 25), (47, 26),
                                               (48, 8), (48, 45),
                                               (49, 35), (49, 33),
                                               (50, 7), (50, 40);

-- ----------------------------------------------------------------------------
-- MATERIALE_DIDATTICO (50 file caricati dai Tutor per specifici Richiedenti)
-- ----------------------------------------------------------------------------
INSERT INTO Materiale_Didattico (IDMateriale, Titolo, PercorsoFile, Formato, DataCaricamento, IDTutor, IDRichiedente) VALUES
                                                                                                                          (1, 'Dispensa Puntatori e Memoria Dinamica in C', '/uploads/mat_01.pdf', 'PDF', '2026-10-01 10:15:00', 26, 1),
                                                                                                                          (2, 'Esercizi Svolti Limiti e Derivate', '/uploads/mat_02.pdf', 'PDF', '2026-10-02 11:20:00', 27, 2),
                                                                                                                          (3, 'Pattern Singleton e Factory in Java', '/uploads/mat_03.zip', 'ZIP', '2026-10-03 14:05:00', 28, 3),
                                                                                                                          (4, 'Formulario Serie Numeriche e Integrali', '/uploads/mat_04.pdf', 'PDF', '2026-10-04 09:30:00', 29, 4),
                                                                                                                          (5, 'Guida alla Normalizzazione 1NF 2NF 3NF BCNF', '/uploads/mat_05.pdf', 'PDF', '2026-10-05 16:45:00', 30, 1),
                                                                                                                          (6, 'Problemi Risolti di Cinematica e Dinamica', '/uploads/mat_06.pdf', 'PDF', '2026-10-06 12:10:00', 31, 6),
                                                                                                                          (7, 'Schemi Subnetting IPv4 e Routing Statico', '/uploads/mat_07.docx', 'DOCX', '2026-10-07 17:00:00', 32, 7),
                                                                                                                          (8, 'Riassunto Elasticità della Domanda e Offerta', '/uploads/mat_08.pdf', 'PDF', '2026-10-08 10:40:00', 33, 8),
                                                                                                                          (9, 'Complessità Asintotica e Teorema Master', '/uploads/mat_09.pdf', 'PDF', '2026-10-09 15:25:00', 34, 5),
                                                                                                                          (10, 'Nomenclatura IUPAC e Stechiometria', '/uploads/mat_10.pdf', 'PDF', '2026-10-10 11:50:00', 35, 12),
                                                                                                                          (11, 'Analisi dei Circuiti in Corrente Alternata', '/uploads/mat_11.pdf', 'PDF', '2026-10-11 18:15:00', 36, 19),
                                                                                                                          (12, 'Distribuzioni Notevoli e Test di Ipotesi', '/uploads/mat_12.xlsx', 'XLSX', '2026-10-12 09:00:00', 37, 14),
                                                                                                                          (13, 'Template Progetto Servlet e JSP', '/uploads/mat_13.zip', 'ZIP', '2026-10-13 14:30:00', 38, 15),
                                                                                                                          (14, 'Lista Phrasal Verbs e Idioms Esame C1', '/uploads/mat_14.pdf', 'PDF', '2026-10-14 16:10:00', 39, 16),
                                                                                                                          (15, 'Metodo del Simplesso Passo-Passo', '/uploads/mat_15.pdf', 'PDF', '2026-10-15 10:55:00', 40, 23),
                                                                                                                          (16, 'Mappe Concettuali Obbligazioni e Contratti', '/uploads/mat_16.pdf', 'PDF', '2026-10-16 13:40:00', 41, 22),
                                                                                                                          (17, 'Notebook Jupyter Random Forest e Cross-Validation', '/uploads/mat_17.ipynb', 'IPYNB', '2026-10-17 19:20:00', 42, 13),
                                                                                                                          (18, 'Meccanismi di Reazione SN1 SN2 E1 E2', '/uploads/mat_18.pdf', 'PDF', '2026-10-18 11:05:00', 43, 18),
                                                                                                                          (19, 'Dimensionamento Magazzini e Scorte', '/uploads/mat_19.xlsx', 'XLSX', '2026-10-19 15:50:00', 44, 4),
                                                                                                                          (20, 'Equazioni Differenziali Ordinarie del II Ordine', '/uploads/mat_20.pdf', 'PDF', '2026-10-20 12:35:00', 45, 10),
                                                                                                                          (21, 'Introduzione a RSA e Crittografia Asimmetrica', '/uploads/mat_21.pdf', 'PDF', '2026-10-21 17:45:00', 46, 25),
                                                                                                                          (22, 'Tavole Anatomiche Apparato Locomotore', '/uploads/mat_22.pdf', 'PDF', '2026-10-22 09:15:00', 47, 24),
                                                                                                                          (23, 'Esercizi Pipeline e Hazard in MIPS', '/uploads/mat_23.pdf', 'PDF', '2026-10-23 14:20:00', 48, 20),
                                                                                                                          (24, 'Traduzione Commentata De Bello Gallico', '/uploads/mat_24.docx', 'DOCX', '2026-10-24 16:00:00', 49, 16),
                                                                                                                          (25, 'Guida ai Diagrammi UML: Use Case e Sequence', '/uploads/mat_25.pdf', 'PDF', '2026-10-25 18:30:00', 50, 1),
                                                                                                                          (26, 'Esercizi Ricorsione e Liste Concatenate', '/uploads/mat_26.c', 'C', '2026-10-26 10:00:00', 26, 5),
                                                                                                                          (27, 'Tracce Esame Analisi I Risolte 2025', '/uploads/mat_27.pdf', 'PDF', '2026-10-27 11:45:00', 27, 21),
                                                                                                                          (28, 'Gestione Thread e Semafori POSIX', '/uploads/mat_28.zip', 'ZIP', '2026-10-28 15:10:00', 28, 17),
                                                                                                                          (29, 'Autovalori, Autovettori e Diagonalizzazione', '/uploads/mat_29.pdf', 'PDF', '2026-10-29 09:50:00', 29, 2),
                                                                                                                          (30, 'Query SQL Avanzate con Join e Subquery', '/uploads/mat_30.sql', 'SQL', '2026-10-30 14:15:00', 30, 11),
                                                                                                                          (31, 'Leggi di Maxwell e Campi Elettromagnetici', '/uploads/mat_31.pdf', 'PDF', '2026-10-31 16:40:00', 31, 21),
                                                                                                                          (32, 'Protocolli TCP/UDP e Analisi Pacchetti Wireshark', '/uploads/mat_32.pdf', 'PDF', '2026-11-01 11:25:00', 32, 9),
                                                                                                                          (33, 'Scritture in Partita Doppia e Bilancio', '/uploads/mat_33.xlsx', 'XLSX', '2026-11-02 13:10:00', 33, 8),
                                                                                                                          (34, 'Algoritmi su Grafi: Dijkstra, Kruskal e Prim', '/uploads/mat_34.pdf', 'PDF', '2026-11-03 17:30:00', 34, 15),
                                                                                                                          (35, 'Equilibrio Chimico e Soluzioni Tampone', '/uploads/mat_35.pdf', 'PDF', '2026-11-04 10:20:00', 35, 18),
                                                                                                                          (36, 'Diagrammi di Bode e Stabilità di Nyquist', '/uploads/mat_36.pdf', 'PDF', '2026-11-05 15:00:00', 36, 19),
                                                                                                                          (37, 'Script R per Regressione Lineare Multipla', '/uploads/mat_37.zip', 'ZIP', '2026-11-06 12:45:00', 37, 13),
                                                                                                                          (38, 'Guida Pratica a Flexbox, CSS Grid e Fetch API', '/uploads/mat_38.pdf', 'PDF', '2026-11-07 18:05:00', 38, 3),
                                                                                                                          (39, 'Simulazione Reading e Listening Cambridge', '/uploads/mat_39.pdf', 'PDF', '2026-11-08 09:35:00', 39, 22),
                                                                                                                          (40, 'Problemi di Flusso Massimo e Trasporto', '/uploads/mat_40.pdf', 'PDF', '2026-11-09 14:50:00', 40, 23),
                                                                                                                          (41, 'Fonti del Diritto e Corte Costituzionale', '/uploads/mat_41.docx', 'DOCX', '2026-11-10 11:15:00', 41, 22),
                                                                                                                          (42, 'Reti Neurali Convoluzionali con PyTorch', '/uploads/mat_42.ipynb', 'IPYNB', '2026-11-11 19:00:00', 42, 13),
                                                                                                                          (43, 'Ciclo di Krebs e Fosforilazione Ossidativa', '/uploads/mat_43.pdf', 'PDF', '2026-11-12 10:30:00', 43, 12),
                                                                                                                          (44, 'Analisi ABC e Gestione Lean Production', '/uploads/mat_44.pdf', 'PDF', '2026-11-13 16:20:00', 44, 4),
                                                                                                                          (45, 'Metodi Numerici per Zeri di Funzione', '/uploads/mat_45.pdf', 'PDF', '2026-11-14 13:55:00', 45, 10),
                                                                                                                          (46, 'Analisi Vulnerabilità OWASP Top 10', '/uploads/mat_46.pdf', 'PDF', '2026-11-15 17:10:00', 46, 25),
                                                                                                                          (47, 'Istologia dei Tessuti Epiteliali e Connettivi', '/uploads/mat_47.pdf', 'PDF', '2026-11-16 09:40:00', 47, 24),
                                                                                                                          (48, 'Algebra Booleana e Sintesi Reti Sequenziali', '/uploads/mat_48.pdf', 'PDF', '2026-11-17 15:35:00', 48, 20),
                                                                                                                          (49, 'Metrica Latina: Esametro e Distico Elegiaco', '/uploads/mat_49.pdf', 'PDF', '2026-11-18 12:00:00', 49, 16),
                                                                                                                          (50, 'Template Documento RAD e SDD IEEE 830', '/uploads/mat_50.docx', 'DOCX', '2026-11-19 18:45:00', 50, 1);

-- ----------------------------------------------------------------------------
-- SLOT_DISPONIBILITA (50 slot definiti dai Tutor: 2 slot per ciascun Tutor)
-- ----------------------------------------------------------------------------
INSERT INTO Slot_Disponibilita (IDSlot, Data, OraInizio, OraFine, StatoSlot, IDTutor) VALUES
                                                                                          (1, '2026-11-02', '09:00:00', '10:00:00', 'Occupato', 26),
                                                                                          (2, '2026-11-02', '10:00:00', '11:00:00', 'Occupato', 27),
                                                                                          (3, '2026-11-02', '11:00:00', '12:00:00', 'Occupato', 28),
                                                                                          (4, '2026-11-02', '14:00:00', '15:00:00', 'Occupato', 29),
                                                                                          (5, '2026-11-02', '15:00:00', '16:00:00', 'Occupato', 30),
                                                                                          (6, '2026-11-03', '09:00:00', '10:00:00', 'Occupato', 31),
                                                                                          (7, '2026-11-03', '10:00:00', '11:00:00', 'Occupato', 32),
                                                                                          (8, '2026-11-03', '11:00:00', '12:00:00', 'Occupato', 33),
                                                                                          (9, '2026-11-03', '14:00:00', '15:00:00', 'Occupato', 34),
                                                                                          (10, '2026-11-03', '15:00:00', '16:00:00', 'Occupato', 35),
                                                                                          (11, '2026-11-04', '09:00:00', '10:00:00', 'Occupato', 36),
                                                                                          (12, '2026-11-04', '10:00:00', '11:00:00', 'Occupato', 37),
                                                                                          (13, '2026-11-04', '11:00:00', '12:00:00', 'Occupato', 38),
                                                                                          (14, '2026-11-04', '14:00:00', '15:00:00', 'Occupato', 39),
                                                                                          (15, '2026-11-04', '15:00:00', '16:00:00', 'Occupato', 40),
                                                                                          (16, '2026-11-05', '09:00:00', '10:00:00', 'Occupato', 41),
                                                                                          (17, '2026-11-05', '10:00:00', '11:00:00', 'Occupato', 42),
                                                                                          (18, '2026-11-05', '11:00:00', '12:00:00', 'Occupato', 43),
                                                                                          (19, '2026-11-05', '14:00:00', '15:00:00', 'Occupato', 44),
                                                                                          (20, '2026-11-05', '15:00:00', '16:00:00', 'Occupato', 45),
                                                                                          (21, '2026-11-06', '09:00:00', '10:00:00', 'Occupato', 46),
                                                                                          (22, '2026-11-06', '10:00:00', '11:00:00', 'Occupato', 47),
                                                                                          (23, '2026-11-06', '11:00:00', '12:00:00', 'Occupato', 48),
                                                                                          (24, '2026-11-06', '14:00:00', '15:00:00', 'Occupato', 49),
                                                                                          (25, '2026-11-06', '15:00:00', '16:00:00', 'Occupato', 50),
                                                                                          (26, '2026-11-09', '16:00:00', '17:00:00', 'Occupato', 26),
                                                                                          (27, '2026-11-09', '17:00:00', '18:00:00', 'Occupato', 27),
                                                                                          (28, '2026-11-10', '16:00:00', '17:00:00', 'Occupato', 28),
                                                                                          (29, '2026-11-10', '17:00:00', '18:00:00', 'Occupato', 29),
                                                                                          (30, '2026-11-11', '16:00:00', '17:00:00', 'Occupato', 30),
                                                                                          (31, '2026-11-11', '17:00:00', '18:00:00', 'Occupato', 31),
                                                                                          (32, '2026-11-12', '16:00:00', '17:00:00', 'Occupato', 32),
                                                                                          (33, '2026-11-12', '17:00:00', '18:00:00', 'Occupato', 33),
                                                                                          (34, '2026-11-13', '16:00:00', '17:00:00', 'Occupato', 34),
                                                                                          (35, '2026-11-13', '17:00:00', '18:00:00', 'Occupato', 35),
                                                                                          (36, '2026-11-16', '16:00:00', '17:00:00', 'Occupato', 36),
                                                                                          (37, '2026-11-16', '17:00:00', '18:00:00', 'Occupato', 37),
                                                                                          (38, '2026-11-17', '16:00:00', '17:00:00', 'Occupato', 38),
                                                                                          (39, '2026-11-17', '17:00:00', '18:00:00', 'Occupato', 39),
                                                                                          (40, '2026-11-18', '16:00:00', '17:00:00', 'Occupato', 40),
                                                                                          (41, '2026-11-18', '17:00:00', '18:00:00', 'Occupato', 41),
                                                                                          (42, '2026-11-19', '16:00:00', '17:00:00', 'Occupato', 42),
                                                                                          (43, '2026-11-19', '17:00:00', '18:00:00', 'Occupato', 43),
                                                                                          (44, '2026-11-20', '16:00:00', '17:00:00', 'Occupato', 44),
                                                                                          (45, '2026-11-20', '17:00:00', '18:00:00', 'Occupato', 45),
                                                                                          (46, '2026-11-23', '16:00:00', '17:00:00', 'Occupato', 46),
                                                                                          (47, '2026-11-23', '17:00:00', '18:00:00', 'Occupato', 47),
                                                                                          (48, '2026-11-24', '16:00:00', '17:00:00', 'Occupato', 48),
                                                                                          (49, '2026-11-24', '17:00:00', '18:00:00', 'Occupato', 49),
                                                                                          (50, '2026-11-25', '16:00:00', '17:00:00', 'Occupato', 50);

-- ----------------------------------------------------------------------------
-- PRENOTAZIONE (50 prenotazioni: 1:1 con gli Slot 1..50, coerenti con Materie e Tutor)
-- ----------------------------------------------------------------------------
INSERT INTO Prenotazione (IDPrenotazione, DataPrenotazione, ModalitaScelta, Tariffa, Stato, IDRichiedente, IDSlot, IDMateria) VALUES
                                                                                                                                  (1, '2026-10-28 10:00:00', 'In Presenza', 18.00, 'Completata', 1, 1, 1),
                                                                                                                                  (2, '2026-10-28 11:30:00', 'Online', 20.00, 'Completata', 2, 2, 13),
                                                                                                                                  (3, '2026-10-28 15:00:00', 'In Presenza', 22.00, 'Completata', 3, 3, 2),
                                                                                                                                  (4, '2026-10-29 09:20:00', 'In Presenza', 17.50, 'Completata', 4, 4, 15),
                                                                                                                                  (5, '2026-10-29 12:10:00', 'Online', 19.00, 'Completata', 1, 5, 3),
                                                                                                                                  (6, '2026-10-29 16:40:00', 'Online', 16.00, 'Completata', 6, 6, 18),
                                                                                                                                  (7, '2026-10-30 10:15:00', 'Online', 25.00, 'Completata', 7, 7, 6),
                                                                                                                                  (8, '2026-10-30 14:50:00', 'In Presenza', 15.00, 'Completata', 8, 8, 28),
                                                                                                                                  (9, '2026-10-30 18:00:00', 'Online', 20.00, 'Completata', 5, 9, 4),
                                                                                                                                  (10, '2026-10-31 09:45:00', 'In Presenza', 18.50, 'Completata', 12, 10, 22),
                                                                                                                                  (11, '2026-10-31 11:20:00', 'Online', 21.00, 'Completata', 19, 11, 20),
                                                                                                                                  (12, '2026-10-31 15:30:00', 'Online', 19.50, 'Completata', 14, 12, 16),
                                                                                                                                  (13, '2026-11-01 10:05:00', 'In Presenza', 18.00, 'Completata', 15, 13, 9),
                                                                                                                                  (14, '2026-11-01 12:40:00', 'Online', 15.00, 'Completata', 16, 14, 34),
                                                                                                                                  (15, '2026-11-01 17:15:00', 'In Presenza', 20.00, 'Completata', 23, 15, 17),
                                                                                                                                  (16, '2026-11-02 09:30:00', 'In Presenza', 16.50, 'Completata', 22, 16, 31),
                                                                                                                                  (17, '2026-11-02 13:20:00', 'Online', 24.00, 'Completata', 13, 17, 11),
                                                                                                                                  (18, '2026-11-02 16:50:00', 'In Presenza', 18.00, 'Completata', 18, 18, 23),
                                                                                                                                  (19, '2026-11-03 10:10:00', 'Online', 19.00, 'Completata', 4, 19, 36),
                                                                                                                                  (20, '2026-11-03 14:25:00', 'Online', 17.00, 'Completata', 10, 20, 14),
                                                                                                                                  (21, '2026-11-03 18:40:00', 'Online', 23.00, 'Completata', 25, 21, 10),
                                                                                                                                  (22, '2026-11-04 09:55:00', 'In Presenza', 18.50, 'Completata', 24, 22, 26),
                                                                                                                                  (23, '2026-11-04 13:15:00', 'In Presenza', 17.50, 'Completata', 20, 23, 8),
                                                                                                                                  (24, '2026-11-04 17:05:00', 'Online', 14.00, 'Completata', 16, 24, 35),
                                                                                                                                  (25, '2026-11-05 11:45:00', 'In Presenza', 21.00, 'Completata', 1, 25, 7),
                                                                                                                                  (26, '2026-11-05 15:20:00', 'Online', 18.00, 'Completata', 5, 26, 2),
                                                                                                                                  (27, '2026-11-06 09:10:00', 'Online', 20.00, 'Completata', 21, 27, 14),
                                                                                                                                  (28, '2026-11-06 14:30:00', 'Online', 22.00, 'Completata', 17, 28, 5),
                                                                                                                                  (29, '2026-11-07 10:40:00', 'In Presenza', 17.50, 'Completata', 2, 29, 13),
                                                                                                                                  (30, '2026-11-07 16:15:00', 'In Presenza', 19.00, 'Completata', 11, 30, 3),
                                                                                                                                  (31, '2026-11-08 11:00:00', 'Online', 16.00, 'Completata', 21, 31, 19),
                                                                                                                                  (32, '2026-11-08 15:45:00', 'Online', 25.00, 'Completata', 9, 32, 5),
                                                                                                                                  (33, '2026-11-09 09:35:00', 'Online', 15.00, 'Completata', 8, 33, 30),
                                                                                                                                  (34, '2026-11-09 14:10:00', 'In Presenza', 20.00, 'Completata', 15, 34, 12),
                                                                                                                                  (35, '2026-11-10 10:25:00', 'In Presenza', 18.50, 'Completata', 18, 35, 22),
                                                                                                                                  (36, '2026-11-10 16:50:00', 'Online', 21.00, 'Completata', 19, 36, 21),
                                                                                                                                  (37, '2026-11-11 11:30:00', 'Online', 19.50, 'Completata', 13, 37, 42),
                                                                                                                                  (38, '2026-11-12 09:15:00', 'Online', 18.00, 'Completata', 3, 38, 9),
                                                                                                                                  (39, '2026-11-12 14:40:00', 'Online', 15.00, 'Completata', 22, 39, 33),
                                                                                                                                  (40, '2026-11-13 10:50:00', 'In Presenza', 20.00, 'Completata', 23, 40, 50),
                                                                                                                                  (41, '2026-11-13 17:20:00', 'Online', 16.50, 'Completata', 22, 41, 32),
                                                                                                                                  (42, '2026-11-14 12:05:00', 'Online', 24.00, 'Completata', 13, 42, 38),
                                                                                                                                  (43, '2026-11-15 09:45:00', 'In Presenza', 18.00, 'Completata', 12, 43, 24),
                                                                                                                                  (44, '2026-11-15 15:10:00', 'In Presenza', 19.00, 'Completata', 4, 44, 37),
                                                                                                                                  (45, '2026-11-16 11:25:00', 'Online', 17.00, 'Completata', 10, 45, 42),
                                                                                                                                  (46, '2026-11-17 14:00:00', 'Online', 23.00, 'Completata', 25, 46, 43),
                                                                                                                                  (47, '2026-11-18 10:30:00', 'In Presenza', 18.50, 'Completata', 24, 47, 25),
                                                                                                                                  (48, '2026-11-18 16:45:00', 'Online', 17.50, 'Completata', 20, 48, 45),
                                                                                                                                  (49, '2026-11-19 12:15:00', 'Online', 14.00, 'Completata', 16, 49, 33),
                                                                                                                                  (50, '2026-11-20 09:50:00', 'In Presenza', 21.00, 'Completata', 1, 50, 40);

-- ----------------------------------------------------------------------------
-- RECENSIONE (50 recensioni: 1:1 con le Prenotazioni completate 1..50)
-- ----------------------------------------------------------------------------
INSERT INTO Recensione (IDRecensione, Voto, Commento, Data, IDPrenotazione) VALUES
                                                                                (1, 5, 'Spiegazione chiarissima sui puntatori in C, finalmente ho capito tutto!', '2026-11-02', 1),
                                                                                (2, 5, 'Molto paziente e preparata, mi ha aiutato a sbloccarmi sui limiti.', '2026-11-02', 2),
                                                                                (3, 5, 'Ottimo metodo pratico per Java, consigliatissimo.', '2026-11-02', 3),
                                                                                (4, 4, 'Buona lezione di algebra lineare, schemi molto utili.', '2026-11-02', 4),
                                                                                (5, 5, 'Grazie a lui ho progettato lo schema ER e relazionale senza errori.', '2026-11-02', 5),
                                                                                (6, 5, 'Chiara e precisa negli esercizi di meccanica.', '2026-11-03', 6),
                                                                                (7, 5, 'Esperto vero di reti, subnetting spiegato in 20 minuti.', '2026-11-03', 7),
                                                                                (8, 4, 'Disponibile e gentile, ottimi appunti di microeconomia.', '2026-11-03', 8),
                                                                                (9, 5, 'Top per algoritmi e analisi della complessità!', '2026-11-03', 9),
                                                                                (10, 5, 'Ha reso semplice la stechiometria, super consigliata.', '2026-11-03', 10),
                                                                                (11, 5, 'Preparatissimo sui circuiti in regime sinusoidale.', '2026-11-04', 11),
                                                                                (12, 5, 'Fantastica per statistica, esercizi mirati all''esame.', '2026-11-04', 12),
                                                                                (13, 5, 'Mi ha salvato il progetto web con Servlet e JSP.', '2026-11-04', 13),
                                                                                (14, 5, 'Pronuncia perfetta e ottimi consigli per il livello C1.', '2026-11-04', 14),
                                                                                (15, 4, 'Spiegazione molto dettagliata dell''algoritmo del simplesso.', '2026-11-04', 15),
                                                                                (16, 5, 'Chiarezza espositiva eccellente in diritto privato.', '2026-11-05', 16),
                                                                                (17, 5, 'Un guru del Machine Learning, lezione spettacolare.', '2026-11-05', 17),
                                                                                (18, 5, 'Reazioni di chimica organica spiegate con grande semplicità.', '2026-11-05', 18),
                                                                                (19, 4, 'Molto bravo negli esercizi pratici di impianti.', '2026-11-05', 19),
                                                                                (20, 5, 'Equazioni differenziali finalmente comprese al 100%.', '2026-11-05', 20),
                                                                                (21, 5, 'Lezione super interessante su RSA e sicurezza.', '2026-11-06', 21),
                                                                                (22, 5, 'Metodo di memorizzazione per anatomia davvero efficace.', '2026-11-06', 22),
                                                                                (23, 5, 'Ottimo supporto per Assembly MIPS e pipeline.', '2026-11-06', 23),
                                                                                (24, 4, 'Molto disponibile e precisa nelle traduzioni dal latino.', '2026-11-06', 24),
                                                                                (25, 5, 'Ci ha aiutato tantissimo con i diagrammi UML del progetto.', '2026-11-06', 25),
                                                                                (26, 5, 'Seconda lezione con Riccardo, sempre impeccabile.', '2026-11-09', 26),
                                                                                (27, 5, 'Integrali doppi spiegati benissimo.', '2026-11-09', 27),
                                                                                (28, 5, 'Semafori e deadlock in C chiariti definitivamente.', '2026-11-10', 28),
                                                                                (29, 5, 'Ottimo ripasso pre-esame di Analisi I.', '2026-11-10', 29),
                                                                                (30, 5, 'Query SQL complesse risolte insieme passo dopo passo.', '2026-11-11', 30),
                                                                                (31, 4, 'Buona spiegazione sul campo magnetico.', '2026-11-11', 31),
                                                                                (32, 5, 'Competenza altissima sui sistemi Linux e socket.', '2026-11-12', 32),
                                                                                (33, 5, 'Partita doppia diventata facilissima grazie a lei.', '2026-11-12', 33),
                                                                                (34, 5, 'Dimostrazioni di matematica discreta molto chiare.', '2026-11-13', 34),
                                                                                (35, 5, 'Sempre gentile e super preparata in chimica.', '2026-11-13', 35),
                                                                                (36, 5, 'Diagrammi di Bode spiegati in modo intuitivo.', '2026-11-16', 36),
                                                                                (37, 5, 'Ottimo aiuto con il codice R per l''esame.', '2026-11-16', 37),
                                                                                (38, 5, 'CSS Grid e JavaScript asincrono spiegati perfettamente.', '2026-11-17', 38),
                                                                                (39, 5, 'Conversazione fluida e correzioni utilissime.', '2026-11-17', 39),
                                                                                (40, 5, 'Esercizi su grafi e flussi svolti con precisione.', '2026-11-18', 40),
                                                                                (41, 4, 'Buon ripasso di diritto costituzionale.', '2026-11-18', 41),
                                                                                (42, 5, 'Spiegazione impeccabile sulle CNN in PyTorch.', '2026-11-19', 42),
                                                                                (43, 5, 'Ciclo di Krebs schematizzato benissimo.', '2026-11-19', 43),
                                                                                (44, 5, 'Molto pratico e chiaro sugli esercizi di logistica.', '2026-11-20', 44),
                                                                                (45, 5, 'Ottimo supporto per calcolo numerico.', '2026-11-20', 45),
                                                                                (46, 5, 'Esempi pratici su SQL Injection e XSS molto chiari.', '2026-11-23', 46),
                                                                                (47, 5, 'Preparazione eccellente in biologia molecolare.', '2026-11-23', 47),
                                                                                (48, 5, 'Reti sequenziali e flip-flop finalmente chiari.', '2026-11-24', 48),
                                                                                (49, 5, 'Ottimo ripasso grammaticale di inglese.', '2026-11-24', 49),
                                                                                (50, 5, 'Perfetto per la progettazione architetturale del software.', '2026-11-25', 50);