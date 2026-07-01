package com.xen.dailyreward.command;

import com.xen.dailyreward.hook.VaultHook;
import com.xen.dailyreward.manager.CooldownManager;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Collections;
import java.util.List;

public class DailyRewardCommand implements CommandExecutor, TabCompleter {

    private final JavaPlugin plugin;
    private final VaultHook vaultHook;
    private final CooldownManager cooldownManager;

    public DailyRewardCommand(JavaPlugin plugin, VaultHook vaultHook, CooldownManager cooldownManager) {
        this.plugin = plugin;
        this.vaultHook = vaultHook;
        this.cooldownManager = cooldownManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can claim daily rewards.");
            return true;
        }

        Player player = (Player) sender;

        if (args.length > 0 && args[0].equalsIgnoreCase("info")) {
            sendInfo(player);
            return true;
        }

        if (!cooldownManager.canClaim(player)) {
            long remaining = cooldownManager.millisUntilNextClaim(player);
            String msg = plugin.getConfig().getString("messages.on-cooldown",
                    "&cYou already claimed your reward. Try again in &e%time%&c.");
            player.sendMessage(colorize(msg.replace("%time%", CooldownManager.formatDuration(remaining))));
            return true;
        }

        double amount = plugin.getConfig().getDouble("reward-amount", 100.0);
        vaultHook.deposit(player, amount);
        cooldownManager.recordClaim(player);

        String claimed = plugin.getConfig().getString("messages.claimed",
                "&aYou claimed your daily reward of &e%amount%&a!");
        player.sendMessage(colorize(claimed.replace("%amount%", vaultHook.format(amount))));
        return true;
    }

    private void sendInfo(Player player) {
        if (cooldownManager.canClaim(player)) {
            player.sendMessage(colorize("&aYour daily reward is ready to claim! Use &e/dailyreward"));
        } else {
            long remaining = cooldownManager.millisUntilNextClaim(player);
            player.sendMessage(colorize("&7Next reward available in &e" + CooldownManager.formatDuration(remaining)));
        }
    }

    private String colorize(String msg) {
        return ChatColor.translateAlternateColorCodes('&', msg);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return Collections.singletonList("info");
        }
        return Collections.emptyList();
    }
}
