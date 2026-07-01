package com.xen.dailyreward.manager;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CooldownManager {

    private final JavaPlugin plugin;
    private final File file;
    private final FileConfiguration config;
    private final Map<UUID, Long> lastClaimCache = new HashMap<>();
    private final long cooldownMillis;

    public CooldownManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "cooldowns.yml");
        if (!file.exists()) {
            plugin.getDataFolder().mkdirs();
            try {
                file.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Could not create cooldowns.yml: " + e.getMessage());
            }
        }
        this.config = YamlConfiguration.loadConfiguration(file);
        this.cooldownMillis = Duration.ofHours(
                plugin.getConfig().getLong("cooldown-hours", 24)
        ).toMillis();
    }


    public boolean canClaim(Player player) {
        return millisUntilNextClaim(player) <= 0;
    }


    public long millisUntilNextClaim(Player player) {
        long last = getLastClaim(player.getUniqueId());
        long elapsed = System.currentTimeMillis() - last;
        return cooldownMillis - elapsed;
    }

    public void recordClaim(Player player) {
        long now = System.currentTimeMillis();
        lastClaimCache.put(player.getUniqueId(), now);
        config.set(player.getUniqueId().toString(), now);
    }

    private long getLastClaim(UUID uuid) {
        if (lastClaimCache.containsKey(uuid)) {
            return lastClaimCache.get(uuid);
        }
        long fromFile = config.getLong(uuid.toString(), 0L);
        lastClaimCache.put(uuid, fromFile);
        return fromFile;
    }

    public void saveAll() {
        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save cooldowns.yml: " + e.getMessage());
        }
    }

    public static String formatDuration(long millis) {
        if (millis < 0) millis = 0;
        long totalSeconds = millis / 1000;
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        return String.format("%dh %dm %ds", hours, minutes, seconds);
    }
}
