package com.liuxingyu.liuverify;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;

import java.util.ArrayList;
import java.util.List;

public class LiuVerifyCommand implements TabExecutor {

    private final LiuVerify plugin;

    public LiuVerifyCommand(LiuVerify plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "reload":
                if (!sender.hasPermission("liuverify.reload")) {
                    sender.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                try {
                    plugin.reload();
                    sender.sendMessage(ChatColor.GREEN + "LiuVerify configuration reloaded!");
                } catch (IllegalStateException failure) {
                    plugin.getLogger().log(java.util.logging.Level.SEVERE, "Reload failed", failure);
                    sender.sendMessage(ChatColor.RED + "Could not reload verification data. Check the server log.");
                }
                break;
            case "clear":
                if (!sender.hasPermission("liuverify.admin")) {
                    sender.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                handleClearCommand(sender, args);
                break;
            case "help":
                sendHelp(sender);
                break;
            case "stats":
                if (!sender.hasPermission("liuverify.admin")) {
                    sender.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                int count = plugin.getDataManager().getVerifiedCount();
                sender.sendMessage(ChatColor.GREEN + "Verified players: " + ChatColor.YELLOW + count);
                break;
            default:
                sender.sendMessage(ChatColor.RED + "Unknown command! Use /liuverify help");
                break;
        }

        return true;
    }

    private void handleClearCommand(CommandSender sender, String[] args) {
        if (args.length == 1) {
            int count = plugin.getDataManager().getVerifiedCount();
            if (count == 0) {
                sender.sendMessage(ChatColor.YELLOW + "No verified players to clear.");
                return;
            }
            if (!plugin.getDataManager().clearAndSave()) {
                sender.sendMessage(ChatColor.RED + "Cleared in memory only. Check verified.yml before restarting.");
                return;
            }
            sender.sendMessage(ChatColor.GREEN + "Cleared all verified players data! (" + count + " players)");
            plugin.getLogger().info(sender.getName() + " cleared all verified players data.");
        } else if (args.length >= 2) {
            String playerName = args[1];
            OfflinePlayer target = Bukkit.getOfflinePlayer(playerName);
            
            if (target == null || target.getUniqueId() == null) {
                sender.sendMessage(ChatColor.RED + "Player not found: " + playerName);
                return;
            }

            if (!plugin.getDataManager().contains(target.getUniqueId())) {
                sender.sendMessage(ChatColor.YELLOW + "Player " + playerName + " is not in the verified list.");
                return;
            }

            if (!plugin.getDataManager().removeAndSave(target.getUniqueId())) {
                sender.sendMessage(ChatColor.RED + "Removed in memory only. Check verified.yml before restarting.");
                return;
            }
            sender.sendMessage(ChatColor.GREEN + "Removed " + playerName + " from verified players.");
            plugin.getLogger().info(sender.getName() + " removed " + playerName + " from verified players.");
        }
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(ChatColor.GOLD + "===== LiuVerify Help =====");
        sender.sendMessage(ChatColor.YELLOW + "/liuverify reload " + ChatColor.WHITE + "- Reload configuration");
        sender.sendMessage(ChatColor.YELLOW + "/liuverify clear " + ChatColor.WHITE + "- Clear all verified data");
        sender.sendMessage(ChatColor.YELLOW + "/liuverify clear <player> " + ChatColor.WHITE + "- Clear player's data");
        sender.sendMessage(ChatColor.YELLOW + "/liuverify stats " + ChatColor.WHITE + "- Show verified count");
        sender.sendMessage(ChatColor.YELLOW + "/liuverify help " + ChatColor.WHITE + "- Show this help");
        sender.sendMessage(ChatColor.GOLD + "=========================");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        if (args.length == 1) {
            String input = args[0].toLowerCase();
            if (sender.hasPermission("liuverify.reload") && "reload".startsWith(input)) {
                completions.add("reload");
            }
            if (sender.hasPermission("liuverify.admin") && "clear".startsWith(input)) {
                completions.add("clear");
            }
            if (sender.hasPermission("liuverify.admin") && "stats".startsWith(input)) {
                completions.add("stats");
            }
            if ("help".startsWith(input)) {
                completions.add("help");
            }
        } else if (args.length == 2 && args[0].equalsIgnoreCase("clear")
                && sender.hasPermission("liuverify.admin")) {
            String input = args[1].toLowerCase();
            for (OfflinePlayer player : Bukkit.getOfflinePlayers()) {
                String name = player.getName();
                if (name != null && name.toLowerCase().startsWith(input)) {
                    completions.add(name);
                }
            }
        }
        return completions;
    }
}
