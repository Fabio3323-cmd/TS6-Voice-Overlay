package dev.voicepanel.core;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.*;
import java.util.regex.Pattern;

// One instance per socket. Only the socket's ordered message handler mutates it.
final class Roster {
  record Person(
      String name,
      boolean self,
      boolean talking,
      boolean mic,
      boolean sound,
      boolean away,
      boolean localMute,
      boolean recording,
      List<String> groups,
      String channelGroup,
      int alias) {}

  record Channel(
      String name,
      List<Person> people,
      boolean home,
      String server,
      String id,
      GroupDirectory directory,
      String defaultServer,
      String defaultChannel) {
    Channel(String name, List<Person> people, boolean home, String server, String id) {
      this(name, people, home, server, id, GroupDirectory.EMPTY, "", "");
    }

    String rank(Person p, long now) {
      return directory.badge(p, defaultServer, defaultChannel, now);
    }

    static final Channel EMPTY = new Channel("", List.of(), false, "", "");
  }

  private static final Pattern UNSAFE = Pattern.compile("§.|[\\p{Cc}\\p{Cf}§]");

  static String label(String s) {
    String clean = UNSAFE.matcher(s).replaceAll("").strip();
    return clean.substring(
        0, clean.offsetByCodePoints(0, Math.min(80, clean.codePointCount(0, clean.length()))));
  }

  static String str(JsonObject o, String k) {
    JsonElement v = o.get(k);
    return v != null && v.isJsonPrimitive() ? v.getAsString() : "";
  }

  static JsonObject obj(JsonObject o, String k) {
    return o.has(k) && o.get(k).isJsonObject() ? o.getAsJsonObject(k) : new JsonObject();
  }

  private static Iterable<JsonElement> items(JsonElement value) {
    if (value != null && value.isJsonArray()) return value.getAsJsonArray();
    if (value != null && value.isJsonObject()) return value.getAsJsonObject().asMap().values();
    return List.of();
  }

  private static boolean yes(String s) {
    return s.equals("1") || s.equalsIgnoreCase("true");
  }

  private static boolean valid(String id) {
    return !id.isBlank() && !id.equals("0");
  }

  private static final class Client {
    String name = "", channel = "", channelGroup = "";
    int alias;
    List<String> groups = List.of();
    boolean talking, mic, sound, outputOnly, away, localMute, recording, query, input;

    void apply(JsonObject props) {
      if (props.has("serverGroups")) {
        JsonElement raw = props.get("serverGroups");
        Set<String> ids = new LinkedHashSet<>();
        if (raw.isJsonPrimitive()) {
          for (String token : raw.getAsString().split(",")) {
            if (token.strip().matches("[0-9]+")) ids.add(token.strip());
          }
        } else
          for (JsonElement el : items(raw)) {
            String token =
                el.isJsonPrimitive()
                    ? el.getAsString()
                    : el.isJsonObject() ? str(el.getAsJsonObject(), "id") : "";
            if (token.matches("[0-9]+")) ids.add(token);
          }
        groups = List.copyOf(ids);
      }
      for (var field : props.entrySet()) {
        if (field.getValue().isJsonPrimitive())
          property(field.getKey(), field.getValue().getAsString());
      }
    }

    void property(String key, String value) {
      boolean on = yes(value);
      switch (key) {
        case "nickname" -> name = label(value);
        case "channelGroupId" -> channelGroup = value;
        case "flagTalking", "talkStatus" -> talking = on;
        case "inputMuted" -> mic = on;
        case "outputMuted" -> sound = on;
        case "outputOnlyMuted" -> outputOnly = on;
        case "away" -> away = on;
        case "isMuted" -> localMute = on;
        case "isRecording" -> recording = on;
        case "inputHardware" -> input = on;
        case "type" -> query = value.equals("1");
      }
    }
  }

  private static final class Server {
    String self = "";
    int nextAlias = 1;
    String identity = "";
    String defaultServer = "", defaultChannel = "";
    GroupDirectory directory = GroupDirectory.EMPTY;
    final Map<String, Client> clients = new LinkedHashMap<>();
    final Map<String, String> names = new HashMap<>();

    Client client(String id) {
      return clients.computeIfAbsent(id, k -> new Client());
    }

    void channels(JsonElement list) {
      for (JsonElement el : items(list)) {
        if (!el.isJsonObject()) continue;
        JsonObject c = el.getAsJsonObject();
        channel(str(c, "id"), c);
      }
    }

    void channel(String id, JsonObject c) {
      String name = str(obj(c, "properties"), "name");
      if (name.isBlank()) name = str(c, "name");
      if (!name.isBlank()) names.put(id, label(name));
    }

