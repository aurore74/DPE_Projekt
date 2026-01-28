package com.probefahrt.auto;

import io.quarkus.scheduler.Scheduled;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.client.*;
import jakarta.ws.rs.core.MediaType;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.*;

@ApplicationScoped
public class ProbefahrtAutoRunner {

  @ConfigProperty(name = "probefahrt.auto.enabled", defaultValue = "false")
  boolean enabled;

  /**
   * Si true: le runner envoie aussi les messages Camunda (Terminvorschlag, Terminbestaetigt...)
   * Si false: tu gardes Postman pour les messages -> plus sûr pour la démo/prof.
   */
  @ConfigProperty(name = "probefahrt.auto.correlate", defaultValue = "false")
  boolean correlateEnabled;

  @ConfigProperty(name = "probefahrt.worker.camunda.externalTaskUrl")
  String externalTaskUrl; // http://localhost:8080/engine-rest/external-task

  @ConfigProperty(name = "probefahrt.worker.id")
  String workerId;

  @ConfigProperty(name = "probefahrt.worker.lockDurationMs", defaultValue = "20000")
  long lockDurationMs;

  @ConfigProperty(name = "probefahrt.worker.maxTasks", defaultValue = "10")
  int maxTasks;

  // ✅ On utilise tes clés EXISTANTES (worker.topic.*)
  @ConfigProperty(name = "probefahrt.worker.topic.anfrageValidieren")
  String tAnfrageValidieren;

  @ConfigProperty(name = "probefahrt.worker.topic.alternativePruefen")
  String tAlternativePruefen;

  @ConfigProperty(name = "probefahrt.worker.topic.absage")
  String tAbsage;

  @ConfigProperty(name = "probefahrt.worker.topic.terminanfrage")
  String tTerminanfrageSenden;

  @ConfigProperty(name = "probefahrt.worker.topic.terminvorschlag")
  String tTerminvorschlagSenden;

  @ConfigProperty(name = "probefahrt.worker.topic.terminbestaetigung")
  String tTermbestaetigungSenden;

  @ConfigProperty(name = "probefahrt.worker.topic.terminabsage")
  String tTerminabsageSenden;

  @ConfigProperty(name = "probefahrt.worker.topic.feedback")
  String tFeedbackAnfordern;

  private final Client client = ClientBuilder.newClient();

  @PreDestroy
  void close() {
    client.close();
  }

  @Scheduled(every = "{probefahrt.auto.every:2s}")
  void tick() {
    if (!enabled) return;

    List<String> topics = List.of(
        tAnfrageValidieren,
        tAlternativePruefen,
        tAbsage,
        tTerminanfrageSenden,
        tTerminvorschlagSenden,
        tTermbestaetigungSenden,
        tTerminabsageSenden,
        tFeedbackAnfordern
    );

    Map<String, Object>[] tasks = fetchAndLock(topics);
    if (tasks == null || tasks.length == 0) return;

    for (Map<String, Object> task : tasks) {
      try {
        handleTask(task);
      } catch (Exception e) {
        System.out.println("[AUTO] ERROR handling task: " + e.getMessage());
      }
    }
  }

  private Map<String, Object>[] fetchAndLock(List<String> topicNames) {
    StringBuilder topicsJson = new StringBuilder();
    topicsJson.append("\"topics\": [");
    for (int i = 0; i < topicNames.size(); i++) {
      String t = topicNames.get(i);
      topicsJson.append("{\"topicName\":\"")
          .append(t)
          .append("\",\"lockDuration\":")
          .append(lockDurationMs)
          .append("}");
      if (i < topicNames.size() - 1) topicsJson.append(",");
    }
    topicsJson.append("]");

    String body = "{"
        + "\"workerId\":\"" + workerId + "\","
        + "\"maxTasks\":" + maxTasks + ","
        + "\"usePriority\":true,"
        + topicsJson
        + "}";

    return client
        .target(externalTaskUrl + "/fetchAndLock")
        .request(MediaType.APPLICATION_JSON)
        .post(Entity.json(body), Map[].class);
  }

