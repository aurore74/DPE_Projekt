# DPE-Projekt
Projekt im Rahmen der Vorlesung Digital Process Engineering

## Thema: Gebrauchtwagenkauf

Diese prozessgesteuerte Anwendung beschäftigt sich mit dem Thema Gebrauchtwagenkauf.
Alles nötige wird durch ein `docker-compose up` im root Verzeichnis gestartet.
Es werden mehrere verschiedene Services gestartet. Einerseits cibseven, welcher die
Process engine hostet. Dann zwei Datenbanken services, welche Geschäftslogik-basierte
Objekte speichern.
Ein activemq service, der als broker für asynchrone Nachrichten fungiert. Außerdem gibt
es die verschiedenen services für die Quarkus-und Camel-basierten Anwendungen.

Die .bpmn files müssen anschließend über camunda in die process engine deployed werden, indem man dort
`http://localhost:9090/engine-rest` im REST Endpoint eingibt. Im Camunda Cockpit soll nun der Hauptprozess
"Autokauf.bpmn" einmal gestartet werden

Durch Postman, oder eine beliebige ähnliche Anwendung kann der Prozess nun angestoßen werden.
Dabei muss ein POST-request an die `url` gesendet werden. Im body der Nachricht muss ein JSON-Object
übergeben werden:

````json
{
"messageName": "Modellvorschlagnachricht",
"businessKey": "<BusinessKey>",
"processVariables": {
  "customerName": {
    "value": "Herbert",
    "type": "string"
  },
  "carType": {
    "value": "BMW_M5_Competition",
    "type": "string"
}}}
````

`<BusinessKey>` muss hier mit dem Business Key des gestarteten Prozesses ausgetauscht werden.

Anschließend läuft der Prozess und man kann als Anwender in gewohnter Weise damit interagieren.



### Sub-Prozesse

#### Probefahrt organisiern (Author: Ursule)
#### Terminvereinbarung (Author: Ursule)
#### Angebote einholen (Author: Niklas)
#### Finanzierung&Vertrag abschließen (Author: Niklas)
#### Fahrzeug bereitstellen (Author: Lorenz)
