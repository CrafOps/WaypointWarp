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

    public WaypointPersistentState() {
        super();
    }

    // ============================================================
    // LOAD / CREATE
    // ============================================================
    public static WaypointPersistentState get(MinecraftServer server) {

        PersistentStateManager manager =
                server.getWorld(World.OVERWORLD).getPersistentStateManager();

        return manager.getOrCreate(
                WaypointPersistentState::fromNbt,
                WaypointPersistentState::new,
                DATA_NAME
        );
    }

    // ============================================================
    // DESERIALIZE
    // ============================================================
    public static WaypointPersistentState fromNbt(NbtCompound nbt) {

        WaypointPersistentState state = new WaypointPersistentState();

        if (!nbt.contains("waypoints"))
            return state;

        NbtCompound wpList = nbt.getCompound("waypoints");

        for (String key : wpList.getKeys()) {

            try {
                NbtCompound wpNbt = wpList.getCompound(key);

                Waypoint wp = Waypoint.fromNbt(wpNbt);

                // ใช้ชื่อ waypoint จาก object เพื่อป้องกัน mismatch
                state.waypoints.put(wp.getName(), wp);

            } catch (Exception e) {
                System.err.println("[WaypointWarp] Failed to load waypoint '" + key + "': " + e);
            }
        }

        return state;
    }

    // ============================================================
    // SERIALIZE
    // ============================================================
    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {

        NbtCompound wrap = new NbtCompound();

        for (Map.Entry<String, Waypoint> entry : waypoints.entrySet()) {

            try {
                wrap.put(entry.getKey(), entry.getValue().toNbt());

            } catch (Exception e) {
                System.err.println("[WaypointWarp] Failed to save waypoint: " + entry.getKey());
            }
        }

        nbt.put("waypoints", wrap);
        return nbt;
    }

    // ============================================================
    // API FUNCTIONS
    // ============================================================

    public void addWaypoint(Waypoint wp) {
        waypoints.put(wp.getName(), wp);
        markDirty();
    }

    public void removeWaypoint(String name) {
        if (waypoints.remove(name) != null)
            markDirty();
    }

    public Waypoint getWaypoint(String name) {
        return waypoints.get(name);
    }

    public boolean hasWaypoint(String name) {
        return waypoints.containsKey(name);
    }

    public Map<String, Waypoint> getAllWaypoints() {
        return waypoints;
    }

    public Map<String, Waypoint> getAllWaypointsReadOnly() {
        return Collections.unmodifiableMap(waypoints);
    }

    public void clear() {
        waypoints.clear();
        markDirty();
    }
}
