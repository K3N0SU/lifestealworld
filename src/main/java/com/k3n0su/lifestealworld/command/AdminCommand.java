package com.k3n0su.lifestealworld.command;

import com.k3n0su.lifestealworld.config.Messages;
import com.k3n0su.lifestealworld.data.DataManager;
import com.k3n0su.lifestealworld.data.PlayerRecord;
import com.k3n0su.lifestealworld.heart.HeartService;
import com.k3n0su.lifestealworld.item.HeartItems;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.UUID;

public final class AdminCommand implements TabExecutor {

    public static final String PERMISSION = "lifestealworld.admin";
    private static final List<String> SUBCOMMANDS = List.of("sethearts", "addhearts", "removehearts", "giveheart", "info", "reload");
    private static final Set<String> PLAYER_SUBCOMMANDS = Set.of("sethearts", "addhearts", "removehearts", "giveheart", "info");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
            .withZone(ZoneId.systemDefault());

    private final HeartService hearts;
    private final DataManager data;
    private final HeartItems items;
    private final Messages messages;
    private final Runnable reloader;

    public AdminCommand(HeartService hearts, DataManager data, HeartItems items, Messages messages, Runnable reloader) {
        this.hearts = hearts;
        this.data = data;
        this.items = items;
        this.messages = messages;
        this.reloader = reloader;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission(PERMISSION)) {
            messages.send(sender, "hearts.no-permission");
            return true;
        }
        if (args.length == 0) {
            messages.sendPlain(sender, "commands.admin-help");
            return true;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "sethearts" -> modify(sender, args, sub, 0);
            case "addhearts", "removehearts" -> modify(sender, args, sub, 1);
            case "giveheart" -> giveHeart(sender, args);
            case "info" -> info(sender, args);
            case "reload" -> {
                reloader.run();
                messages.send(sender, "admin.plugin-reloaded");
            }
            default -> messages.sendPlain(sender, "commands.admin-help");
        }
        return true;
    }

    private void modify(CommandSender sender, String[] args, String sub, int minAmount) {
        if (args.length < 3) {
            messages.send(sender, "general.usage", "usage", "/lifestealworld " + sub + " <player> <amount>");
            return;
        }
        Optional<UUID> target = resolve(args[1]);
        if (target.isEmpty()) {
            messages.send(sender, "hearts.player-not-found", "player", args[1]);
            return;
        }
        OptionalInt parsed = Arguments.parseAmount(args[2], minAmount, Arguments.MAX_AMOUNT);
        if (parsed.isEmpty()) {
            messages.send(sender, "general.invalid-number", "input", args[2]);
            return;
        }
        UUID uuid = target.get();
        int amount = parsed.getAsInt();
        OptionalInt result = switch (sub) {
            case "sethearts" -> hearts.setHearts(uuid, amount);
            case "addhearts" -> hearts.addHearts(uuid, amount);
            default -> hearts.addHearts(uuid, -amount);
        };
        if (result.isEmpty()) {
            messages.send(sender, "hearts.player-not-found", "player", args[1]);
            return;
        }
        String name = nameOf(uuid, args[1]);
        String key = switch (sub) {
            case "sethearts" -> "admin.hearts-set";
            case "addhearts" -> "admin.hearts-added";
            default -> "admin.hearts-removed";
        };
        messages.send(sender, key, "player", name, "amount", String.valueOf(amount),
                "hearts", String.valueOf(result.getAsInt()));
    }

    private void giveHeart(CommandSender sender, String[] args) {
        if (args.length < 2) {
            messages.send(sender, "general.usage", "usage", "/lifestealworld giveheart <player> [amount]");
            return;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            messages.send(sender, "hearts.player-not-found", "player", args[1]);
            return;
        }
        int amount = 1;
        if (args.length >= 3) {
            OptionalInt parsed = Arguments.parseAmount(args[2], 1, 64 * 36);
            if (parsed.isEmpty()) {
                messages.send(sender, "general.invalid-number", "input", args[2]);
                return;
            }
            amount = parsed.getAsInt();
        }
        HeartsCommand.give(target, items.createStacks(amount));
        messages.send(sender, "admin.hearts-given", "player", target.getName(), "amount", String.valueOf(amount));
    }

    private void info(CommandSender sender, String[] args) {
        if (args.length < 2) {
            messages.send(sender, "general.usage", "usage", "/lifestealworld info <player>");
            return;
        }
        Optional<UUID> target = resolve(args[1]);
        Optional<PlayerRecord> record = target.flatMap(hearts::record);
        if (record.isEmpty()) {
            messages.send(sender, "hearts.player-not-found", "player", args[1]);
            return;
        }
        PlayerRecord found = record.get();
        boolean online = Bukkit.getPlayer(target.get()) != null;
        String lastSeen;
        if (online) {
            lastSeen = messages.raw("admin.online");
        } else if (found.lastSeen() > 0) {
            lastSeen = TIME_FORMAT.format(Instant.ofEpochMilli(found.lastSeen()));
        } else {
            lastSeen = messages.raw("admin.never");
        }
        messages.sendPlain(sender, "admin.player-info",
                "player", found.name(),
                "uuid", target.get().toString(),
                "hearts", String.valueOf(hearts.rules().clamp(found.hearts())),
                "max", String.valueOf(hearts.rules().maximum()),
                "last-seen", lastSeen);
    }

    private Optional<UUID> resolve(String name) {
        Player online = Bukkit.getPlayerExact(name);
        if (online != null) {
            hearts.track(online);
            return Optional.of(online.getUniqueId());
        }
        return data.findByName(name);
    }

    private String nameOf(UUID uuid, String fallback) {
        return hearts.record(uuid).map(PlayerRecord::name).orElse(fallback);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission(PERMISSION)) {
            return List.of();
        }
        if (args.length == 1) {
            return Arguments.matching(args[0], SUBCOMMANDS);
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        if (args.length == 2 && PLAYER_SUBCOMMANDS.contains(sub)) {
            Set<String> names = new LinkedHashSet<>();
            for (Player player : Bukkit.getOnlinePlayers()) {
                names.add(player.getName());
            }
            if (!sub.equals("giveheart")) {
                names.addAll(data.knownNames());
            }
            return Arguments.matching(args[1], new ArrayList<>(names));
        }
        if (args.length == 3 && PLAYER_SUBCOMMANDS.contains(sub) && !sub.equals("info")) {
            return Arguments.matching(args[2], List.of("1", "5", "10"));
        }
        return List.of();
    }
}
