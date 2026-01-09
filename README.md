# DPE-Projekt
Projekt im Rahmen der Vorlesung Digital Process Engineering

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
