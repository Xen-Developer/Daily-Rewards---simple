package com.xen.dailyreward;

import com.xen.dailyreward.command.DailyRewardCommand;
import com.xen.dailyreward.hook.VaultHook;
import com.xen.dailyreward.manager.CooldownManager;
import org.bukkit.plugin.java.JavaPlugin;

/*
 Made By Xen_ ._.
 */
public final class DailyReward extends JavaPlugin {

    private VaultHook vaultHook;
    private CooldownManager cooldownManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.vaultHook = new VaultHook(this);
        if (!vaultHook.setup()) {
            getLogger().severe("Vault economy provider not found! Disabling DailyReward.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        this.cooldownManager = new CooldownManager(this);

        DailyRewardCommand commandExecutor = new DailyRewardCommand(this, vaultHook, cooldownManager);
        getCommand("dailyreward").setExecutor(commandExecutor);
        getCommand("dailyreward").setTabCompleter(commandExecutor);

        getLogger().info("DailyReward enabled, hooked into Vault provider: " + vaultHook.getEconomyName());
    }

    @Override
    public void onDisable() {
        if (cooldownManager != null) {
            cooldownManager.saveAll();
        }
        getLogger().info("DailyReward disabled.");
    }

    public VaultHook getVaultHook() {
        return vaultHook;
    }

    public CooldownManager getCooldownManager() {
        return cooldownManager;
    }
}
