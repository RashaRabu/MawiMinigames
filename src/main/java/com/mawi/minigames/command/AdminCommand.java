package com.mawi.minigames.command;

import com.mawi.minigames.MawiMinigames;
import com.mawi.minigames.arena.*;
import com.mawi.minigames.game.MinigameType;
import com.mawi.minigames.selection.SelectionManager.Selection;
import org.bukkit.Material;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public final class AdminCommand implements CommandExecutor, TabCompleter {
    private final MawiMinigames plugin;
    public AdminCommand(MawiMinigames plugin) { this.plugin = plugin; }
    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("mawiminigames.admin")) { sender.sendMessage("§cNo permission."); return true; }
        if (args.length == 0) { sender.sendMessage("§e/mmadmin arena create <id> <game> | wand | region select/save | spawn add <type> | reload"); return true; }
        try {
            switch (args[0].toLowerCase(Locale.ROOT)) {
                case "arena" -> {
                    if (args.length < 4 || !args[1].equalsIgnoreCase("create")) { sender.sendMessage("§c/mmadmin arena create <id> <game>"); return true; }
                    MinigameType type = MinigameType.fromInput(args[3]);
                    if (plugin.arenas().add(new Arena(args[2], type))) sender.sendMessage("§aArena " + args[2] + " created for " + type + ".");
                    else sender.sendMessage("§cArena ID already exists.");
                }
                case "wand" -> {
                    if (!(sender instanceof Player player)) return true;
                    player.getInventory().addItem(new ItemStack(Material.WOODEN_AXE)); player.sendMessage("§aWooden Axe: left click = Pos1, right click = Pos2.");
                }
                case "region" -> handleRegion(sender, args);
                case "spawn" -> handleSpawn(sender, args);
                case "reload" -> { plugin.reloadConfig(); sender.sendMessage("§aConfig reloaded. Arena data remains loaded."); }
                default -> sender.sendMessage("§cUnknown subcommand.");
            }
        } catch (IllegalArgumentException ex) { sender.sendMessage("§c" + ex.getMessage()); }
        return true;
    }
    private void handleRegion(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) return;
        if (args.length >= 3 && args[1].equalsIgnoreCase("select")) {
            plugin.pendingRegion().put(player.getUniqueId(), RegionType.valueOf(args[2].toUpperCase(Locale.ROOT)));
            player.sendMessage("§aRegion type selected: " + args[2].toUpperCase(Locale.ROOT)); return;
        }
        if (args.length >= 3 && args[1].equalsIgnoreCase("save")) {
            Arena arena = requireArena(args[2]); Selection s = plugin.selections().get(player.getUniqueId());
            if (!s.complete()) { player.sendMessage("§cSet Pos1 and Pos2 with Wooden Axe first."); return; }
            RegionType type = plugin.pendingRegion().getOrDefault(player.getUniqueId(), RegionType.GAME);
            arena.regions().put(type, CuboidRegion.between(s.first(), s.second())); plugin.arenas().save();
            player.sendMessage("§aSaved " + type + " region to arena " + arena.id() + "."); return;
        }
        player.sendMessage("§c/mmadmin region select <GAME|LOBBY|SPECTATOR|ENTRY|EXIT> or /mmadmin region save <arena>");
    }
    private void handleSpawn(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) return;
        if (args.length < 4 || !args[1].equalsIgnoreCase("add")) { player.sendMessage("§c/mmadmin spawn add <arena> <lobby|player|spectator|chair|start|finish>"); return; }
        Arena arena = requireArena(args[2]); arena.addSpawn(args[3], player.getLocation()); plugin.arenas().save();
        player.sendMessage("§aAdded " + args[3] + " spawn to " + arena.id() + ".");
    }
    private Arena requireArena(String id) { Arena arena = plugin.arenas().get(id); if (arena == null) throw new IllegalArgumentException("Arena not found: " + id); return arena; }
    @Override public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return List.of("arena", "wand", "region", "spawn", "reload");
        if (args.length == 2 && args[0].equalsIgnoreCase("region")) return List.of("select", "save");
        if (args.length == 3 && args[0].equalsIgnoreCase("region") && args[1].equalsIgnoreCase("select")) return Arrays.stream(RegionType.values()).map(Enum::name).toList();
        if (args.length == 2 && args[0].equalsIgnoreCase("arena")) return List.of("create");
        if (args.length == 4 && args[0].equalsIgnoreCase("arena")) return Arrays.stream(MinigameType.values()).map(Enum::name).toList();
        if (args.length == 2 && args[0].equalsIgnoreCase("spawn")) return List.of("add");
        if (args.length == 4 && args[0].equalsIgnoreCase("spawn")) return List.of("lobby", "player", "spectator", "chair", "start", "finish");
        return Collections.emptyList();
    }
}
