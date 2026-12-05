package me.server.redeemcodes;

import org.bukkit.plugin.java.JavaPlugin;

public class RedeemCodes extends JavaPlugin {

    private static RedeemCodes instance;
    private CodeManager codeManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        Messages.init(this);
        codeManager = new CodeManager(this);
        codeManager.load();

        getCommand("redeem").setExecutor(new RedeemCommand(this));
        getCommand("redeemadmin").setExecutor(new RedeemAdminCommand(this));
        getCommand("redeemadmin").setTabCompleter(new RedeemAdminTabCompleter(this));

        getLogger().info("RedeemCodes завантажено!");
    }

    @Override
    public void onDisable() {
        if (codeManager != null) codeManager.save();
        getLogger().info("RedeemCodes вимкнено.");
    }

    public static RedeemCodes getInstance() { return instance; }
    public CodeManager getCodeManager() { return codeManager; }
}
