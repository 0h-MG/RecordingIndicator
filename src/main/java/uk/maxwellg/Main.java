package uk.maxwellg;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import uk.maxwellg.command.*;
import uk.maxwellg.utils.*;
import me.clip.placeholderapi.*;
import me.clip.placeholderapi.PlaceholderHook;

import static me.clip.placeholderapi.PlaceholderAPI.registerPlaceholderHook;

public final class Main extends JavaPlugin {
    private static Main instance;
    private PermissionManager permissionManager;

    @Override
    public void onEnable() {
        instance = this;

        super.onEnable();

        saveDefaultConfig();

        permissionManager = new PermissionManager(this);
        getServer().getPluginManager().registerEvents(permissionManager, this);

        permissionManager.refreshAll();

        // Commands

        LiveCommand LiveCMD = new LiveCommand(this);
        getCommand("live").setExecutor(LiveCMD);
        getCommand("live").setTabCompleter(LiveCMD);

        RecordingCommand RecCMD = new RecordingCommand(this);
        getCommand("recording").setExecutor(RecCMD);
        getCommand("recording").setTabCompleter(RecCMD);

        RiCommand RiCMD = new RiCommand(this);
        getCommand("recordingindicator").setExecutor(RiCMD);
        getCommand("recordingindicator").setTabCompleter(RiCMD);

        new Placeholders(this).register();
    }


    public void reloadPlugin() {
        reloadConfig();
    }

    @Override
    public void onDisable() {
        saveConfig();
    }

    public PermissionManager getPermissionManager() {
        return permissionManager;
    }

    public static Main getInstance() {
        return instance;
    }
}
