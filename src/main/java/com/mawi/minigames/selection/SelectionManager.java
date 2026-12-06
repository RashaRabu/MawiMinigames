package com.mawi.minigames.selection;

import org.bukkit.Location;
import java.util.*;

public final class SelectionManager {
    public record Selection(Location first, Location second) {
        public boolean complete() { return first != null && second != null; }
    }
    private final Map<UUID, Location[]> selections = new HashMap<>();
    public void set(UUID player, int point, Location location) { selections.computeIfAbsent(player, k -> new Location[2])[point - 1] = location.clone(); }
    public Selection get(UUID player) { Location[] p = selections.get(player); return p == null ? new Selection(null, null) : new Selection(p[0], p[1]); }
}
