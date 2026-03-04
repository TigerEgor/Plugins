package ru.example.anvilstatecontrol;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public final class AnvilStateControlPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("AnvilStateControl enabled.");
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAnvilInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        Block clicked = event.getClickedBlock();
        if (clicked == null || !isAnvil(clicked.getType())) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack heldItem = player.getInventory().getItemInMainHand();
        Material heldType = heldItem.getType();

        if (heldType == Material.IRON_INGOT) {
            Material repaired = repairOneStage(clicked.getType());
            if (repaired != clicked.getType()) {
                clicked.setType(repaired, true);
            }

            consumeOne(heldItem);
            event.setCancelled(true);
            return;
        }

        if (heldType == Material.OBSIDIAN) {
            Material damaged = damageOneStage(clicked.getType());
            if (damaged != clicked.getType()) {
                clicked.setType(damaged, true);
            }

            event.setCancelled(true);
        }
    }

    private boolean isAnvil(Material material) {
        return material == Material.ANVIL
                || material == Material.CHIPPED_ANVIL
                || material == Material.DAMAGED_ANVIL;
    }

    private Material repairOneStage(Material material) {
        if (material == Material.DAMAGED_ANVIL) {
            return Material.CHIPPED_ANVIL;
        }

        if (material == Material.CHIPPED_ANVIL) {
            return Material.ANVIL;
        }

        return material;
    }

    private Material damageOneStage(Material material) {
        if (material == Material.ANVIL) {
            return Material.CHIPPED_ANVIL;
        }

        if (material == Material.CHIPPED_ANVIL) {
            return Material.DAMAGED_ANVIL;
        }

        return material;
    }

    private void consumeOne(ItemStack stack) {
        int amount = stack.getAmount();
        if (amount <= 1) {
            stack.setAmount(0);
            return;
        }

        stack.setAmount(amount - 1);
    }
}
