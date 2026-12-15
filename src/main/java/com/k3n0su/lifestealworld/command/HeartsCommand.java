package com.k3n0su.lifestealworld.command;

import com.k3n0su.lifestealworld.config.Messages;
import com.k3n0su.lifestealworld.data.DataManager;
import com.k3n0su.lifestealworld.data.PlayerRecord;
import com.k3n0su.lifestealworld.heart.HeartRules;
import com.k3n0su.lifestealworld.heart.HeartService;
import com.k3n0su.lifestealworld.item.HeartItems;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.OptionalInt;
import java.util.UUID;

public final class HeartsCommand implements TabExecutor {

    public static final String WITHDRAW_PERMISSION = "lifestealworld.withdraw";
    private static final int LEADERBOARD_SIZE = 10;

    private final HeartService hearts;
    private final DataManager data;
    private final HeartItems items;
    private final Messages messages;

    public HeartsCommand(HeartService hearts, DataManager data, HeartItems items, Messages messages) {
        this.hearts = hearts;
        this.data = data;
        this.items = items;
        this.messages = messages;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (!(sender instanceof Player player)) {
                messages.send(sender, "general.players-only");
                return true;
            }
            hearts.track(player);
            messages.send(player, "hearts.current",
                    "hearts", String.valueOf(hearts.hearts(player.getUniqueId())),
                    "max", String.valueOf(hearts.rules().maximum()));
            return true;
        }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "top" -> sendLeaderboard(sender);
            case "withdraw" -> withdraw(sender, args);
            default -> messages.sendPlain(sender, "commands.help");
        }
        return true;
    }

    private void sendLeaderboard(CommandSender sender) {
        messages.sendPlain(sender, "leaderboard.title");
        List<Map.Entry<UUID, PlayerRecord>> top = data.top(LEADERBOARD_SIZE);
        if (top.isEmpty()) {
            messages.sendPlain(sender, "leaderboard.no-data");
            return;
        }
        int position = 1;
        for (Map.Entry<UUID, PlayerRecord> entry : top) {
            messages.sendPlain(sender, "leaderboard.entry",
                    "position", String.valueOf(position++),
                    "player", entry.getValue().name(),
                    "hearts", String.valueOf(hearts.rules().clamp(entry.getValue().hearts())));
        }
    }

    private void withdraw(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            messages.send(sender, "general.players-only");
            return;
        }
        if (!player.hasPermission(WITHDRAW_PERMISSION)) {
            messages.send(player, "hearts.no-permission");
            return;
        }
        if (args.length < 2) {
            messages.send(player, "general.usage", "usage", "/hearts withdraw <amount>");
            return;
        }
        OptionalInt parsed = Arguments.parseAmount(args[1], 1, Arguments.MAX_AMOUNT);
        if (parsed.isEmpty()) {
            messages.send(player, "withdraw.invalid-amount");
            return;
        }
        int amount = parsed.getAsInt();
        hearts.track(player);
        HeartRules rules = hearts.rules();
        int current = hearts.hearts(player.getUniqueId());
        if (amount > current) {
            messages.send(player, "withdraw.not-enough-hearts",
                    "hearts", String.valueOf(current), "amount", String.valueOf(amount));
            return;
        }
        if (!hearts.withdraw(player.getUniqueId(), amount)) {
            messages.send(player, "withdraw.would-go-below-minimum",
                    "min", String.valueOf(rules.minimum()), "remaining", String.valueOf(current - amount));
            return;
        }
        boolean dropped = give(player, items.createStacks(amount));
        messages.send(player, "withdraw.success",
                "amount", String.valueOf(amount), "hearts", String.valueOf(hearts.hearts(player.getUniqueId())));
        if (dropped) {
            messages.send(player, "withdraw.inventory-full");
        }
    }

    static boolean give(Player player, List<ItemStack> stacks) {
        Map<Integer, ItemStack> leftover = player.getInventory().addItem(stacks.toArray(new ItemStack[0]));
        for (ItemStack rest : leftover.values()) {
            player.getWorld().dropItem(player.getLocation(), rest, item -> item.setOwner(player.getUniqueId()));
        }
        return !leftover.isEmpty();
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> options = new ArrayList<>(List.of("top", "help"));
            if (sender.hasPermission(WITHDRAW_PERMISSION)) {
                options.add("withdraw");
            }
            return Arguments.matching(args[0], options);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("withdraw") && sender instanceof Player player) {
            int available = hearts.rules().withdrawable(hearts.hearts(player.getUniqueId()));
            if (available > 0) {
                return Arguments.matching(args[1], List.of("1", String.valueOf(available)).stream().distinct().toList());
            }
        }
        return List.of();
    }
}
