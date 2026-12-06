package com.mawi.minigames.arena;

import org.bukkit.Location;
import org.bukkit.World;

public record CuboidRegion(String worldName, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
    public boolean contains(Location location) {
        World world = location.getWorld();
        if (world == null || !world.getName().equals(worldName)) return false;
        int x = location.getBlockX(), y = location.getBlockY(), z = location.getBlockZ();
        return x >= minX && x <= maxX && y >= minY && y <= maxY && z >= minZ && z <= maxZ;
    }

    public static CuboidRegion between(Location first, Location second) {
        if (first.getWorld() == null || second.getWorld() == null || !first.getWorld().equals(second.getWorld()))
            throw new IllegalArgumentException("Both selection points must be in the same world.");
        return new CuboidRegion(first.getWorld().getName(),
                Math.min(first.getBlockX(), second.getBlockX()), Math.min(first.getBlockY(), second.getBlockY()), Math.min(first.getBlockZ(), second.getBlockZ()),
                Math.max(first.getBlockX(), second.getBlockX()), Math.max(first.getBlockY(), second.getBlockY()), Math.max(first.getBlockZ(), second.getBlockZ()));
    }
}
