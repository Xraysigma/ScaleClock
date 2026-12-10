/*
 * ScaleClock
 * Copyright (C) 2026 TwojNick
 *
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * This library is free software; you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License version 3 only,
 * as published by the Free Software Foundation.
 */
package spokoplay.pl.scaleClock;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public final class ScaleClock extends JavaPlugin implements Listener {

    private static final String PERMISSION = "scaleclock.admin";
    private static final double STEP = 0.25;
    private static final double MIN_SCALE = 0.1;
    private static final double MAX_SCALE = 10.0;

    private NamespacedKey clockKey;

    @Override
    public void onEnable() {
        clockKey = new NamespacedKey(this, "scale_clock");
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("ScaleClock enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("ScaleClock disabled!");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }
        if (!player.hasPermission(PERMISSION)) {
            player.sendMessage(Component.text("You don't have permission to do that.", NamedTextColor.RED));
            return true;
        }
        player.getInventory().addItem(createClock());
        player.sendMessage(Component.text("You received the Scale Clock!", NamedTextColor.GREEN));
        return true;
    }

    private ItemStack createClock() {
        ItemStack item = new ItemStack(Material.CLOCK);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("Scale Clock", NamedTextColor.GOLD)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(
                Component.text("Right click - grow", NamedTextColor.GREEN)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("Left click - shrink", NamedTextColor.RED)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("Shift + Right click - reset", NamedTextColor.YELLOW)
                        .decoration(TextDecoration.ITALIC, false)
        ));
        meta.getPersistentDataContainer().set(clockKey, PersistentDataType.BYTE, (byte) 1);
        item.setItemMeta(meta);
        return item;
    }

    private boolean isScaleClock(ItemStack item) {
        if (item == null || item.getType() != Material.CLOCK || !item.hasItemMeta()) {
            return false;
        }
        return item.getItemMeta().getPersistentDataContainer().has(clockKey, PersistentDataType.BYTE);
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;

        Player player = event.getPlayer();
        if (!isScaleClock(event.getItem())) return;

        event.setCancelled(true);

        if (!player.hasPermission(PERMISSION)) {
            player.sendMessage(Component.text("You don't have permission to use this clock.", NamedTextColor.RED));
            return;
        }

        AttributeInstance scale = player.getAttribute(Attribute.GENERIC_SCALE);
        if (scale == null) return;

        Action action = event.getAction();
        double current = scale.getBaseValue();
        double newValue;

        if (action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) {
            if (player.isSneaking()) {
                newValue = 1.0;
            } else {
                newValue = Math.min(MAX_SCALE, current + STEP);
            }
        } else if (action == Action.LEFT_CLICK_AIR || action == Action.LEFT_CLICK_BLOCK) {
            newValue = Math.max(MIN_SCALE, current - STEP);
        } else {
            return;
        }

        scale.setBaseValue(newValue);
        player.sendActionBar(Component.text(
                String.format("Size: x%.2f", newValue), NamedTextColor.AQUA));
    }
}