    void info(JsonObject data) {
      JsonObject props = obj(data, "properties");
      String uid = str(props, "uniqueIdentifier");
      if (!uid.isEmpty()) identity = uid;
      if (props.has("defaultServerGroup")) defaultServer = str(props, "defaultServerGroup");
      if (props.has("defaultChannelGroup")) defaultChannel = str(props, "defaultChannelGroup");
      if (valid(str(data, "clientId"))) self = str(data, "clientId");
      JsonObject info = data.has("channelInfos") ? obj(data, "channelInfos") : data;
      channels(info.get("rootChannels"));
      for (JsonElement sub : items(info.get("subChannels"))) channels(sub);
      for (JsonElement el : items(data.get("clientInfos"))) {
        if (!el.isJsonObject()) continue;
        JsonObject c = el.getAsJsonObject();
        String id = str(c, "id");
        if (!valid(id)) continue;
        Client who = client(id);
        who.channel = str(c, "channelId");
        who.apply(obj(c, "properties"));
        if (c.has("talkStatus")) who.property("talkStatus", str(c, "talkStatus"));
      }
    }

    boolean ready() {
      return clients.containsKey(self) && valid(clients.get(self).channel);
    }
  }

  private final Map<String, Server> servers = new LinkedHashMap<>();
  private final Map<String, GroupDirectory> pending = new HashMap<>();
  private GroupCache cache;

  boolean useCache(GroupCache next) {
    if (cache == next) return false;
    cache = next;
    if (cache != null) cache.prune(System.currentTimeMillis());
    for (Server s : servers.values()) {
      s.directory = s.directory.liveOnly();
      attach(s);
    }
    return true;
  }

  private void attach(Server s) {
    if (cache == null || s.identity.isBlank()) return;
    s.directory = s.directory.withCache(cache.load(s.identity, System.currentTimeMillis()));
    cache.save(s.identity, s.directory);
  }

  private void info(String id, Server s, JsonObject data) {
    String old = s.identity;
    s.info(data);
    if (!old.isEmpty() && !old.equals(s.identity)) s.directory = GroupDirectory.EMPTY;
    GroupDirectory waiting = pending.remove(id);
    if (waiting != null) s.directory = waiting.withCache(s.directory);
    if (!old.equals(s.identity) || waiting != null) attach(s);
  }

  private String active = "";
  private String firstServer = "";

  private Server server(String id) {
    return servers.computeIfAbsent(id, k -> new Server());
  }

