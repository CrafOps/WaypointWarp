package net.ppekkungz.waypointwarp.data.tick;

import net.minecraft.entity.EntityType;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.registry.Registries;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

import net.ppekkungz.waypointwarp.data.Waypoint;
import net.ppekkungz.waypointwarp.data.state.WaypointPersistentState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class WaypointTickHandler {

    private static final int TELEPORT_COOLDOWN = 20;     // 1 second
    public static final double ACTIVATION_RADIUS = 8.0; // NEW: only process waypoint if player nearby

    public static long lastMspt = 0;

    private static final Map<UUID, Long> lastTeleport = new HashMap<>();


    public static void onServerTick(MinecraftServer server) {

        long start = System.nanoTime();

        WaypointPersistentState state = WaypointPersistentState.get(server);
        Map<String, Waypoint> waypoints = state.getAllWaypoints();

        if (waypoints.isEmpty()) {
            lastMspt = (System.nanoTime() - start) / 1000;
            return;
        }

        long tick = server.getTicks();

        // Loop players
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {

            UUID pid = player.getUuid();
            Long last = lastTeleport.get(pid);

            if (last != null && (tick - last) < TELEPORT_COOLDOWN)
                continue;

            Vec3d playerPos = player.getPos();

            // Loop waypoints
            for (Waypoint wp : waypoints.values()) {

                Vec3d pos1 = wp.getPos1();
                Vec3d pos2 = wp.getPos2();

                // NEW — Skip waypoint if player is far away (performance boost)
                if (playerPos.distanceTo(pos1) > ACTIVATION_RADIUS)
                    continue;

                // Check trigger radius
                if (!wp.isInRange(playerPos))
                    continue;

                // ===== TELEPORT (pos2) =====
                player.teleport(pos2.x, pos2.y, pos2.z);

                ServerWorld world = player.getServerWorld();


                // ===========================================================
                // SUMMON ENTITY AT POS1 (TRIGGER POINT)
                // ===========================================================
                if (wp.getSummonEntityId() != null) {

                    Identifier id = Identifier.tryParse(wp.getSummonEntityId());

                    if (id != null && Registries.ENTITY_TYPE.containsId(id)) {

                        EntityType<?> type = Registries.ENTITY_TYPE.get(id);

                        var entity = type.create(world);
                        if (entity != null) {

                            entity.refreshPositionAndAngles(
                                    pos1.x,
                                    pos1.y + wp.getSummonDy(),
                                    pos1.z,
                                    0f, 0f
                            );

                            world.spawnEntity(entity);
                        }
                    }
                }


                // ===========================================================
                // PARTICLE AT POS1 (TRIGGER POINT)
                // ===========================================================
                if (wp.getParticleId() != null) {

                    Identifier pid2 = Identifier.tryParse(wp.getParticleId());

                    if (pid2 != null && Registries.PARTICLE_TYPE.containsId(pid2)) {

                        DefaultParticleType type =
                                (DefaultParticleType) Registries.PARTICLE_TYPE.get(pid2);

                        world.spawnParticles(
                                type,
                                pos1.x,
                                pos1.y + 1,
                                pos1.z,
                                20,
                                0.5, 0.5, 0.5,
                                0.02
                        );
                    }
                }


                // set cooldown
                lastTeleport.put(pid, tick);

                break; // Only 1 waypoint teleport per tick
            }
        }

        long end = System.nanoTime();
        lastMspt = (end - start) / 1000; // microseconds
    }
}
