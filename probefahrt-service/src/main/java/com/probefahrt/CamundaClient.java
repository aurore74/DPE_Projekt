package com.probefahrt;

import jakarta.enterprise.context.ApplicationScoped;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@ApplicationScoped
public class CamundaClient {

  private final HttpClient http = HttpClient.newHttpClient();

  // Passe ton URL Camunda en dur au début, on externalisera après
  private static final String ENGINE_REST = "http://localhost:8080/engine-rest";
  private static final String MESSAGE_NAME = "Probefahrt-Anfrage";

  public String startByMessage(String requestId, Boolean fahrzeugVerfuegbar, Boolean alternativeGefunden) {

    // Wichtige Prozessvariablen setzen, damit die Gateways funktionieren
    String json =
        "{"
            + "\"messageName\":\"" + MESSAGE_NAME + "\","
            + "\"processVariables\":{"
            + "\"requestId\":{ \"value\":\"" + escape(requestId) + "\", \"type\":\"String\" },"
            + "\"fahrzeugVerfuegbar\":{ \"value\":" + (fahrzeugVerfuegbar == null ? "null" : fahrzeugVerfuegbar) + ", \"type\":\"Boolean\" },"
            + "\"alternativeGefunden\":{ \"value\":" + (alternativeGefunden == null ? "null" : alternativeGefunden) + ", \"type\":\"Boolean\" }"
            + "}"
            + "}";

    try {
      HttpRequest req =
          HttpRequest.newBuilder()
              .uri(URI.create(ENGINE_REST + "/message"))
              .header("Content-Type", "application/json")
              .POST(HttpRequest.BodyPublishers.ofString(json))
              .build();

      HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());

      // Camunda liefert bei Erfolg oft 204 No Content
      if (res.statusCode() == 204 || res.statusCode() == 200) {
        return "OK: Nachricht an Camunda gesendet (" + res.statusCode() + ")";
      }
      return "FEHLER: Camunda Status " + res.statusCode() + " -> " + res.body();

    } catch (Exception e) {
      return "FEHLER: Exception beim Camunda-Aufruf -> " + e.getMessage();
    }
  }

  private static String escape(String s) {
    if (s == null) return "";
    return s.replace("\\", "\\\\").replace("\"", "\\\"");
  }
}
