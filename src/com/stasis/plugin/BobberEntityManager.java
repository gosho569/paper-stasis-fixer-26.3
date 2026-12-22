package com.stasis.plugin;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Player;

/**
 * Puts an invisible armor stand where a player's bobber comes to rest, so a pressure plate under it stays pressed
 * after the bobber itself is gone, and takes the stand away again when that player casts or reels in.
 *
 * The stand is remembered by its id and place, not as an entity object: the object goes stale as soon as its chunk
 * unloads (the player logs out, goes far away, the server restarts), and the old version then could no longer
 * remove the stand, so the plate stayed pressed for good.
 */
public class BobberEntityManager {
    private static final String TAG = "bobber_holder";

    private record Holder(UUID stand, String world, double x, double y, double z) {}

    private final StasisPlugin plugin;
    /** player -> the stand holding their plate down */
    private final Map<UUID, Holder> stands = new HashMap<>();
    /** player -> their bobber, until it comes to rest */
    private final Map<UUID, UUID> hooks = new HashMap<>();

    public BobberEntityManager(StasisPlugin plugin) {
        this.plugin = plugin;
    }

    public void onCast(Player player, FishHook hook) {
        UUID id = player.getUniqueId();
        Holder old = stands.remove(id);
        if (old != null) {
            removeStand(old);
            saveData();
        }
        hooks.put(id, hook.getUniqueId());
        plugin.getLogger().info("[Bobber] Cast tracked for " + player.getName());
    }

    public void onReelIn(UUID playerId) {
        hooks.remove(playerId);
        Holder holder = stands.remove(playerId);
        if (holder == null) return;
        if (removeStand(holder)) plugin.getLogger().info("[Bobber] Stand removed for player=" + playerId);
        else plugin.getLogger().warning("[Bobber] No stand found for player=" + playerId);
        saveData();
    }

    public void tick() {
        Iterator<Map.Entry<UUID, UUID>> it = hooks.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, UUID> entry = it.next();
            if (stands.containsKey(entry.getKey())) continue;
            Entity found = plugin.getServer().getEntity(entry.getValue());
            if (!(found instanceof FishHook hook) || !hook.isValid()) {
                it.remove();
                continue;
            }
            if (hook.getVelocity().lengthSquared() < 0.005) {
                Location at = hook.getLocation();
                ArmorStand stand = spawnHolder(at);
                stands.put(entry.getKey(), new Holder(stand.getUniqueId(), at.getWorld().getName(), at.getX(), at.getY(), at.getZ()));
                it.remove();
                plugin.getLogger().info("[Bobber] Stand spawned at " + formatLoc(at));
                saveData();
            }
        }
    }

    /** Finds the stand wherever it is, loading its chunk and the chunk's entities if they are not loaded, and removes it. */
    private boolean removeStand(Holder holder) {
        Entity stand = plugin.getServer().getEntity(holder.stand());
        if (stand == null) {
            World world = plugin.getServer().getWorld(holder.world());
            if (world == null) return false;
            Chunk chunk = world.getChunkAt((int) Math.floor(holder.x()) >> 4, (int) Math.floor(holder.z()) >> 4);
            for (Entity e : chunk.getEntities()) {
                if (e.getUniqueId().equals(holder.stand())) {
                    stand = e;
                    break;
                }
            }
        }
        if (stand == null) return false;
        stand.remove();
        return true;
    }

    public void saveData() {
        plugin.getDataFolder().mkdirs();
        File file = new File(plugin.getDataFolder(), "holders.yml");
        YamlConfiguration config = new YamlConfiguration();
        for (Map.Entry<UUID, Holder> entry : stands.entrySet()) {
            Holder holder = entry.getValue();
            String key = "holders." + entry.getKey();
            config.set(key + ".standUUID", holder.stand().toString());
            config.set(key + ".world", holder.world());
            config.set(key + ".x", holder.x());
            config.set(key + ".y", holder.y());
            config.set(key + ".z", holder.z());
        }
        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().warning("[Bobber] Could not save holders.yml: " + e.getMessage());
        }
    }

    /** Reads holders.yml (the same file the old version wrote). The stands are looked up only when they are removed. */
    public void loadData() {
        File file = new File(plugin.getDataFolder(), "holders.yml");
        if (!file.exists()) return;
        ConfigurationSection section = YamlConfiguration.loadConfiguration(file).getConfigurationSection("holders");
        if (section == null) return;
        for (String key : section.getKeys(false)) {
            ConfigurationSection s = section.getConfigurationSection(key);
            if (s == null) continue;
            String world = s.getString("world");
            String stand = s.getString("standUUID");
            if (world == null || stand == null) continue;
            try {
                stands.put(UUID.fromString(key), new Holder(UUID.fromString(stand), world, s.getDouble("x"), s.getDouble("y"), s.getDouble("z")));
                plugin.getLogger().info("[Bobber] Restored stand for " + key);
            } catch (IllegalArgumentException ignored) {
                // not a valid id: skip the entry
            }
        }
    }

    public void clearAll() {
        saveData();
        stands.clear();
        hooks.clear();
    }

    private ArmorStand spawnHolder(Location location) {
        return location.getWorld().spawn(location, ArmorStand.class, stand -> {
            stand.setVisible(false);
            stand.setGravity(false);
            stand.setMarker(false);
            stand.setPersistent(true);
            stand.setInvulnerable(true);
            stand.setCollidable(false);
            stand.setSilent(true);
            stand.setSmall(false);
            stand.addScoreboardTag(TAG);
        });
    }

    private String formatLoc(Location location) {
        return location.getWorld().getName() + " " + location.getBlockX() + "," + location.getBlockY() + "," + location.getBlockZ();
    }
}
