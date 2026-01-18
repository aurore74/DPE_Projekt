## Probefahrt organisieren – DPE Projekt

### Architektur
- BPMN Prozesse mit Camunda
- Kommunikation über Message Events
- Asynchrone Verarbeitung mit ActiveMQ

### Prozesse
- Probefahrt organisieren (Hauptprozess)
- Terminvereinbarung (Call Activity)

### Technische Komponenten
- Camunda BPM Engine
- ActiveMQ
- Java / Quarkus Backend

### Ablauf
1. Eingang einer Probefahrt-Anfrage
2. Prüfung der Fahrzeugverfügbarkeit
3. Terminvereinbarung oder Alternativprüfung
4. Abschluss der Probefahrt

# Probefahrt – Prozessanwendung (BPMN / Camunda + Quarkus + Camel + ActiveMQ + MySQL)

## 1. Ziel der Anwendung
Diese Projektarbeit implementiert eine prozessgesteuerte Anwendung rund um eine **Probefahrt-Anfrage**.

Die Lösung erfüllt die zentralen Anforderungen:
- **BPMN-Prozess(e)** in CIB seven / Camunda
- **Asynchrones Messaging** über **JMS (ActiveMQ Classic)**
- **Integration mit Apache Camel**
- **Content-Based Routing (CBR)** (Routing je nach Inhalt)
- **Datentransformation XML ⇄ JSON**
- **Persistenz** in **MySQL** und im **Dateisystem (Outbox)**
- **REST-Schnittstellen** zum Testen (Thunder Client)

---

## 2. Architektur (Kurzüberblick)

### Systeme / Komponenten
- **CIB seven / Camunda Engine (8080)**  
  BPMN-Prozess läuft und wartet an Message Events / External Tasks.
- **Quarkus Service (8088)**  
  Enthält:
  - REST Endpunkte (BackendResource)
  - External Task Worker (fetchAndLock / complete)
  - Camel Routen (JMS lesen/schreiben, CBR, Transformation, Persistenz)
- **ActiveMQ Classic (61616 / 8161)**  
  JMS Queues für asynchronen Nachrichtenaustausch.
- **MySQL (3306)**  
  Persistenz für Events (z.B. `termin_events`).
- **Dateisystem Outbox**  
  Dateien (XML/JSON) als „Zielsystem“ für Routing.

---

## 3. Voraussetzungen
Installiert / gestartet sein müssen:

- Java **17**
- Maven oder Gradle (je nach Projekt)
- **CIB seven / Camunda** auf `http://localhost:8080`
- **ActiveMQ Classic**
  - Broker: `tcp://localhost:61616`
  - Webconsole: `http://localhost:8161`
- **MySQL** (Schema `probefahrt`)

---

## 4. Konfiguration (application.properties)

Wichtig: Die Anwendung nutzt zentrale Config-Keys.

Beispiele:
- `probefahrt.queue.terminanfrage=activemq:queue:terminanfrage.queue`
- `probefahrt.outbox.dir=outbox`
- `camunda.base-url=http://localhost:8080/engine-rest`
- `probefahrt.worker.camunda.externalTaskUrl=http://localhost:8080/engine-rest/external-task`

---

## 5. Start der Anwendung

### 5.1 ActiveMQ starten
- Broker starten
- Optional: Web Console öffnen: `http://localhost:8161`  
  Login: `admin / admin`

### 5.2 MySQL vorbereiten
Schema anlegen:
```sql
CREATE DATABASE probefahrt;


Tabelle (Beispiel):

CREATE TABLE IF NOT EXISTS termin_events (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  request_id VARCHAR(50),
  event_type VARCHAR(50),
  vehicle VARCHAR(50),
  payload_xml TEXT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


Endpoint
POST http://localhost:8088/backend/start/{requestId}
POST http://localhost:8088/backend/start/R200
Content-Type: application/json
{
  "fahrzeugVerfuegbar": true,
  "alternativeGefunden": false
}

2. External Task – Anfrage validieren

Valide si un véhicule est disponible.

Endpoint
POST http://localhost:8088/worker/anfrage-validieren?available=true
xternal Task – Terminanfrage senden

Endpoint
POST http://localhost:8088/worker/terminanfrage-senden

External Task – Terminvorschlag senden
Endpoint
POST http://localhost:8088/worker/terminvorschlag-senden/R200

External Task – Terminbestätigung senden
Endpoint
POST http://localhost:8088/worker/terminbestaetigung-senden

External Task – Feedback anfordern
Endpoint
POST http://localhost:8088/worker/feedback-anfordern/R200

8.1 Alternative Fahrzeuge prüfen
POST http://localhost:8088/worker/alternative-fahrzeuge-pruefen?alternative=false


8.2 Absage senden
POST http://localhost:8088/worker/absage-senden




