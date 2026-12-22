package com.stasis.plugin;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;

public class StasisListener implements Listener {
    private final BobberEntityManager manager;

    public StasisListener(StasisPlugin plugin) {
        this.manager = plugin.getBobberManager();
    }

    @EventHandler
    public void onPlayerFish(PlayerFishEvent event) {
        switch (event.getState()) {
            case FISHING -> manager.onCast(event.getPlayer(), event.getHook());
            // Every way the line comes back in. A bobber resting on a block (on the pressure plate)
            // is reported as IN_GROUND, not REEL_IN, so REEL_IN alone missed exactly that case.
            case REEL_IN, IN_GROUND, CAUGHT_FISH, CAUGHT_ENTITY, FAILED_ATTEMPT -> manager.onReelIn(event.getPlayer().getUniqueId());
            default -> { }
        }
    }
}
