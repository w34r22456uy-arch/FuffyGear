package com.fuffy.fuffygear;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.LinkedHashMap;

public final class FuffyGear extends JavaPlugin implements Listener, TabExecutor {
    private NamespacedKey gearKey;
    private final Map<String, Gear> gears = new LinkedHashMap<>();

    private record Gear(Material material, String displayName, String ability) {}

    @Override
    public void onEnable() {
        gearKey = new NamespacedKey(this, "custom_gear");
        registerGears();
        getServer().getPluginManager().registerEvents(this, this);
        if (getCommand("fuffygear") != null) getCommand("fuffygear").setExecutor(this);
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (isCustom(player.getInventory().getHelmet(), "helmet"))
                    player.addPotionEffect(new PotionEffect(PotionEffectType.WATER_BREATHING, 40, 0, true, false, false));
                if (isCustom(player.getInventory().getChestplate(), "chestplate"))
                    player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 40, 1, true, false, false));
                if (isCustom(player.getInventory().getLeggings(), "leggings"))
                    player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 40, 1, true, false, false));
            }
        }, 0L, 20L);
        getLogger().info("FuffyGear enabled with " + gears.size() + " custom items.");
    }

    private void registerGears() {
        // Armor abilities
        add("helmet", Material.NETHERITE_HELMET, "§bTidal Crown", "Water Breathing while equipped");
        add("chestplate", Material.NETHERITE_CHESTPLATE, "§cTitan Chestplate", "Strength II while equipped");
        add("leggings", Material.NETHERITE_LEGGINGS, "§aWindrunner Leggings", "Speed II while equipped");
        add("boots", Material.NETHERITE_BOOTS, "§eFeatherfall Boots", "No fall damage while equipped");

        // Tools and weapons (no hoes or shovels)
        add("sword", Material.NETHERITE_SWORD, "§6Fuffy Blade", "Custom netherite sword");
        add("axe", Material.NETHERITE_AXE, "§6Fuffy Cleaver", "Custom netherite axe");
        add("pickaxe", Material.NETHERITE_PICKAXE, "§bFuffy Miner", "Custom netherite pickaxe");
        add("bow", Material.BOW, "§dFuffy Longbow", "Custom bow");
        add("crossbow", Material.CROSSBOW, "§dFuffy Repeater", "Custom crossbow");
        add("mace", Material.MACE, "§5Fuffy Maul", "Custom mace");
        add("trident", Material.TRIDENT, "§3Fuffy Tidecaller", "Custom trident");
        add("spear", Material.NETHERITE_SPEAR, "§cFuffy Spear", "Custom netherite spear");
    }

    private void add(String id, Material material, String name, String ability) {
        gears.put(id, new Gear(material, name, ability));
    }

    private ItemStack createGear(String id) {
        Gear gear = gears.get(id);
        if (gear == null) return null;
        ItemStack item = new ItemStack(gear.material());
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(gear.displayName());
            meta.setLore(Arrays.asList("§8FuffyGear", "§7" + gear.ability(), "", "§8Custom item"));
            meta.getPersistentDataContainer().set(gearKey, PersistentDataType.STRING, id);
            item.setItemMeta(meta);
        }
        return item;
    }

    private boolean isCustom(ItemStack item, String id) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) return false;
        String stored = item.getItemMeta().getPersistentDataContainer().get(gearKey, PersistentDataType.STRING);
        return id.equals(stored);
    }

    @EventHandler
    public void onFallDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (event.getCause() != EntityDamageEvent.DamageCause.FALL) return;
        if (isCustom(player.getInventory().getBoots(), "boots")) event.setCancelled(true);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            sender.sendMessage("§6FuffyGear commands:");
            sender.sendMessage("§e/fuffygear list");
            sender.sendMessage("§e/fuffygear give <player> <item>");
            sender.sendMessage("§7Items: " + String.join(", ", gears.keySet()));
            return true;
        }
        if (args[0].equalsIgnoreCase("list")) {
            sender.sendMessage("§6FuffyGear items: §f" + String.join(", ", gears.keySet()));
            return true;
        }
        if (args[0].equalsIgnoreCase("give")) {
            if (!sender.hasPermission("fuffygear.admin")) {
                sender.sendMessage("§cYou don't have permission.");
                return true;
            }
            if (args.length < 3) {
                sender.sendMessage("§cUsage: /fuffygear give <player> <item>");
                return true;
            }
            Player target = Bukkit.getPlayerExact(args[1]);
            String id = args[2].toLowerCase(Locale.ROOT);
            ItemStack item = createGear(id);
            if (target == null) {
                sender.sendMessage("§cThat player must be online.");
                return true;
            }
            if (item == null) {
                sender.sendMessage("§cUnknown item. Use /fuffygear list.");
                return true;
            }
            target.getInventory().addItem(item).values().forEach(left -> target.getWorld().dropItemNaturally(target.getLocation(), left));
            sender.sendMessage("§aGave " + id + " to " + target.getName() + ".");
            if (sender != target) target.sendMessage("§aYou received " + item.getItemMeta().getDisplayName() + "§a!");
            return true;
        }
        sender.sendMessage("§cUnknown subcommand. Use /fuffygear help.");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return partial(args[0], Arrays.asList("give", "list", "help"));
        if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
            List<String> names = new ArrayList<>();
            for (Player player : Bukkit.getOnlinePlayers()) names.add(player.getName());
            return partial(args[1], names);
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("give")) return partial(args[2], new ArrayList<>(gears.keySet()));
        return Collections.emptyList();
    }

    private List<String> partial(String token, List<String> options) {
        String lower = token.toLowerCase(Locale.ROOT);
        return options.stream().filter(s -> s.toLowerCase(Locale.ROOT).startsWith(lower)).toList();
    }
}
