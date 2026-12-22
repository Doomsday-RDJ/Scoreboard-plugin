package com.grandsmp.scoreboard;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class GrandSMPScoreboard extends JavaPlugin implements Listener {

    private ScoreboardManager scoreboardManager;
    private int keyallRemaining;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.keyallRemaining = getConfig().getInt("keyall-seconds", 900);
        this.scoreboardManager = new ScoreboardManager(this);

        Bukkit.getPluginManager().registerEvents(this, this);

        for (Player player : Bukkit.getOnlinePlayers()) {
            scoreboardManager.createScoreboard(player);
        }

        long interval = getConfig().getLong("update-interval", 20L);
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            handleKeyallTimer();
            for (Player player : Bukkit.getOnlinePlayers()) {
                scoreboardManager.updateScoreboard(player);
            }
        }, 20L, interval);

        getLogger().info("GrandSMPScoreboard enabled!");
    }

    private void handleKeyallTimer() {
        if (keyallRemaining <= 0) {
            String cmd = getConfig().getString("keyall-command", "");
            if (cmd != null && !cmd.isEmpty()) {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
            }
            keyallRemaining = getConfig().getInt("keyall-seconds", 900);
        } else {
            keyallRemaining--;
        }
    }

    public String getFormattedKeyall() {
        int m = keyallRemaining / 60;
        int s = keyallRemaining % 60;
        return m + "m " + s + "s";
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        scoreboardManager.createScoreboard(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        scoreboardManager.removeScoreboard(event.getPlayer());
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage("§eUsage: /gsb <reload|toggle>");
            return true;
        }
        if (args[0].equalsIgnoreCase("reload") && sender.hasPermission("grandsmp.scoreboard")) {
            reloadConfig();
            for (Player player : Bukkit.getOnlinePlayers()) {
                scoreboardManager.createScoreboard(player);
            }
            sender.sendMessage("§aGrandSMP Scoreboard reloaded!");
            return true;
        }
        if (args[0].equalsIgnoreCase("toggle") && sender instanceof Player player) {
            scoreboardManager.toggleScoreboard(player);
            return true;
        }
        return true;
    }
}
