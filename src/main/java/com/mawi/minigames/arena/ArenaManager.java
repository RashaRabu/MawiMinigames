package com.mawi.minigames.arena;

import com.mawi.minigames.MawiMinigames;
import com.mawi.minigames.game.MinigameType;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;

public final class ArenaManager {
    private final MawiMinigames plugin;
    private final Map<String, Arena> arenas = new LinkedHashMap<>();
    private final File file;

    public ArenaManager(MawiMinigames plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "arenas.yml");
        load();
    }
    public Collection<Arena> all() { return Collections.unmodifiableCollection(arenas.values()); }
    public Arena get(String id) { return arenas.get(id.toLowerCase(Locale.ROOT)); }
    public boolean add(Arena arena) { if (arenas.containsKey(arena.id().toLowerCase(Locale.ROOT))) return false; arenas.put(arena.id().toLowerCase(Locale.ROOT), arena); save(); return true; }
    public void save() {
        YamlConfiguration yaml = new YamlConfiguration();
        for (Arena arena : arenas.values()) {
            String root = "arenas." + arena.id();
            yaml.set(root + ".game", arena.gameType().name());
            yaml.set(root + ".min-players", arena.minPlayers()); yaml.set(root + ".max-players", arena.maxPlayers());
            yaml.set(root + ".max-winners", arena.maxWinners()); yaml.set(root + ".countdown-seconds", arena.countdownSeconds());
            yaml.set(root + ".duration-seconds", arena.durationSeconds()); yaml.set(root + ".enabled", arena.enabled());
            for (var entry : arena.regions().entrySet()) {
                CuboidRegion r = entry.getValue(); String p = root + ".regions." + entry.getKey().name();
                yaml.set(p + ".world", r.worldName()); yaml.set(p + ".min", List.of(r.minX(), r.minY(), r.minZ())); yaml.set(p + ".max", List.of(r.maxX(), r.maxY(), r.maxZ()));
            }
            for (var entry : arena.spawns().entrySet()) {
                int i = 0;
                for (Location loc : entry.getValue()) yaml.set(root + ".spawns." + entry.getKey() + "." + i++, loc);
            }
        }
        try { yaml.save(file); } catch (IOException ex) { plugin.getLogger().severe("Could not save arenas.yml: " + ex.getMessage()); }
    }
    private void load() {
        if (!file.exists()) return;
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection section = yaml.getConfigurationSection("arenas");
        if (section == null) return;
        for (String id : section.getKeys(false)) {
            String root = "arenas." + id;
            try {
                Arena arena = new Arena(id, MinigameType.valueOf(yaml.getString(root + ".game", "TNT_RUN")));
                arena.minPlayers(yaml.getInt(root + ".min-players", 2)); arena.maxPlayers(yaml.getInt(root + ".max-players", 16));
                arena.maxWinners(yaml.getInt(root + ".max-winners", 1)); arena.countdownSeconds(yaml.getInt(root + ".countdown-seconds", 30));
                arena.durationSeconds(yaml.getInt(root + ".duration-seconds", 300)); arena.enabled(yaml.getBoolean(root + ".enabled", true));
                ConfigurationSection regions = yaml.getConfigurationSection(root + ".regions");
                if (regions != null) for (String key : regions.getKeys(false)) {
                    String p = root + ".regions." + key; List<Integer> min = yaml.getIntegerList(p + ".min"), max = yaml.getIntegerList(p + ".max");
                    if (min.size() == 3 && max.size() == 3) arena.regions().put(RegionType.valueOf(key), new CuboidRegion(yaml.getString(p + ".world"), min.get(0), min.get(1), min.get(2), max.get(0), max.get(1), max.get(2)));
                }
                ConfigurationSection spawns = yaml.getConfigurationSection(root + ".spawns");
                if (spawns != null) for (String type : spawns.getKeys(false)) for (String index : Objects.requireNonNull(spawns.getConfigurationSection(type)).getKeys(false)) {
                    Location loc = yaml.getLocation(root + ".spawns." + type + "." + index); if (loc != null && loc.getWorld() != null) arena.addSpawn(type, loc);
                }
                arenas.put(id.toLowerCase(Locale.ROOT), arena);
            } catch (Exception ex) { plugin.getLogger().warning("Skipped invalid arena '" + id + "': " + ex.getMessage()); }
        }
    }
}
