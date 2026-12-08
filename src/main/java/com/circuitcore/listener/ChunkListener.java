package com.circuitcore.listener;

import com.circuitcore.CircuitCore;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Invalidates the cached energy networks when a chunk appears or disappears.
 *
 * <p>Networks only span loaded chunks, so a chunk border can split or join a component
 * without any block being placed.</p>
 */
public final class ChunkListener implements Listener {

    private final CircuitCore plugin;

    public ChunkListener(@NotNull CircuitCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onChunkLoad(ChunkLoadEvent event) {
        plugin.energyManager().invalidate();
    }

    @EventHandler
    public void onChunkUnload(ChunkUnloadEvent event) {
        plugin.energyManager().invalidate();
    }
}
