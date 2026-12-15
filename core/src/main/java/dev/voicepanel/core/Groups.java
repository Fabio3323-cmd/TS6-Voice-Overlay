package dev.voicepanel.core;

import java.util.*;

final class Groups {
  private final Map<String, String> labels = new LinkedHashMap<>();
  private String mapping;

  String badge(List<String> groups, String spec, boolean showIds, boolean allowNames) {
    if (showIds) return String.join(",", groups);
    if (!allowNames || groups.isEmpty()) return "";
    if (!Objects.equals(mapping, spec)) {
      labels.clear();
      mapping = spec;
      for (String pair : spec.split("[,;]")) {
        String[] parts = pair.split("=", 2);
        if (parts.length != 2 || !parts[0].strip().matches("[0-9]+")) continue;
        String label = parts[1].strip().replaceAll("[§\\p{Cc}\\p{Cf}]", "");
        if (!label.isEmpty()) labels.put(parts[0].strip(), label);
      }
    }
    StringJoiner joined = new StringJoiner(" / ");
    for (var entry : labels.entrySet())
      if (groups.contains(entry.getKey())) joined.add(entry.getValue());
    return joined.toString();
  }
}
