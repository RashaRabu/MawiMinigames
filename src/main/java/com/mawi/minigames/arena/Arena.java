package com.mawi.minigames.arena;

import com.mawi.minigames.game.MinigameType;
import org.bukkit.Location;

import java.util.*;

public final class Arena {
    private final String id;
    private final MinigameType gameType;
    private final Map<RegionType, CuboidRegion> regions = new EnumMap<>(RegionType.class);
    private final Map<String, List<Location>> spawns = new HashMap<>();
    private int minPlayers = 2;
    private int maxPlayers = 16;
    private int maxWinners = 1;
    private int countdownSeconds = 30;
    private int durationSeconds = 300;
    private boolean enabled = true;

    public Arena(String id, MinigameType gameType) { this.id = id; this.gameType = gameType; }
    public String id() { return id; }
    public MinigameType gameType() { return gameType; }
    public Map<RegionType, CuboidRegion> regions() { return regions; }
    public Map<String, List<Location>> spawns() { return spawns; }
    public int minPlayers() { return minPlayers; }
    public void minPlayers(int value) { minPlayers = Math.max(1, value); }
    public int maxPlayers() { return maxPlayers; }
    public void maxPlayers(int value) { maxPlayers = Math.max(minPlayers, value); }
    public int maxWinners() { return maxWinners; }
    public void maxWinners(int value) { maxWinners = Math.max(1, value); }
    public int countdownSeconds() { return countdownSeconds; }
    public void countdownSeconds(int value) { countdownSeconds = Math.max(0, value); }
    public int durationSeconds() { return durationSeconds; }
    public void durationSeconds(int value) { durationSeconds = Math.max(1, value); }
    public boolean enabled() { return enabled; }
    public void enabled(boolean value) { enabled = value; }
    public void addSpawn(String type, Location location) { spawns.computeIfAbsent(type.toLowerCase(Locale.ROOT), k -> new ArrayList<>()).add(location.clone()); }
}
