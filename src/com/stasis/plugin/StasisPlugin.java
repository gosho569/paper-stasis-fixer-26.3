package com.stasis.plugin;

import org.bukkit.plugin.java.JavaPlugin;

public class StasisPlugin extends JavaPlugin {
    private BobberEntityManager bobberManager;

    @Override
    public void onEnable() {
        bobberManager = new BobberEntityManager(this);
        bobberManager.loadData();
        getServer().getPluginManager().registerEvents(new StasisListener(this), this);
        getServer().getScheduler().runTaskTimer(this, bobberManager::tick, 1L, 1L);
        getLogger().info("StasisPlugin enabled.");
    }

    @Override
    public void onDisable() {
        if (bobberManager != null) bobberManager.clearAll();
        getLogger().info("StasisPlugin disabled.");
    }

    public BobberEntityManager getBobberManager() {
        return bobberManager;
    }
}
