package com.k3n0su.lifestealworld.commands;

import com.k3n0su.lifestealworld.managers.HeartManager;
import com.k3n0su.lifestealworld.managers.ItemManager;
import com.k3n0su.lifestealworld.managers.DataManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.*;

public class CommandManager implements CommandExecutor, TabCompleter {
    private final JavaPlugin plugin;
    private final HeartManager heartManager;
    private final ItemManager itemManager;
    private final DataManager dataManager;
    private YamlConfiguration messages;

    public CommandManager(JavaPlugin plugin, HeartManager heartManager, ItemManager itemManager, DataManager dataManager) {
        this.plugin = plugin;
        this.heartManager = heartManager;
        this.itemManager = itemManager;
        this.dataManager = dataManager;
        loadMessages();
        registerCommands();
    }

    private void loadMessages() {
        File messagesFile = new File(plugin.getDataFolder(), "messages.yml");
        messages = YamlConfiguration.loadConfiguration(messagesFile);
    }

    private void registerCommands() {
        plugin.getCommand("hearts").setExecutor(this);
        plugin.getCommand("hearts").setTabCompleter(this);
        plugin.getCommand("lifestealworld").setExecutor(this);
        plugin.getCommand("lifestealworld").setTabCompleter(this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("hearts")) {
            return handleHeartsCommand(sender, args);
        } else if (command.getName().equalsIgnoreCase("lifestealworld")) {
            return handleLifestealCommand(sender, args);
        }
        return false;
    }

    private boolean handleHeartsCommand(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command");
            return true;
        }

        if (args.length == 0) {
            int hearts = heartManager.getHearts(player);
            int max = heartManager.getMaximumHearts();
            player.sendMessage(createMessage("hearts.current")
                    .replace("{hearts}", String.valueOf(hearts))
                    .replace("{max}", String.valueOf(max)));
            return true;
        }

        if (args[0].equalsIgnoreCase("top")) {
            sendLeaderboard(player);
            return true;
        }

        if (args[0].equalsIgnoreCase("help")) {
            sendHeartsHelp(player);
            return true;
        }

        if (args[0].equalsIgnoreCase("withdraw")) {
            return handleWithdraw(player, args);
        }