  // True requests a fresh snapshot after a move or an incomplete connection notification.
  boolean event(String type, JsonObject p) {
    if ("auth".equals(type)) {
      if (!p.has("connections")
          || !(p.get("connections").isJsonArray() || p.get("connections").isJsonObject()))
        return false;
      Map<String, Server> previous = new HashMap<>(servers);
      servers.clear();
      String withInput = "";
      for (JsonElement el : items(p.get("connections"))) {
        if (!el.isJsonObject()) continue;
        JsonObject data = el.getAsJsonObject();
        String id = str(data, "id");
        if (id.isBlank()) continue;
        Server s = server(id);
        s.info(data);
        Server before = previous.get(id);
        if (before != null && !s.identity.isEmpty() && s.identity.equals(before.identity)) {
          s.directory = before.directory;
          s.nextAlias = before.nextAlias;
          for (var entry : s.clients.entrySet()) {
            Client old = before.clients.get(entry.getKey());
            if (old != null) entry.getValue().alias = old.alias;
          }
        } else {
          // On a live join, status 4 only supplies the client ID. groupInfo
          // comes first, before a fresh snapshot can identify the server.
          if (before != null
              && before.identity.isBlank()
              && valid(before.self)
              && before.self.equals(s.self)) {
            s.directory = before.directory.liveOnly();
          } else {
            s.directory = pending.getOrDefault(id, GroupDirectory.EMPTY);
          }
          attach(s);
        }
        pending.remove(id);
        if (s.ready() && s.clients.get(s.self).input) withInput = id;
      }
      String selected = str(p, "activeConnectionId");
      if (selected.isEmpty()) selected = str(p, "currentConnectionId");
      if (valid(selected)) active = selected;
      else if (!withInput.isEmpty()) active = withInput;
      else if (!servers.containsKey(active)) active = "";
      return false;
    }
    String id = str(p, "connectionId");
    if (id.isEmpty()) id = str(p, "serverConnectionHandlerId");
    if (id.isEmpty()) id = str(p, "currentConnectionId");
    if (id.isEmpty()) id = str(p, "activeConnectionId");
    if (id.isEmpty() && servers.size() == 1) id = servers.keySet().iterator().next();
    if (id.isEmpty()) return false;
    if ("groupInfo".equals(type)) {
      Server target = servers.get(id);
      long now = System.currentTimeMillis();
      if (target == null) {
        // A server can send both lists before the connection-ready event.
        if (pending.size() < 16 || pending.containsKey(id)) {
          GroupDirectory previous = pending.getOrDefault(id, GroupDirectory.EMPTY);
          GroupDirectory updated = previous.update(p, now);
          if (previous != updated) pending.put(id, updated);
        }
      } else {
        GroupDirectory updated = target.directory.update(p, now);
        if (updated != target.directory) {
          target.directory = updated;
          if (cache != null) cache.save(target.identity, updated);
        }
      }
      return false;
    }
    if ("connectStatusChanged".equals(type)) {
      switch (str(p, "status")) {
        case "0" -> {
          servers.remove(id);
          pending.remove(id);
          if (id.equals(active)) active = "";
        }
        case "4" -> {
          Server s = server(id);
          info(id, s, obj(p, "info"));
          // A ready connection can still contain only our own client. The
          // rest of the subscribed channel may arrive after this notification.
          return true;
        }
      }
      return false;
    }
    if ("activeConnectionChanged".equals(type)
        || "currentConnectionChanged".equals(type)
        || "currentServerConnectionChanged".equals(type)) {
      active = valid(id) ? id : "";
      return !active.isEmpty() && !servers.containsKey(active);
    }
    Server s = servers.get(id);
    if (s == null) return false;
    String who = str(p, "clientId");
    switch (type) {
      case "channels" -> info(id, s, obj(p, "info"));
      case "channelsSubscribed", "channelsUnsubscribed" -> {
        return true;
      }
      case "serverPropertiesUpdated" -> info(id, s, p);
      case "channelDeleted" -> s.names.remove(str(p, "channelId"));
      case "channelCreated", "channelPropertiesUpdated", "channelEdited" ->
          s.channel(str(p, "channelId"), p);
      case "clientSelfPropertyUpdated" -> {
        String flag = str(p, "flag"), value = str(p, "newValue");
        if (flag.equals("inputHardware") && yes(value)) active = id;
        if (valid(s.self)) {
          Client self = s.client(s.self);
          if (flag.equals("serverGroups") && p.has("newValue")) {
            JsonObject changed = new JsonObject();
            changed.add(flag, p.get("newValue"));
            self.apply(changed);
          } else self.property(flag, value);
        }
      }
      case "clientChannelGroupChanged" -> {
        String member = valid(who) ? who : str(p, "targetClientId");
        Client client = s.clients.get(member);
        if (client == null) break;
        String channel = str(p, "channelId");
        if (valid(channel) && !channel.equals(client.channel)) break;
        if (p.has("channelGroupId")) client.channelGroup = str(p, "channelGroupId");
        else return true;
      }
      case "clientMoved" -> {
        if (!valid(who) || !p.has("newChannelId")) break;
        String next = str(p, "newChannelId");
        if (!valid(next)) {
          s.clients.remove(who);
          break;
        }
        Client c = s.client(who);
        if (!next.equals(c.channel)) {
          c.talking = false;
          c.channelGroup = "";
        }
        c.channel = next;
        c.apply(obj(obj(p, "clientInfo"), "properties"));
        c.apply(obj(p, "properties"));
        if (c.name.isBlank()) c.name = label(str(p, "clientName"));
        return who.equals(s.self)
            || ((c.name.isBlank() || c.groups.isEmpty())
                && s.ready()
                && next.equals(s.client(s.self).channel));
      }
      case "clientPropertiesUpdated" -> {
        if (!valid(who)) break;
        Client c = s.client(who);
        JsonObject props = obj(p, "properties");
        c.apply(props);
        if (who.equals(s.self) && c.input && props.has("inputHardware")) active = id;
      }
      case "talkStatusChanged" -> {
        if (valid(who)) s.client(who).talking = yes(str(p, "status"));
      }
    }
    return false;
  }

  Channel snapshot() {
    Server s = servers.get(active);
    if (s == null && active.isEmpty()) {
      for (Server candidate : servers.values()) {
        if (candidate.ready()) {
          s = candidate;
          break;
        }
      }
    }
    if (s == null || !s.ready()) return Channel.EMPTY;
    if (firstServer.isEmpty() && !s.identity.isEmpty()) firstServer = s.identity;
    String channel = s.clients.get(s.self).channel;
    List<Person> list = new ArrayList<>();
    for (var entry : s.clients.entrySet()) {
      Client c = entry.getValue();
      if (c.query || !channel.equals(c.channel)) continue;
      if (c.alias == 0) c.alias = s.nextAlias++;
      list.add(
          new Person(
              c.name.isBlank() ? "#" + entry.getKey() : c.name,
              entry.getKey().equals(s.self),
              c.talking,
              c.mic,
              c.sound || c.outputOnly,
              c.away,
              c.localMute,
              c.recording,
              c.groups,
              c.channelGroup,
              c.alias));
    }
    list.sort(
        Comparator.comparing(Person::self)
            .reversed()
            .thenComparing(Person::name, String.CASE_INSENSITIVE_ORDER));
    return new Channel(
        s.names.getOrDefault(channel, "TeamSpeak 6"),
        List.copyOf(list),
        !firstServer.isBlank() && firstServer.equals(s.identity),
        s.identity,
        channel,
        s.directory,
        s.defaultServer,
        s.defaultChannel);
  }
}
