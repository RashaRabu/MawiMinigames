package com.mawi.minigames.selection;

import com.mawi.minigames.MawiMinigames;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public final class SelectionListener implements Listener {
    private final MawiMinigames plugin;
    public SelectionListener(MawiMinigames plugin) { this.plugin = plugin; }
    @EventHandler(ignoreCancelled = true)
    public void onSelect(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND || event.getClickedBlock() == null) return;
        ItemStack item = event.getItem();
        if (item == null || item.getType() != Material.WOODEN_AXE) return;
        if (event.getAction() != Action.LEFT_CLICK_BLOCK && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        int point = event.getAction() == Action.LEFT_CLICK_BLOCK ? 1 : 2;
        plugin.selections().set(event.getPlayer().getUniqueId(), point, event.getClickedBlock().getLocation());
        event.getPlayer().sendMessage("§aMawiMinigames §8» §fPos" + point + " set: §e" + event.getClickedBlock().getX() + ", " + event.getClickedBlock().getY() + ", " + event.getClickedBlock().getZ());
        event.setCancelled(true);
    }
}
