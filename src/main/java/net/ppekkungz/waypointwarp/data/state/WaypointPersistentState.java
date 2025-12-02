package net.ppekkungz.waypointwarp.data.state;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentStateManager;
import net.minecraft.world.World;
import net.ppekkungz.waypointwarp.data.Waypoint;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class WaypointPersistentState extends PersistentState {

    private static final String DATA_NAME = "waypointwarp_data";

    private final Map<String, Waypoint> waypoints = new HashMap<>();

    // Constructor
    public WaypointPersistentState() {
        super();
    }

    // ===========================
    // Load or Create
    // ===========================
    public static WaypointPersistentState get(MinecraftServer server) {
        PersistentStateManager manager = server.getWorld(World.OVERWORLD).getPersistentStateManager();

        return manager.getOrCreate(
                WaypointPersistentState::fromNbt,
                WaypointPersistentState::new,
                DATA_NAME
        );
    }

    // ===========================
    // Deserialize
    // ===========================
    public static WaypointPersistentState fromNbt(NbtCompound nbt) {
        WaypointPersistentState state = new WaypointPersistentState();

        if (!nbt.contains("waypoints")) {
            return state;
        }

        NbtCompound waypointsNbt = nbt.getCompound("waypoints");

        for (String key : waypointsNbt.getKeys()) {
            NbtCompound wpNbt = waypointsNbt.getCompound(key);

            try {
                Waypoint wp = Waypoint.fromNbt(wpNbt);

                // Always use the waypoint's *own* name, not the map key
                state.waypoints.put(wp.getName(), wp);

            } catch (Exception e) {
                // Skip corrupted waypoint but don't crash server
                System.err.println("[WaypointWarpOptimizer] Failed to load waypoint '" + key + "': " + e);
            }
        }

        return state;
    }

    // ===========================
    // Serialize
    // ===========================
    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {

        NbtCompound wrap = new NbtCompound();

        for (Map.Entry<String, Waypoint> entry : waypoints.entrySet()) {

            try {
                wrap.put(entry.getKey(), entry.getValue().toNbt());
            } catch (Exception e) {
                System.err.println("[WaypointWarpOptimizer] Failed to save waypoint: " + entry.getKey());
            }
        }

        nbt.put("waypoints", wrap);
        return nbt;
    }

    // ===========================
    // API
    // ===========================
    public void addWaypoint(Waypoint wp) {
        waypoints.put(wp.getName(), wp);
        markDirty();
    }

    public void removeWaypoint(String name) {
        if (waypoints.remove(name) != null) {
            markDirty();
        }
    }

    public Waypoint getWaypoint(String name) {
        return waypoints.get(name);
    }

    public boolean hasWaypoint(String name) {
        return waypoints.containsKey(name);
    }

    public Map<String, Waypoint> getAllWaypoints() {
        return waypoints; // still editable, fastest for tick handler
    }

    // Optional: read-only version (for UI / debugging)
    public Map<String, Waypoint> getAllWaypointsReadOnly() {
        return Collections.unmodifiableMap(waypoints);
    }

    // Clear all (optional future admin feature)
    public void clear() {
        waypoints.clear();
        markDirty();
    }
}
