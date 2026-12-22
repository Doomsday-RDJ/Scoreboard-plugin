package com.grandsmp.scoreboard;

import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.*;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ScoreboardManager {

    private static final Pattern HEX_PATTERN = Pattern.compile("&#([A-Fa-f0-9]{6})");
    private final GrandSMPScoreboard plugin;
    private final Set<UUID> hiddenPlayers = new HashSet<>();
    private final String[] entries = {
        "§0", "§1", "§2", "§3", "§4", "§5", "§6", "§7",
        "§8", "§9", "§a", "§b", "§c", "§d", "§e"
    };

    public ScoreboardManager(GrandSMPScoreboard plugin) {
        this.plugin = plugin;
    }

    public void createScoreboard(Player player) {
        if (hiddenPlayers.contains(player.getUniqueId())) return;

        Scoreboard board = Bukkit.getScoreboardManager().getNewScoreboard();
        String title = colorize(plugin.getConfig().getString("title", "GrandSMP"));
        Objective obj = board.registerNewObjective("grandsmp", Criteria.DUMMY, title);
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);

        List<String> lines = plugin.getConfig().getStringList("lines");
        int size = Math.min(lines.size(), 15);

        for (int i = 0; i < size; i++) {
            Team team = board.registerNewTeam("line_" + i);
            String entry = entries[i];
            team.addEntry(entry);
            obj.getScore(entry).setScore(size - i);
        }

        player.setScoreboard(board);
        updateScoreboard(player);
    }

    public void updateScoreboard(Player player) {
        if (hiddenPlayers.contains(player.getUniqueId())) return;

        Scoreboard board = player.getScoreboard();
        if (board.getObjective("grandsmp") == null) {
            createScoreboard(player);
            return;
        }

        List<String> lines = plugin.getConfig().getStringList("lines");
        int size = Math.min(lines.size(), 15);
        boolean hasPapi = Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI");

        for (int i = 0; i < size; i++) {
            Team team = board.getTeam("line_" + i);
            if (team == null) continue;

            String line = lines.get(i)
                    .replace("%keyall%", plugin.getFormattedKeyall())
                    .replace("%playtime%", formatPlaytime(player))
                    .replace("%ping%", String.valueOf(player.getPing()))
                    .replace("%region%", plugin.getConfig().getString("region", "Asia"))
                    .replace("%kills%", String.valueOf(player.getStatistic(Statistic.PLAYER_KILLS)))
                    .replace("%deaths%", String.valueOf(player.getStatistic(Statistic.DEATHS)));

            if (hasPapi) {
                line = PlaceholderAPI.setPlaceholders(player, line);
            }

            team.setPrefix(colorize(line));
        }
    }

    public void removeScoreboard(Player player) {
        hiddenPlayers.remove(player.getUniqueId());
    }

    public void toggleScoreboard(Player player) {
        if (hiddenPlayers.remove(player.getUniqueId())) {
            createScoreboard(player);
            player.sendMessage("§aScoreboard enabled.");
        } else {
            hiddenPlayers.add(player.getUniqueId());
            player.setScoreboard(Bukkit.getScoreboardManager().getNewScoreboard());
            player.sendMessage("§cScoreboard hidden.");
        }
    }

    private String formatPlaytime(Player player) {
        int ticks = player.getStatistic(Statistic.PLAY_ONE_MINUTE);
        long totalMinutes = ticks / (20L * 60L);
        long hours = totalMinutes / 60;
        long minutes = totalMinutes % 60;
        return hours + "h " + minutes + "m";
    }

    private String colorize(String text) {
        Matcher matcher = HEX_PATTERN.matcher(text);
        StringBuffer buffer = new StringBuffer();
        while (matcher.find()) {
            String hex = matcher.group(1);
            StringBuilder replacement = new StringBuilder("§x");
            for (char c : hex.toCharArray()) {
                replacement.append('§').append(c);
            }
            matcher.appendReplacement(buffer, replacement.toString());
        }
        matcher.appendTail(buffer);
        return ChatColor.translateAlternateColorCodes('&', buffer.toString());
    }
}
