package dev.voicepanel.core;

import static dev.voicepanel.core.Roster.*;

import java.util.*;

final class RankReader {
  private record Key(String server, String channelId, int alias, String name,
                     List<String> groups, String channelGroup) {}

  private volatile Map<Key, String> labels = Map.of();
  private static final long MAX_AGE = 90_000_000_000L;

  Object revision() {
    return labels;
  }

  private volatile Channel wanted = Channel.EMPTY;
  private volatile long lastFrame;
  private volatile Thread worker;
  private static final boolean WINDOWS = System.getProperty("os.name", "").startsWith("Windows");

  static void match(
      String full, List<String> parts, Set<String> names, Map<String, String> badges) {
    if (!String.join("", parts).replace(" ", "").equals(full.replace(" ", ""))) return;
    // A server tree item exposes separate text nodes for each prefix, name and suffix.
    String nick = null;
    for (String part : parts)
      if (names.contains(part)) {
        if (nick != null) return;
        nick = part;
      }
    if (nick == null) return;
    Set<String> ranks = new LinkedHashSet<>();
    for (String part : parts) {
      if (part.equals(nick)) continue;
      String cleaned = part.replaceAll("[§\\p{Cf}\\p{Cc}]", "").strip();
      if (!cleaned.isEmpty() && cleaned.length() <= 80) ranks.add(cleaned);
    }
    if (!ranks.isEmpty()) badges.put(nick, String.join(" / ", ranks));
  }

  private static Key key(Channel c, Person p) {
    return new Key(c.server(), c.id(), p.alias(), p.name(), p.groups(), p.channelGroup());
  }

  // A visible row must not extend the lifetime of unrelated, hidden rows.
  static final class Cache {
    private final Map<Key, Long> lastSeen = new HashMap<>();
    private Map<Key, String> values = Map.of();

    void update(Channel c, Map<String, String> found, long now) {
      Map<Key, String> next = new HashMap<>();
      Set<String> names = new HashSet<>(), ambiguous = new HashSet<>();
      for (Person p : c.people()) if (!names.add(p.name())) ambiguous.add(p.name());
      for (Person p : c.people()) {
        if (ambiguous.contains(p.name())) continue;
        Key k = key(c, p);
        String label = found.get(p.name());
        if (label != null) {
          lastSeen.put(k, now);
          next.put(k, label);
        } else if (values.containsKey(k) && now - lastSeen.get(k) < MAX_AGE) {
          next.put(k, values.get(k));
        }
      }
      lastSeen.keySet().retainAll(next.keySet());
      if (!next.equals(values)) values = Map.copyOf(next);
    }

    String lookup(Channel c, Person p) {
      return values.get(key(c, p));
    }
  }

  String lookup(Channel c, Person p) {
    return labels.get(key(c, p));
  }

  boolean available(Channel c) {
    for (Person p : c.people()) if (lookup(c, p) != null) return true;
    return false;
  }

  boolean supported() {
    return WINDOWS;
  }

  void request(Channel channel) {
    if (!WINDOWS || channel.people().isEmpty() || channel.server().isEmpty()) return;
    wanted = channel;
    lastFrame = System.nanoTime();
    if (worker == null) start();
  }

  private synchronized void start() {
    if (worker != null) return;
    worker = Thread.ofPlatform().daemon().name("TS6 rank labels").unstarted(this::run);
    worker.start();
  }

  private void run() {
    Thread me = Thread.currentThread();
    Cache cache = new Cache();
    try (TsAccessibility reader = new TsAccessibility()) {
      while (worker == me && System.nanoTime() - lastFrame < 7_000_000_000L) {
        Channel c = wanted;
        Map<String, String> found = Map.of();
        try {
          found = reader.read(c);
        } catch (RuntimeException transientFailure) {
          /* Window closing or tree rebuilding. */
        }
        cache.update(c, found, System.nanoTime());
        synchronized (this) {
          if (worker == me) labels = cache.values;
        }
        Thread.sleep(2500);
      }
    } catch (InterruptedException stopped) {
      Thread.currentThread().interrupt();
    } catch (RuntimeException | LinkageError unavailable) {
      // Voice events remain available if the OS has no accessibility provider.
      try {
        Thread.sleep(30000);
      } catch (InterruptedException ignored) {
      }
    } finally {
      synchronized (this) {
        if (me == worker) {
          worker = null;
          wanted = Channel.EMPTY;
          labels = Map.of();
        }
      }
    }
  }

  synchronized void close() {
    Thread previous = worker;
    worker = null;
    wanted = Channel.EMPTY;
    labels = Map.of();
    if (previous != null) previous.interrupt();
  }
}