  @SuppressWarnings("unchecked")
  private void handleTask(Map<String, Object> task) {
    String taskId = String.valueOf(task.get("id"));
    String topic = String.valueOf(task.get("topicName"));
    String businessKey = task.get("businessKey") == null ? null : String.valueOf(task.get("businessKey"));

    Map<String, Object> vars = (Map<String, Object>) task.get("variables");

    Boolean fahrzeugVerfuegbar = readBool(vars, "fahrzeugVerfuegbar");
    Boolean alternativeGefunden = readBool(vars, "alternativeGefunden");

    System.out.println("[AUTO] task=" + taskId + " topic=" + topic + " bk=" + businessKey
        + " fahrzeug=" + fahrzeugVerfuegbar + " alt=" + alternativeGefunden);

    // 1) anfrage-validieren
    if (topic.equals(tAnfrageValidieren)) {
      // ✅ Ne pas écraser : on respecte la valeur déjà mise au start si elle existe.
      boolean value = (fahrzeugVerfuegbar != null) ? fahrzeugVerfuegbar : true;

      complete(taskId, Map.of("fahrzeugVerfuegbar", boolVar(value)));
      return;
    }

    // 2) alternative-fahrzeuge-pruefen
    if (topic.equals(tAlternativePruefen)) {
      boolean value = (alternativeGefunden != null) ? alternativeGefunden : false;

      complete(taskId, Map.of("alternativeGefunden", boolVar(value)));
      return;
    }

    // 3) absage-senden
    if (topic.equals(tAbsage)) {
      complete(taskId, null);
      return;
    }

    // 4) terminanfrage-senden
    if (topic.equals(tTerminanfrageSenden)) {
      complete(taskId, null);

      if (correlateEnabled && businessKey != null) {
        correlateCamundaMessage("Terminvorschlag", businessKey);
      }
      return;
    }

    // 5) terminvorschlag-senden
    if (topic.equals(tTerminvorschlagSenden)) {
      complete(taskId, null);

      if (correlateEnabled && businessKey != null) {
        correlateCamundaMessage("Terminbestaetigt", businessKey);
      }
      return;
    }

    // 6) terminbestaetigung-senden
    if (topic.equals(tTermbestaetigungSenden)) {
      complete(taskId, null);

      if (correlateEnabled && businessKey != null) {
        correlateCamundaMessage("Probefahrtabgeschlossen", businessKey);
      }
      return;
    }

    // 7) terminabsage-senden
    if (topic.equals(tTerminabsageSenden)) {
      complete(taskId, null);

      if (correlateEnabled && businessKey != null) {
        correlateCamundaMessage("Terminabgesagt", businessKey);
      }
      return;
    }

    // 8) feedback-anfordern
    if (topic.equals(tFeedbackAnfordern)) {
      complete(taskId, null);

      if (correlateEnabled && businessKey != null) {
        correlateCamundaMessage("Feedback", businessKey);
      }
      return;
    }

    // fallback
    complete(taskId, null);
  }

  private void complete(String taskId, Map<String, Object> variables) {
    String payload;
    if (variables == null) {
      payload = "{ \"workerId\": \"" + workerId + "\" }";
    } else {
      payload = "{"
          + "\"workerId\":\"" + workerId + "\","
          + "\"variables\":" + toJson(variables)
          + "}";
    }

    client.target(externalTaskUrl + "/" + taskId + "/complete")
        .request(MediaType.APPLICATION_JSON)
        .post(Entity.json(payload));
  }

  private void correlateCamundaMessage(String messageName, String businessKey) {
    String url = externalTaskUrl.replace("/external-task", "") + "/message";

    String payload = "{"
        + "\"messageName\":\"" + messageName + "\","
        + "\"businessKey\":\"" + businessKey + "\""
        + "}";

    client.target(url)
        .request(MediaType.APPLICATION_JSON)
        .post(Entity.json(payload));
  }

  private static Boolean readBool(Map<String, Object> vars, String name) {
    if (vars == null) return null;
    Object obj = vars.get(name);
    if (!(obj instanceof Map)) return null;
    Object value = ((Map<?, ?>) obj).get("value");
    if (value instanceof Boolean) return (Boolean) value;
    if (value instanceof String) return Boolean.parseBoolean((String) value);
    return null;
  }

  private static Map<String, Object> boolVar(boolean v) {
    return Map.of("value", v, "type", "Boolean");
  }

  private static String toJson(Object o) {
    if (o == null) return "null";
    if (o instanceof String s) return "\"" + s.replace("\"", "\\\"") + "\"";
    if (o instanceof Boolean b) return b ? "true" : "false";
    if (o instanceof Number n) return n.toString();
    if (o instanceof Map<?, ?> m) {
      StringBuilder sb = new StringBuilder("{");
      boolean first = true;
      for (var e : m.entrySet()) {
        if (!first) sb.append(",");
        first = false;
        sb.append(toJson(String.valueOf(e.getKey()))).append(":").append(toJson(e.getValue()));
      }
      sb.append("}");
      return sb.toString();
    }
    if (o instanceof Collection<?> c) {
      StringBuilder sb = new StringBuilder("[");
      boolean first = true;
      for (Object x : c) {
        if (!first) sb.append(",");
        first = false;
        sb.append(toJson(x));
      }
      sb.append("]");
      return sb.toString();
    }
    return toJson(String.valueOf(o));
  }
}