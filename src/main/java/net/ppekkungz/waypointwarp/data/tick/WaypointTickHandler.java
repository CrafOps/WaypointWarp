package net.ppekkungz.waypointwarp.data.tick;

import net.minecraft.entity.EntityType;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

import net.minecraft.world.World;

import net.ppekkungz.waypointwarp.data.Waypoint;
import net.ppekkungz.waypointwarp.data.state.WaypointPersistentState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class WaypointTickHandler {

    private static final int TELEPORT_COOLDOWN = 20; // 1 second
    public static final double ACTIVATION_RADIUS = 8.0;

    public static long lastMspt = 0;

    private static final Map<UUID, Long> lastTeleport = new HashMap<>();

    // ============================================================
    // MAIN TICK
    // ============================================================
    public static void onServerTick(MinecraftServer server) {

        long start = System.nanoTime();

        WaypointPersistentState state = WaypointPersistentState.get(server);
        Map<String, Waypoint> waypoints = state.getAllWaypoints();

        if (waypoints.isEmpty()) {
            lastMspt = (System.nanoTime() - start) / 1000;
            return;
        }

        long tick = server.getTicks();

        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {

            if (player.isSpectator()) {
                continue;
            }

            UUID pid = player.getUuid();
            Long last = lastTeleport.get(pid);

            // cooldown per player
            if (last != null && (tick - last) < TELEPORT_COOLDOWN)
                continue;

            Vec3d playerPos = player.getPos();
            ServerWorld playerWorld = player.getServerWorld();

            // ============================================================
            // LOOP ALL WAYPOINTS
            // ============================================================
            for (Waypoint wp : waypoints.values()) {

                Vec3d pos1 = wp.getPos1();
                Vec3d pos2 = wp.getPos2();

                Identifier fromDim = wp.getFromDimension();
                Identifier toDim = wp.getToDimension();

                // ======================================================
                // DIMENSION FILTER (player must be in fromDimension)
                // ======================================================
                if (fromDim != null) {
                    Identifier currentDim = playerWorld.getRegistryKey().getValue();

                    if (!currentDim.equals(fromDim))
                        continue;
                }

                // performance / radius check
                if (playerPos.distanceTo(pos1) > ACTIVATION_RADIUS)
                    continue;

                if (!wp.isInRange(playerPos))
                    continue;

                // ======================================================
                // DETERMINE TARGET WORLD
                // ======================================================
                ServerWorld targetWorld = playerWorld;

                if (toDim != null) {
                    RegistryKey<World> key = RegistryKey.of(RegistryKeys.WORLD, toDim);
                    ServerWorld worldTarget = server.getWorld(key);

                    if (worldTarget != null)
                        targetWorld = worldTarget;
                }

                // ======================================================
                // TELEPORT (handles cross-dimension automatically)
                // ======================================================
                player.teleport(
                        targetWorld,
                        pos2.x,
                        pos2.y,
                        pos2.z,
                        wp.getToYaw(),
                        wp.getToPitch()
                );

                // ======================================================
                // SUMMON AND PARTICLES (run on world before teleport)
                // ======================================================
                ServerWorld triggerWorld = playerWorld;

                // --------------------------
                // SUMMON ENTITY
                // --------------------------
                if (wp.getSummonEntityId() != null) {

                    Identifier id = Identifier.tryParse(wp.getSummonEntityId());

                    if (id != null && Registries.ENTITY_TYPE.containsId(id)) {

                        EntityType<?> type = Registries.ENTITY_TYPE.get(id);
                        var entity = type.create(triggerWorld);

                        if (entity != null) {
                            entity.refreshPositionAndAngles(
                                    pos1.x,
                                    pos1.y + wp.getSummonDy(),
                                    pos1.z,
                                    0f,
                                    0f
                            );
                            triggerWorld.spawnEntity(entity);
                        }
                    }
                }

                // --------------------------
                // PARTICLES
                // --------------------------
                if (wp.getParticleId() != null) {

                    Identifier pid2 = Identifier.tryParse(wp.getParticleId());

                    if (pid2 != null && Registries.PARTICLE_TYPE.containsId(pid2)) {

                        DefaultParticleType type =
                                (DefaultParticleType) Registries.PARTICLE_TYPE.get(pid2);

                        triggerWorld.spawnParticles(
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

                // --------------------------
                // PLAY SOUND (PLAYER ONLY)
                // --------------------------
                if (wp.getSoundId() != null) {

                    Identifier sid = Identifier.tryParse(wp.getSoundId());

                    if (sid != null && Registries.SOUND_EVENT.containsId(sid)) {

                        SoundEvent sound = Registries.SOUND_EVENT.get(sid);

                        // เล่นเสียงใน world ใหม่หลัง teleport
                        targetWorld.playSound(
                                null,                                // broadcast ให้ผู้เล่นที่ได้ยิน
                                player.getX(),
                                player.getY(),
                                player.getZ(),
                                sound,
                                SoundCategory.MASTER,
                                wp.getSoundVolume(),
                                wp.getSoundPitch()
                        );
                    }
                }

                // set cooldown
                lastTeleport.put(pid, tick);
                break; // one waypoint per tick
            }
        }

        long end = System.nanoTime();
        lastMspt = (end - start) / 1000;
    }
}
