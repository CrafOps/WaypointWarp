package net.ppekkungz.waypointwarp.network;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.ppekkungz.waypointwarp.data.Waypoint;
import net.ppekkungz.waypointwarp.data.state.WaypointPersistentState;

import java.util.Map;

public class WaypointGuiPackets {

    // Server → Client: ส่ง list ของ waypoints
    public static final Identifier OPEN_WAYPOINT_GUI    = new Identifier("waypointwarp", "open_gui");
    // Client → Server: คำสั่งต่างๆ
    public static final Identifier TELEPORT_TO_POS      = new Identifier("waypointwarp", "tp_pos");
    public static final Identifier DELETE_WAYPOINT      = new Identifier("waypointwarp", "delete_wp");
    public static final Identifier EDIT_WAYPOINT_FIELD  = new Identifier("waypointwarp", "edit_field");

    // ============================================================
    // REGISTER SERVER-SIDE RECEIVERS
    // ============================================================
    public static void registerServerPackets() {

        // รับคำสั่ง teleport
        ServerPlayNetworking.registerGlobalReceiver(TELEPORT_TO_POS, (server, player, handler, buf, responseSender) -> {
            String name = buf.readString();
            boolean toPos2 = buf.readBoolean(); // true = to, false = from

            server.execute(() -> {
                WaypointPersistentState state = WaypointPersistentState.get(server);
                Waypoint wp = state.getWaypoint(name);
                if (wp == null) return;

                var pos = toPos2 ? wp.getPos2() : wp.getPos1();
                var dim = toPos2 ? wp.getToDimension() : wp.getFromDimension();

                var world = player.getServerWorld();
                if (dim != null) {
                    var key = net.minecraft.registry.RegistryKey.of(
                            net.minecraft.registry.RegistryKeys.WORLD, dim);
                    var w = server.getWorld(key);
                    if (w != null) world = w;
                }

                var finalWorld = world;
                player.teleport(finalWorld, pos.x + 2, pos.y + 10, pos.z,
                        toPos2 ? wp.getToYaw() : 0f,
                        toPos2 ? wp.getToPitch() : 0f);
            });
        });

        // รับคำสั่ง delete
        ServerPlayNetworking.registerGlobalReceiver(DELETE_WAYPOINT, (server, player, handler, buf, responseSender) -> {
            if (!player.hasPermissionLevel(2)) return;
            String name = buf.readString();
            server.execute(() -> WaypointPersistentState.get(server).removeWaypoint(name));
        });

        // รับคำสั่ง edit field
        ServerPlayNetworking.registerGlobalReceiver(EDIT_WAYPOINT_FIELD, (server, player, handler, buf, responseSender) -> {
            if (!player.hasPermissionLevel(2)) return;
            String name  = buf.readString();
            String field = buf.readString();
            String value = buf.readString();

            server.execute(() -> {
                WaypointPersistentState state = WaypointPersistentState.get(server);
                Waypoint wp = state.getWaypoint(name);
                if (wp == null) return;

                try {
                    switch (field) {
                        case "radius" -> wp.setRadius(Double.parseDouble(value));
                        case "fromX"  -> wp.setPos1(new net.minecraft.util.math.Vec3d(Double.parseDouble(value), wp.getPos1().y, wp.getPos1().z));
                        case "fromY"  -> wp.setPos1(new net.minecraft.util.math.Vec3d(wp.getPos1().x, Double.parseDouble(value), wp.getPos1().z));
                        case "fromZ"  -> wp.setPos1(new net.minecraft.util.math.Vec3d(wp.getPos1().x, wp.getPos1().y, Double.parseDouble(value)));
                        case "toX"    -> wp.setPos2(new net.minecraft.util.math.Vec3d(Double.parseDouble(value), wp.getPos2().y, wp.getPos2().z));
                        case "toY"    -> wp.setPos2(new net.minecraft.util.math.Vec3d(wp.getPos2().x, Double.parseDouble(value), wp.getPos2().z));
                        case "toZ"    -> wp.setPos2(new net.minecraft.util.math.Vec3d(wp.getPos2().x, wp.getPos2().y, Double.parseDouble(value)));
                        case "toYaw"  -> wp.setToYaw(Float.parseFloat(value));
                        case "toPitch"-> wp.setToPitch(Float.parseFloat(value));
                        case "fromDim"-> wp.setFromDimension(new Identifier(value));
                        case "toDim"  -> wp.setToDimension(new Identifier(value));
                        case "sound"  -> wp.setSoundId(value.isBlank() ? null : value);
                        case "particle"-> wp.setParticleId(value.isBlank() ? null : value);
                        case "soundVol"-> wp.setSoundVolume(Float.parseFloat(value));
                        case "soundPitch"-> wp.setSoundPitch(Float.parseFloat(value));
                        case "summon" -> wp.setSummonEntityId(value.isBlank() ? null : value);
                        case "summonDy"-> wp.setSummonDy(Double.parseDouble(value));
                    }
                    state.addWaypoint(wp); // markDirty
                } catch (Exception e) {
                    player.sendMessage(net.minecraft.text.Text.literal("§cInvalid value: " + e.getMessage()), false);
                }
            });
        });
    }

    // ============================================================
    // SEND GUI DATA TO CLIENT
    // ============================================================
    public static void sendOpenGui(ServerPlayerEntity player) {
        WaypointPersistentState state = WaypointPersistentState.get(player.getServer());
        Map<String, Waypoint> waypoints = state.getAllWaypointsReadOnly();

        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeInt(waypoints.size());

        for (Waypoint wp : waypoints.values()) {
            buf.writeString(wp.getName());

            buf.writeDouble(wp.getPos1().x);
            buf.writeDouble(wp.getPos1().y);
            buf.writeDouble(wp.getPos1().z);

            buf.writeDouble(wp.getPos2().x);
            buf.writeDouble(wp.getPos2().y);
            buf.writeDouble(wp.getPos2().z);

            buf.writeFloat(wp.getToYaw());
            buf.writeFloat(wp.getToPitch());
            buf.writeDouble(wp.getRadius());

            buf.writeString(wp.getFromDimension() != null ? wp.getFromDimension().toString() : "");
            buf.writeString(wp.getToDimension()   != null ? wp.getToDimension().toString()   : "");
            buf.writeString(wp.getParticleId()    != null ? wp.getParticleId()               : "");
            buf.writeString(wp.getSummonEntityId()!= null ? wp.getSummonEntityId()           : "");
            buf.writeString(wp.getSoundId()       != null ? wp.getSoundId()                  : "");
            buf.writeFloat(wp.getSoundVolume());
            buf.writeFloat(wp.getSoundPitch());
            buf.writeDouble(wp.getSummonDy());
        }

        ServerPlayNetworking.send(player, OPEN_WAYPOINT_GUI, buf);
    }
}