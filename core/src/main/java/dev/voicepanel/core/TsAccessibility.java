package dev.voicepanel.core;

import static dev.voicepanel.core.Roster.*;

import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.*;
import com.sun.jna.platform.win32.COM.Unknown;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.PointerByReference;
import java.nio.file.Path;
import java.util.*;

/**
 * Optional, read-only Windows UI Automation adapter. TS Remote Apps exposes numerical memberships
 * without a display-name table. Only labels of rows matching current channel members are used. No
 * input, screenshots, logging or storage of window data. The COM slots below belong to Microsoft's
 * published IUIAutomation interfaces. No game or client internals are accessed. JNA is supplied by
 * the game runtime.
 */
final class TsAccessibility implements AutoCloseable {
  private static final int TYPE = 30003, NAME = 30005, ITEM = 50007, TEXT = 50020, DESCENDANTS = 4;

  private static final class Com extends Unknown implements AutoCloseable {
    Com(Pointer address) {
      super(Objects.requireNonNull(address));
    }

    void call(int slot, Object... args) {
      Object[] full = new Object[args.length + 1];
      full[0] = getPointer();
      System.arraycopy(args, 0, full, 1, args.length);
      check(_invokeNativeInt(slot, full));
    }

    Com child(int slot, Object... args) {
      var out = new PointerByReference();
      Object[] full = Arrays.copyOf(args, args.length + 1);
      full[args.length] = out;
      call(slot, full);
      return new Com(out.getValue());
    }

    Com condition(int type) {
      return child(23, TYPE, new Variant.VARIANT.ByValue(new Variant.VARIANT(type)));
    }

    int count() {
      IntByReference n = new IntByReference();
      call(3, n);
      return n.getValue();
    }

    String name() {
      var value = new WTypes.BSTRByReference();
      call(55, value);
      var b = value.getValue();
      if (b == null || b.getPointer() == null) return "";
      try {
        return b.getValue().strip();
      } finally {
        OleAuto.INSTANCE.SysFreeString(b);
      }
    }

    @Override
    public void close() {
      Release();
    }
  }

  private static void check(int result) {
    if (result < 0) throw new IllegalStateException("UI Automation " + Integer.toHexString(result));
  }

  private final Com api;

  TsAccessibility() {
    check(Ole32.INSTANCE.CoInitializeEx(null, 0).intValue());
    try {
      var out = new PointerByReference();
      check(
          Ole32.INSTANCE
              .CoCreateInstance(
                  new Guid.GUID("{ff48dba4-60ef-4201-aa87-54103eef594e}"),
                  null,
                  1,
                  new Guid.GUID("{30cbe57d-d9d0-452a-ab13-7ac5ac4825ee}"),
                  out)
              .intValue());
      api = new Com(out.getValue());
    } catch (RuntimeException | LinkageError failure) {
      Ole32.INSTANCE.CoUninitialize();
      throw failure;
    }
  }

  @Override
  public void close() {
    try {
      api.close();
    } finally {
      Ole32.INSTANCE.CoUninitialize();
    }
  }

  private static WinDef.HWND window() {
    var hwnd = User32.INSTANCE.FindWindow("Chrome_WidgetWin_1", "TeamSpeak");
    if (hwnd == null) return null;
    var pid = new IntByReference();
    User32.INSTANCE.GetWindowThreadProcessId(hwnd, pid);
    boolean isTeamSpeak =
        ProcessHandle.of(pid.getValue())
            .flatMap(p -> p.info().command())
            .map(p -> Path.of(p).getFileName().toString().equalsIgnoreCase("TeamSpeak.exe"))
            .orElse(false);
    return isTeamSpeak ? hwnd : null;
  }

  Map<String, String> read(Channel channel) {
    var hwnd = window();
    if (hwnd == null) return Map.of();
    Set<String> names = new HashSet<>();
    for (Person p : channel.people()) names.add(p.name());
    Map<String, String> badges = new HashMap<>();
    boolean inTree = false;
    try (Com root = api.child(6, hwnd);
        Com request = api.child(20);
        Com listItem = api.condition(ITEM);
        Com treeItem = api.condition(50024);
        Com items = api.child(28, listItem.getPointer(), treeItem.getPointer());
        Com rawView = api.child(17);
        Com texts = api.condition(TEXT)) {
      request.call(9, rawView.getPointer());
      request.call(3, NAME);
      try (Com rows = root.child(8, DESCENDANTS, items.getPointer(), request.getPointer())) {
        int n = Math.min(rows.count(), 4096);
        for (int i = 0; i < n; i++)
          try (Com row = rows.child(4, i)) {
            String full = row.name();
            if (full.isBlank()) continue;
            if (!inTree) {
              inTree = full.equals(channel.name());
              continue;
            }
            if (names.contains(full)) {
              badges.putIfAbsent(full, "");
              continue;
            }
            if (full.length() > 256) continue;
            boolean relevant = false;
            for (String name : names) {
              if (full.contains(name)) {
                relevant = true;
                break;
              }
            }
            if (!relevant) continue;
            try (Com children =
                row.child(8, DESCENDANTS, texts.getPointer(), request.getPointer())) {
              int count = children.count();
              if (count < 2 || count > 16) continue;
              List<String> parts = new ArrayList<>();
              for (int j = 0; j < count; j++)
                try (Com text = children.child(4, j)) {
                  String part = text.name();
                  if (!part.isBlank()) parts.add(part);
                }
              RankReader.match(full, parts, names, badges);
            }
          }
      }
    }
    return badges;
  }
}
