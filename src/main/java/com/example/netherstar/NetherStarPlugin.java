package com.example.netherstar;

import org.bukkit.plugin.java.JavaPlugin;

public class NetherStarPlugin extends JavaPlugin {

    private VanishManager vanishManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        vanishManager = new VanishManager(this);
        getServer().getPluginManager().registerEvents(new NetherStarListener(this), this);

        getLogger().info("NetherStarVanish aktif!");
    }

    public VanishManager getVanishManager() {
        return vanishManager;
    }
}
