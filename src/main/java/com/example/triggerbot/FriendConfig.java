package com.example.triggerbot;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class FriendConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("triggerbot_friends.json");
    private static List<String> friends = new ArrayList<>();

    private FriendConfig() {}

    public static synchronized void load() {
        try {
            if (Files.exists(FILE)) {
                String[] arr = GSON.fromJson(Files.readString(FILE), String[].class);
                friends = new ArrayList<>();
                if (arr != null) for (String s : arr) if (s != null && !s.isBlank()) friends.add(s.trim());
            }
        } catch (IOException | RuntimeException e) {
            friends = new ArrayList<>();
        }
    }

    private static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(friends));
        } catch (IOException ignored) {}
    }

    public static synchronized boolean isFriend(String name) {
        String n = name.toLowerCase(Locale.ROOT);
        for (String f : friends) if (f.toLowerCase(Locale.ROOT).equals(n)) return true;
        return false;
    }

    public static synchronized boolean add(String name) {
        String n = name == null ? "" : name.trim();
        if (n.isEmpty() || n.length() > 16 || isFriend(n)) return false;
        friends.add(n);
        save();
        return true;
    }

    public static synchronized void remove(String name) {
        friends.removeIf(f -> f.equalsIgnoreCase(name));
        save();
    }

    public static synchronized List<String> snapshot() {
        return new ArrayList<>(friends);
    }
}
