package com.mawi.minigames;

import com.mawi.minigames.arena.ArenaManager;
import com.mawi.minigames.command.AdminCommand;
import com.mawi.minigames.selection.SelectionListener;
import com.mawi.minigames.selection.SelectionManager;
import org.bukkit.plugin.java.JavaPlugin;
import java.util.*;

public final class MawiMinigames extends JavaPlugin {
    private ArenaManager arenas;
    private SelectionManager selections;
    private final Map<UUID, com.mawi.minigames.arena.RegionType> pendingRegion = new HashMap<>();
    @Override public void onEnable() {
        saveDefaultConfig();
        arenas = new ArenaManager(this); selections = new SelectionManager();
        getServer().getPluginManager().registerEvents(new SelectionListener(this), this);
        AdminCommand admin = new AdminCommand(this);
        Objects.requireNonNull(getCommand("mmadmin")).setExecutor(admin);
        Objects.requireNonNull(getCommand("mmadmin")).setTabCompleter(admin);
        getLogger().info("MawiMinigames enabled. Loaded " + arenas.all().size() + " arena(s).");
    }
    @Override public void onDisable() { if (arenas != null) arenas.save(); }
    public ArenaManager arenas() { return arenas; }
    public SelectionManager selections() { return selections; }
    public Map<UUID, com.mawi.minigames.arena.RegionType> pendingRegion() { return pendingRegion; }
}
