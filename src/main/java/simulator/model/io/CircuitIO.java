package simulator.model.io;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Saves/loads circuit as JSON without any external library.
 * Hand-written JSON serialiser/parser – no Gson dependency required.
 */
public class CircuitIO {

  // ── SAVE ──────────────────────────────────────────────
  public static void save(CircuitData data, String filePath) throws Exception {
    StringBuilder sb = new StringBuilder();
    sb.append("{\n");
    sb.append("  \"components\": [\n");
    for (int i = 0; i < data.components.size(); i++) {
      ComponentData cd = data.components.get(i);
      sb.append("    {");
      sb.append("\"id\":").append(cd.id).append(",");
      sb.append("\"type\":\"").append(escape(cd.type)).append("\",");
      sb.append("\"x\":").append(cd.x).append(",");
      sb.append("\"y\":").append(cd.y);
      if (cd.state != null)      sb.append(",\"state\":").append(cd.state);
      if (cd.gateType != null)   sb.append(",\"gateType\":\"").append(escape(cd.gateType)).append("\"");
      if (cd.inputCount != null) sb.append(",\"inputCount\":").append(cd.inputCount);
      sb.append("}");
      if (i < data.components.size() - 1) sb.append(",");
      sb.append("\n");
    }
    sb.append("  ],\n");
    sb.append("  \"wires\": [\n");
    for (int i = 0; i < data.wires.size(); i++) {
      WireData wd = data.wires.get(i);
      sb.append("    {");
      sb.append("\"fromComponentId\":").append(wd.fromComponentId).append(",");
      sb.append("\"fromPin\":").append(wd.fromPin).append(",");
      sb.append("\"toComponentId\":").append(wd.toComponentId).append(",");
      sb.append("\"toPin\":").append(wd.toPin);
      sb.append("}");
      if (i < data.wires.size() - 1) sb.append(",");
      sb.append("\n");
    }
    sb.append("  ]\n}\n");
    Files.writeString(Path.of(filePath), sb.toString());
  }

  private static String escape(String s) {
    return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
  }

  // ── LOAD ──────────────────────────────────────────────
  public static CircuitData load(String filePath) throws Exception {
    String json = Files.readString(Path.of(filePath));
    CircuitData data = new CircuitData();
    data.components = new ArrayList<>();
    data.wires      = new ArrayList<>();

    // Parse components array
    String compBlock = extractArray(json, "components");
    for (String obj : splitObjects(compBlock)) {
      ComponentData cd = new ComponentData();
      cd.id         = intVal(obj, "id");
      cd.type       = strVal(obj, "type");
      cd.x          = intVal(obj, "x");
      cd.y          = intVal(obj, "y");
      cd.gateType   = strVal(obj, "gateType");
      String stateStr = strVal(obj, "state");
      cd.state = stateStr == null ? null : Boolean.parseBoolean(stateStr);
      if (obj.contains("\"inputCount\""))
        cd.inputCount = intVal(obj, "inputCount");
      data.components.add(cd);
    }

    // Parse wires array
    String wireBlock = extractArray(json, "wires");
    for (String obj : splitObjects(wireBlock)) {
      WireData wd = new WireData();
      wd.fromComponentId = intVal(obj, "fromComponentId");
      wd.fromPin         = intVal(obj, "fromPin");
      wd.toComponentId   = intVal(obj, "toComponentId");
      wd.toPin           = intVal(obj, "toPin");
      data.wires.add(wd);
    }
    return data;
  }

  // ── Minimal JSON helpers ───────────────────────────────
  private static String extractArray(String json, String key) {
    int start = json.indexOf("\"" + key + "\"");
    if (start < 0) return "";
    int bracket = json.indexOf('[', start);
    int depth = 0, end = bracket;
    for (int i = bracket; i < json.length(); i++) {
      if (json.charAt(i) == '[') depth++;
      else if (json.charAt(i) == ']') { depth--; if (depth == 0) { end = i; break; } }
    }
    return json.substring(bracket + 1, end);
  }

  private static List<String> splitObjects(String arr) {
    List<String> list = new ArrayList<>();
    int depth = 0, start = -1;
    for (int i = 0; i < arr.length(); i++) {
      char c = arr.charAt(i);
      if (c == '{') { depth++; if (depth == 1) start = i; }
      else if (c == '}') { depth--; if (depth == 0 && start >= 0) { list.add(arr.substring(start, i + 1)); start = -1; } }
    }
    return list;
  }

  private static int intVal(String obj, String key) {
    int k = obj.indexOf("\"" + key + "\"");
    if (k < 0) return 0;
    int colon = obj.indexOf(':', k);
    int end = colon + 1;
    while (end < obj.length() && (Character.isDigit(obj.charAt(end)) || obj.charAt(end) == '-')) end++;
    return Integer.parseInt(obj.substring(colon + 1, end).trim());
  }

  private static String strVal(String obj, String key) {
    int k = obj.indexOf("\"" + key + "\"");
    if (k < 0) return null;
    int colon = obj.indexOf(':', k);
    int first = colon + 1;
    while (first < obj.length() && obj.charAt(first) == ' ') first++;
    if (first >= obj.length()) return null;
    if (obj.charAt(first) == '"') {
      int end = obj.indexOf('"', first + 1);
      return obj.substring(first + 1, end);
    }
    // boolean / null
    int end = first;
    while (end < obj.length() && obj.charAt(end) != ',' && obj.charAt(end) != '}') end++;
    String val = obj.substring(first, end).trim();
    return val.equals("null") ? null : val;
  }
}
