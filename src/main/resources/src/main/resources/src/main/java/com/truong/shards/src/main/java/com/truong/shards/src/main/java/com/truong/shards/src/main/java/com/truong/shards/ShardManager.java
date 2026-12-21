package com.truong.shards;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;

public final class ShardManager {

    public static final long MAX = 1_000_000_000_000L; // gioi han de tranh tran so

    private final TruongShards plugin;
    private final File file;
    private final Map<UUID, Long> balances = new HashMap<>();
    private final Map<UUID, String> names = new HashMap<>();

    public ShardManager(TruongShards plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "data.yml");
    }

    public synchronized void load() {
        balances.clear();
        names.clear();
        if (!file.exists()) return;
        YamlConfiguration yml = YamlConfiguration.loadConfiguration(file);
        var sec = yml.getConfigurationSection("players");
        if (sec == null) return;
        for (String key : sec.getKeys(false)) {
            try {
                UUID id = UUID.fromString(key);
                balances.put(id, sec.getLong(key + ".shards", 0L));
                String n = sec.getString(key + ".name");
                if (n != null) names.put(id, n);
            } catch (IllegalArgumentException ignored) { }
        }
    }

    public synchronized void save() {
        YamlConfiguration yml = new YamlConfiguration();
        for (Map.Entry<UUID, Long> e : balances.entrySet()) {
            String p = "players." + e.getKey();
            yml.set(p + ".shards", e.getValue());
            String n = names.get(e.getKey());
            if (n != null) yml.set(p + ".name", n);
        }
        try {
            plugin.getDataFolder().mkdirs();
            yml.save(file);
        } catch (IOException ex) {
            plugin.getLogger().severe("Khong the luu data.yml: " + ex.getMessage());
        }
    }

    public synchronized long get(UUID id) {
        return balances.getOrDefault(id, 0L);
    }

    public synchronized void setName(UUID id, String name) {
        if (name != null) names.put(id, name);
    }

    /** Cong shards. Tra ve false neu vuot gioi han. */
    public synchronized boolean give(UUID id, long amount) {
        long cur = get(id);
        if (amount <= 0 || cur + amount > MAX) return false;
        balances.put(id, cur + amount);
        return true;
    }

    /** Tru shards. Tra ve false neu khong du. */
    public synchronized boolean take(UUID id, long amount) {
        long cur = get(id);
        if (amount <= 0 || cur < amount) return false;
        balances.put(id, cur - amount);
        return true;
    }

    public synchronized String nameOf(UUID id) {
        String n = names.get(id);
        if (n != null) return n;
        OfflinePlayer op = Bukkit.getOfflinePlayer(id);
        return op.getName() != null ? op.getName() : id.toString().substring(0, 8);
    }

    /** Tim UUID theo ten (da tung vao server). */
    public synchronized UUID find(String name) {
        var online = Bukkit.getPlayerExact(name);
        if (online != null) return online.getUniqueId();
        for (Map.Entry<UUID, String> e : names.entrySet()) {
            if (e.getValue().equalsIgnoreCase(name)) return e.getKey();
        }
        OfflinePlayer op = Bukkit.getOfflinePlayerIfCached(name);
        return op != null ? op.getUniqueId() : null;
    }

    /** Danh sach top, giam dan theo shards. */
    public synchronized List<Map.Entry<UUID, Long>> top(int limit) {
        List<Map.Entry<UUID, Long>> list = new ArrayList<>();
        for (Map.Entry<UUID, Long> e : balances.entrySet()) {
            if (e.getValue() > 0) list.add(Map.entry(e.getKey(), e.getValue()));
        }
        list.sort((a, b) -> Long.compare(b.getValue(), a.getValue()));
        return list.size() > limit ? new ArrayList<>(list.subList(0, limit)) : list;
    }
}
