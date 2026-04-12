package net.ppekkungz.waypointwarp;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.ppekkungz.waypointwarp.command.WaypointCommands;
import net.ppekkungz.waypointwarp.data.tick.WaypointTickHandler;
import net.ppekkungz.waypointwarp.network.WaypointGuiPackets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Waypointwarp implements ModInitializer {

    public static final String MOD_ID = "waypointwarp";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {

        LOGGER.info("[WaypointWarpOptimizer] Initializing...");

        // Register commands
        WaypointCommands.register();

        // Register server-side GUI packet receivers
        WaypointGuiPackets.registerServerPackets();

        // Register tick handler
        ServerTickEvents.END_SERVER_TICK.register(WaypointTickHandler::onServerTick);

        LOGGER.info("[WaypointWarpOptimizer] Initialization complete!");
    }
}