        return false;
    }

    private boolean handleLifestealCommand(CommandSender sender, String[] args) {
        if (!sender.hasPermission("lifestealworld.admin")) {
            sender.sendMessage(createMessage("hearts.no-permission"));
            return true;
        }

        if (args.length == 0) {
            sendAdminHelp(sender);
            return true;
        }

        String subcommand = args[0].toLowerCase();

        switch (subcommand) {
            case "sethearts":
                return handleSetHearts(sender, args);
            case "addhearts":
                return handleAddHearts(sender, args);
            case "removehearts":
                return handleRemoveHearts(sender, args);
            case "giveheart":
                return handleGiveHeart(sender, args);
            case "reload":
                return handleReload(sender);
            case "info":
                return handleInfo(sender, args);
            default:
                sendAdminHelp(sender);
                return true;
        }
    }

    private boolean handleSetHearts(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("Usage: /lifestealworld sethearts <player> <amount>");
            return true;
        }

        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage(createMessage("hearts.player-not-found").replace("{player}", args[1]));
            return true;
        }

        try {
            int hearts = Integer.parseInt(args[2]);
            heartManager.setHearts(target, hearts);
            sender.sendMessage(createMessage("admin.hearts-set")
                    .replace("{player}", target.getName())
                    .replace("{hearts}", String.valueOf(hearts)));
            return true;
        } catch (NumberFormatException e) {
            sender.sendMessage("Invalid number: " + args[2]);
            return true;
        }
    }

    private boolean handleAddHearts(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("Usage: /lifestealworld addhearts <player> <amount>");
            return true;
        }

        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage(createMessage("hearts.player-not-found").replace("{player}", args[1]));
            return true;
        }

        try {
            int amount = Integer.parseInt(args[2]);
            int current = heartManager.getHearts(target);
            int newHearts = current + amount;
            heartManager.addHearts(target, amount);
            sender.sendMessage(createMessage("admin.hearts-added")
                    .replace("{player}", target.getName())
                    .replace("{amount}", String.valueOf(amount))
                    .replace("{hearts}", String.valueOf(newHearts)));
            return true;
        } catch (NumberFormatException e) {
            sender.sendMessage("Invalid number: " + args[2]);
            return true;
        }
    }

    private boolean handleRemoveHearts(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("Usage: /lifestealworld removehearts <player> <amount>");
            return true;
        }

        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage(createMessage("hearts.player-not-found").replace("{player}", args[1]));
            return true;
        }

        try {
            int amount = Integer.parseInt(args[2]);
            int current = heartManager.getHearts(target);
            int newHearts = current - amount;
            heartManager.removeHearts(target, amount);
            sender.sendMessage(createMessage("admin.hearts-removed")
                    .replace("{player}", target.getName())
                    .replace("{amount}", String.valueOf(amount))
                    .replace("{hearts}", String.valueOf(newHearts)));
            return true;
        } catch (NumberFormatException e) {
            sender.sendMessage("Invalid number: " + args[2]);
            return true;
        }
    }

    private boolean handleGiveHeart(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("Usage: /lifestealworld giveheart <player> <amount>");
            return true;
        }

        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage(createMessage("hearts.player-not-found").replace("{player}", args[1]));
            return true;
        }

        try {
            int amount = Integer.parseInt(args[2]);
            for (int i = 0; i < amount; i++) {
                target.getInventory().addItem(itemManager.createHeartItem());
            }
            sender.sendMessage(createMessage("admin.hearts-given")
                    .replace("{player}", target.getName())
                    .replace("{amount}", String.valueOf(amount)));
            return true;
        } catch (NumberFormatException e) {
            sender.sendMessage("Invalid number: " + args[2]);
            return true;
        }
    }

    private boolean handleReload(CommandSender sender) {
        loadMessages();
        dataManager.validateData();
        sender.sendMessage(createMessage("admin.plugin-reloaded"));
        return true;
    }

    private boolean handleInfo(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("Usage: /lifestealworld info <player>");
            return true;
        }

        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage(createMessage("hearts.player-not-found").replace("{player}", args[1]));
            return true;
        }

        int hearts = heartManager.getHearts(target);
        int max = heartManager.getMaximumHearts();
        sender.sendMessage(createMessage("admin.player-info")
                .replace("{player}", target.getName())
                .replace("{hearts}", String.valueOf(hearts))
                .replace("{max}", String.valueOf(max))
                .replace("{total-gained}", "0"));
        return true;
    }

    private void sendLeaderboard(Player player) {
        player.sendMessage(createMessage("leaderboard.title"));
        var top = dataManager.getTopPlayers(10);
        if (top.isEmpty()) {
            player.sendMessage(createMessage("leaderboard.no-data"));
            return;
        }
        for (int i = 0; i < top.size(); i++) {
            var entry = top.get(i);
            Player target = Bukkit.getPlayer(entry.getKey());
            String name = target != null ? target.getName() : dataManager.getPlayerName(entry.getKey());
            player.sendMessage(createMessage("leaderboard.entry")
                    .replace("{position}", String.valueOf(i + 1))
                    .replace("{player}", name)
                    .replace("{hearts}", String.valueOf(entry.getValue())));
        }
    }

    private boolean handleWithdraw(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage("Usage: /hearts withdraw <amount>");
            return true;
        }

        try {
            int amount = Integer.parseInt(args[1]);
            if (amount <= 0) {
                player.sendMessage(createMessage("withdraw.invalid-amount"));
                return true;
            }

            int currentHearts = heartManager.getHearts(player);
            int minimumHearts = heartManager.getMinimumHearts();
            int remainingHearts = currentHearts - amount;

            if (currentHearts < amount) {
                player.sendMessage(createMessage("withdraw.not-enough-hearts")
                        .replace("{hearts}", String.valueOf(currentHearts))
                        .replace("{amount}", String.valueOf(amount)));
                return true;
            }

            if (remainingHearts < minimumHearts) {
                player.sendMessage(createMessage("withdraw.would-go-below-minimum")
                        .replace("{min}", String.valueOf(minimumHearts))
                        .replace("{remaining}", String.valueOf(remainingHearts)));
                return true;
            }

            heartManager.removeHearts(player, amount);
            for (int i = 0; i < amount; i++) {
                player.getInventory().addItem(itemManager.createHeartItem());
            }

            player.sendMessage(createMessage("withdraw.success")
                    .replace("{amount}", String.valueOf(amount))
                    .replace("{hearts}", String.valueOf(remainingHearts)));
            return true;
        } catch (NumberFormatException e) {
            player.sendMessage("Invalid number: " + args[1]);
            return true;
        }
    }

    private void sendHeartsHelp(CommandSender sender) {
        sender.sendMessage(createMessage("commands.help"));
    }

    private void sendAdminHelp(CommandSender sender) {
        sender.sendMessage(createMessage("commands.admin-help"));
    }

    private String createMessage(String key) {
        String msg = messages.getString(key, "");
        String prefix = messages.getString("prefix", "&c[Lifesteal] &r");
        return (prefix + msg).replace("&", "§");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (command.getName().equalsIgnoreCase("hearts")) {
            if (args.length == 1) {
                completions.add("top");
                completions.add("help");
                completions.add("withdraw");
            }
        } else if (command.getName().equalsIgnoreCase("lifestealworld")) {
            if (!sender.hasPermission("lifestealworld.admin")) {
                return completions;
            }

            if (args.length == 1) {
                completions.addAll(Arrays.asList("sethearts", "addhearts", "removehearts", "giveheart", "reload", "info"));
            } else if (args.length == 2) {
                if (args[0].equalsIgnoreCase("sethearts") || args[0].equalsIgnoreCase("addhearts") ||
                    args[0].equalsIgnoreCase("removehearts") || args[0].equalsIgnoreCase("giveheart") ||
                    args[0].equalsIgnoreCase("info")) {
                    for (Player player : Bukkit.getOnlinePlayers()) {
                        completions.add(player.getName());
                    }
                }
            }
        }

        return completions;
    }
}
