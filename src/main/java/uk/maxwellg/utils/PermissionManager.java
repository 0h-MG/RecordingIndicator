package uk.maxwellg.utils;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.user.User;
import net.luckperms.api.node.Node;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class PermissionManager implements Listener {

    private final Plugin plugin;
    private final LuckPerms luckPerms;

    public PermissionManager(Plugin plugin) {
        this.plugin = plugin;
        this.luckPerms = LuckPermsProvider.get();
    }

    public void update(OfflinePlayer offlinePlayer, String value) {
        UUID uuid = offlinePlayer.getUniqueId();

        final boolean restricted =
            plugin.getConfig().getBoolean("permissions.enabled", true)
            && value != null
            && plugin.getConfig().getStringList("permissions.disabled-while")
                    .stream()
                    .anyMatch(v -> v.equalsIgnoreCase(value));

        List<String> permissions = plugin.getConfig().getStringList(
                "permissions.disabled-permissions"
        );

        luckPerms.getUserManager().modifyUser(uuid, user -> {
            for (String permission : permissions) {
                Node node = Node.builder(permission)
                        .value(false)
                        .build();
        
                if (restricted) {
                    user.data().add(node);
                } else {
                    user.data().remove(node);
                }
            }
        }).whenComplete((result, ex) -> {
            if (ex != null) {
                plugin.getLogger().severe(
                        "Failed to update LuckPerms permissions for "
                                + uuid + ": " + ex.getMessage()
                );
                return;
            }
        
            luckPerms.getUserManager().loadUser(uuid).thenAccept(user -> {
                luckPerms.getMessagingService().ifPresent(messagingService ->
                        messagingService.pushUserUpdate(user)
                );
            }).exceptionally(loadEx -> {
                plugin.getLogger().severe(
                        "Failed to reload LuckPerms user " + uuid
                                + ": " + loadEx.getMessage()
                );
                return null;
            });
        });
    }

    public void refresh(Player player) {
        File file = new File(plugin.getDataFolder(), "players.yml");
        FileConfiguration config = YamlConfiguration.loadConfiguration(file);

        String value = config.getString(
                "recording." + player.getUniqueId()
        );

        update(player, value == null ? "off" : value);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        refresh(event.getPlayer());
    }

    public void refreshAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            refresh(player);
        }
    }
}
