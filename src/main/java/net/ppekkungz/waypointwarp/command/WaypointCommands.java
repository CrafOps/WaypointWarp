package net.ppekkungz.waypointwarp.command;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

import net.minecraft.command.CommandSource;
import net.minecraft.command.argument.IdentifierArgumentType;
import net.minecraft.command.argument.Vec3ArgumentType;

import net.minecraft.registry.Registries;

import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;

import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

import net.ppekkungz.waypointwarp.data.Waypoint;
import net.ppekkungz.waypointwarp.data.state.WaypointPersistentState;
import net.ppekkungz.waypointwarp.data.tick.WaypointTickHandler;
import net.ppekkungz.waypointwarp.network.WaypointGuiPackets;

import static net.minecraft.server.command.CommandManager.literal;
import static net.minecraft.server.command.CommandManager.argument;

public class WaypointCommands {

    private static final SuggestionProvider<ServerCommandSource> ENTITY_SUGGESTIONS =
            (ctx, builder) -> CommandSource.suggestIdentifiers(Registries.ENTITY_TYPE.getIds(), builder);

    private static final SuggestionProvider<ServerCommandSource> PARTICLE_SUGGESTIONS =
            (ctx, builder) -> CommandSource.suggestIdentifiers(Registries.PARTICLE_TYPE.getIds(), builder);

    private static final SuggestionProvider<ServerCommandSource> SOUND_SUGGESTIONS =
            (ctx, builder) -> CommandSource.suggestIdentifiers(Registries.SOUND_EVENT.getIds(), builder);

    private static final SuggestionProvider<ServerCommandSource> DIMENSION_SUGGESTIONS =
            (ctx, builder) ->
                    CommandSource.suggestIdentifiers(
                            ctx.getSource().getServer().getWorldRegistryKeys()
                                    .stream().map(key -> key.getValue()),
                            builder
                    );

    public static void register() {

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {

            dispatcher.register(
                    literal("waypoint")
                            .requires(src -> src.hasPermissionLevel(2))

                            .then(literal("set")
                                    .then(argument("name", StringArgumentType.word())
                                            .then(argument("fromPos", Vec3ArgumentType.vec3())
                                                    .then(argument("fromDim", IdentifierArgumentType.identifier())
                                                            .suggests(DIMENSION_SUGGESTIONS)
                                                            .then(argument("toPos", Vec3ArgumentType.vec3())
                                                                    .then(argument("toDim", IdentifierArgumentType.identifier())
                                                                            .suggests(DIMENSION_SUGGESTIONS)
                                                                            .then(argument("toYaw", DoubleArgumentType.doubleArg())
                                                                                    .then(argument("toPitch", DoubleArgumentType.doubleArg())

                                                                                            .then(literal("summon")
                                                                                                    .then(argument("entityId", IdentifierArgumentType.identifier())
                                                                                                            .suggests(ENTITY_SUGGESTIONS)
                                                                                                            .then(argument("dy", DoubleArgumentType.doubleArg())
                                                                                                                    .executes(ctx -> executeSetSummon(ctx, false))

                                                                                                                    .then(literal("sound")
                                                                                                                            .then(argument("soundId", IdentifierArgumentType.identifier())
                                                                                                                                    .suggests(SOUND_SUGGESTIONS)
                                                                                                                                    .then(argument("volume", DoubleArgumentType.doubleArg(0.1))
                                                                                                                                            .then(argument("pitch", DoubleArgumentType.doubleArg(0.1))
                                                                                                                                                    .executes(ctx -> executeSetSummon(ctx, true))
                                                                                                                                            )
                                                                                                                                    )
                                                                                                                            )
                                                                                                                    )
                                                                                                            )
                                                                                                    )
                                                                                            )

                                                                                            .then(literal("particle")
                                                                                                    .then(argument("particleId", IdentifierArgumentType.identifier())
                                                                                                            .suggests(PARTICLE_SUGGESTIONS)

                                                                                                            .executes(ctx -> executeSetParticle(ctx, false))

                                                                                                            .then(literal("sound")
                                                                                                                    .then(argument("soundId", IdentifierArgumentType.identifier())
                                                                                                                            .suggests(SOUND_SUGGESTIONS)
                                                                                                                            .then(argument("volume", DoubleArgumentType.doubleArg(0.1))
                                                                                                                                    .then(argument("pitch", DoubleArgumentType.doubleArg(0.1))
                                                                                                                                            .executes(ctx -> executeSetParticle(ctx, true))
                                                                                                                                    )
                                                                                                                            )
                                                                                                                    )
                                                                                                            )
                                                                                                    )
                                                                                            )
                                                                                    )
                                                                            )
                                                                    )
                                                            )
                                                    )
                                            )
                                    )
                            )

                            .then(literal("edit")
                                    .then(argument("name", StringArgumentType.word())

                                            .then(literal("from")
                                                    .then(argument("pos", Vec3ArgumentType.vec3())
                                                            .executes(WaypointCommands::editFrom)))

                                            .then(literal("to")
                                                    .then(argument("pos", Vec3ArgumentType.vec3())
                                                            .executes(WaypointCommands::editTo)))

                                            .then(literal("fromDim")
                                                    .then(argument("dim", IdentifierArgumentType.identifier())
                                                            .suggests(DIMENSION_SUGGESTIONS)
                                                            .executes(WaypointCommands::editFromDim)))

                                            .then(literal("toDim")
                                                    .then(argument("dim", IdentifierArgumentType.identifier())
                                                            .suggests(DIMENSION_SUGGESTIONS)
                                                            .executes(WaypointCommands::editToDim)))

                                            .then(literal("radius")
                                                    .then(argument("value", DoubleArgumentType.doubleArg())
                                                            .executes(WaypointCommands::editRadius)))

                                            .then(literal("particle")
                                                    .then(argument("id", IdentifierArgumentType.identifier())
                                                            .suggests(PARTICLE_SUGGESTIONS)
                                                            .executes(WaypointCommands::editParticle)))

                                            .then(literal("summon")
                                                    .then(argument("entity", IdentifierArgumentType.identifier())
                                                            .suggests(ENTITY_SUGGESTIONS)
                                                            .then(argument("dy", DoubleArgumentType.doubleArg())
                                                                    .executes(WaypointCommands::editSummon))))

                                            .then(literal("sound")
                                                    .then(argument("id", IdentifierArgumentType.identifier())
                                                            .suggests(SOUND_SUGGESTIONS)
                                                            .then(argument("volume", DoubleArgumentType.doubleArg(0.1))
                                                                    .then(argument("pitch", DoubleArgumentType.doubleArg(0.1))
                                                                            .executes(WaypointCommands::editSound)))))
                                            .then(literal("facing")
                                                    .then(argument("yaw", DoubleArgumentType.doubleArg())
                                                            .then(argument("pitch", DoubleArgumentType.doubleArg())
                                                                    .executes(WaypointCommands::editFacing))))
                                    )
                            )

                            .then(literal("enable") //Todo: คำสั่งเปิดใช้งาน waypoint
                                    .then(argument("name", StringArgumentType.word())
                                            .executes(WaypointCommands::enable)))

                            .then(literal("disable") //Todo: คำสั่งปิดใช้งาน waypoint
                                    .then(argument("name", StringArgumentType.word())
                                            .executes(WaypointCommands::disable)))

                            .then(literal("remove")
                                    .then(argument("name", StringArgumentType.word())
                                            .executes(WaypointCommands::remove)))

                            .then(literal("list").executes(WaypointCommands::list))

                            .then(literal("gui").executes(WaypointCommands::openGui))

                            .then(literal("debug")
                                    .then(literal("mspt").executes(WaypointCommands::debugMspt))
                                    .then(literal("active").executes(WaypointCommands::debugActive)))
            );
        });
    }

    private static int executeSetSummon(CommandContext<ServerCommandSource> ctx, boolean withSound) {

        ServerCommandSource src = ctx.getSource();

        String name = StringArgumentType.getString(ctx, "name");
        Vec3d fromPos = Vec3ArgumentType.getVec3(ctx, "fromPos");
        Vec3d toPos = Vec3ArgumentType.getVec3(ctx, "toPos");

        Identifier fromDim = IdentifierArgumentType.getIdentifier(ctx, "fromDim");
        Identifier toDim = IdentifierArgumentType.getIdentifier(ctx, "toDim");

        float toYaw = (float) DoubleArgumentType.getDouble(ctx, "toYaw");
        float toPitch = (float) DoubleArgumentType.getDouble(ctx, "toPitch");

        String summonId = IdentifierArgumentType.getIdentifier(ctx, "entityId").toString();
        double dy = DoubleArgumentType.getDouble(ctx, "dy");

        String soundId = null;
        float vol = 1f;
        float sPitch = 1f;

        if (withSound) {
            soundId = IdentifierArgumentType.getIdentifier(ctx, "soundId").toString();
            vol = (float) DoubleArgumentType.getDouble(ctx, "volume");
            sPitch = (float) DoubleArgumentType.getDouble(ctx, "pitch");
        }

        Waypoint wp = new Waypoint(
                name, fromPos, toPos,
                2.0,
                null,
                summonId,
                dy,
                fromDim,
                toDim,
                soundId,
                vol,
                sPitch,
                toYaw,
                toPitch
        );

        WaypointPersistentState.get(src.getServer()).addWaypoint(wp);

        src.sendFeedback(() -> Text.literal("§aSaved summon waypoint: " + name), false);
        return 1;
    }

    private static int executeSetParticle(CommandContext<ServerCommandSource> ctx, boolean withSound) {

        ServerCommandSource src = ctx.getSource();

        String name = StringArgumentType.getString(ctx, "name");
        Vec3d fromPos = Vec3ArgumentType.getVec3(ctx, "fromPos");
        Vec3d toPos = Vec3ArgumentType.getVec3(ctx, "toPos");

        Identifier fromDim = IdentifierArgumentType.getIdentifier(ctx, "fromDim");
        Identifier toDim = IdentifierArgumentType.getIdentifier(ctx, "toDim");

        float toYaw = (float) DoubleArgumentType.getDouble(ctx, "toYaw");
        float toPitch = (float) DoubleArgumentType.getDouble(ctx, "toPitch");

        String particleId = IdentifierArgumentType.getIdentifier(ctx, "particleId").toString();

        String soundId = null;
        float vol = 1f;
        float sPitch = 1f;

        if (withSound) {
            soundId = IdentifierArgumentType.getIdentifier(ctx, "soundId").toString();
            vol = (float) DoubleArgumentType.getDouble(ctx, "volume");
            sPitch = (float) DoubleArgumentType.getDouble(ctx, "pitch");
        }

        Waypoint wp = new Waypoint(
                name, fromPos, toPos,
                2.0,
                particleId,
                null,
                0,
                fromDim,
                toDim,
                soundId,
                vol,
                sPitch,
                toYaw,
                toPitch
        );

        WaypointPersistentState.get(src.getServer()).addWaypoint(wp);

        src.sendFeedback(() -> Text.literal("§aSaved particle waypoint: " + name), false);
        return 1;
    }

    private static int editFrom(CommandContext<ServerCommandSource> ctx) {
        ServerCommandSource src = ctx.getSource();
        Waypoint wp = get(ctx);
        if (wp == null) return 0;

        wp.setPos1(Vec3ArgumentType.getVec3(ctx, "pos"));
        save(src, wp);

        src.sendFeedback(() -> Text.literal("§aUpdated FROM position"), false);
        return 1;
    }

    private static int editTo(CommandContext<ServerCommandSource> ctx) {
        ServerCommandSource src = ctx.getSource();
        Waypoint wp = get(ctx);
        if (wp == null) return 0;

        wp.setPos2(Vec3ArgumentType.getVec3(ctx, "pos"));
        save(src, wp);

        src.sendFeedback(() -> Text.literal("§aUpdated TO position"), false);
        return 1;
    }

    private static int editFromDim(CommandContext<ServerCommandSource> ctx) {
        ServerCommandSource src = ctx.getSource();
        Waypoint wp = get(ctx);
        if (wp == null) return 0;

        wp.setFromDimension(IdentifierArgumentType.getIdentifier(ctx, "dim"));
        save(src, wp);

        src.sendFeedback(() -> Text.literal("§aUpdated FROM dimension"), false);
        return 1;
    }

    private static int editToDim(CommandContext<ServerCommandSource> ctx) {
        ServerCommandSource src = ctx.getSource();
        Waypoint wp = get(ctx);
        if (wp == null) return 0;

        wp.setToDimension(IdentifierArgumentType.getIdentifier(ctx, "dim"));
        save(src, wp);

        src.sendFeedback(() -> Text.literal("§aUpdated TO dimension"), false);
        return 1;
    }

    private static int editRadius(CommandContext<ServerCommandSource> ctx) {
        ServerCommandSource src = ctx.getSource();
        Waypoint wp = get(ctx);
        if (wp == null) return 0;

        double input = DoubleArgumentType.getDouble(ctx, "value");
        wp.setRadius(input);
        save(src, wp);

        double actual = wp.getRadius();
        src.sendFeedback(() -> Text.literal("§aRadius updated to " + actual
                + (input < 0.1 ? " §e(clamped from " + input + ")" : "")), false);
        return 1;
    }

    private static int editParticle(CommandContext<ServerCommandSource> ctx) {
        ServerCommandSource src = ctx.getSource();
        Waypoint wp = get(ctx);
        if (wp == null) return 0;

        wp.setParticleId(IdentifierArgumentType.getIdentifier(ctx, "id").toString());
        save(src, wp);

        src.sendFeedback(() -> Text.literal("§aParticle updated"), false);
        return 1;
    }

    private static int editSummon(CommandContext<ServerCommandSource> ctx) {
        ServerCommandSource src = ctx.getSource();
        Waypoint wp = get(ctx);
        if (wp == null) return 0;

        wp.setSummonEntityId(IdentifierArgumentType.getIdentifier(ctx, "entity").toString());
        wp.setSummonDy(DoubleArgumentType.getDouble(ctx, "dy"));

        save(src, wp);
        src.sendFeedback(() -> Text.literal("§aSummon updated"), false);
        return 1;
    }

    private static int editSound(CommandContext<ServerCommandSource> ctx) {
        ServerCommandSource src = ctx.getSource();
        Waypoint wp = get(ctx);
        if (wp == null) return 0;

        wp.setSoundId(IdentifierArgumentType.getIdentifier(ctx, "id").toString());
        wp.setSoundVolume((float) DoubleArgumentType.getDouble(ctx, "volume"));
        wp.setSoundPitch((float) DoubleArgumentType.getDouble(ctx, "pitch"));

        save(src, wp);
        src.sendFeedback(() -> Text.literal("§aSound updated"), false);
        return 1;
    }

    private static int editFacing(CommandContext<ServerCommandSource> ctx) {
        ServerCommandSource src = ctx.getSource();
        Waypoint wp = get(ctx);
        if (wp == null) return 0;

        float yaw = (float) DoubleArgumentType.getDouble(ctx, "yaw");
        float pitch = (float) DoubleArgumentType.getDouble(ctx, "pitch");

        wp.setToYaw(yaw);
        wp.setToPitch(pitch);

        save(src, wp);
        src.sendFeedback(() -> Text.literal("§aUpdated Facing (Yaw: " + yaw + ", Pitch: " + pitch + ")"), false);
        return 1;
    }

    private static int enable(CommandContext<ServerCommandSource> ctx) { //Todo: method จัดการเปิดใช้งาน waypoint
        ServerCommandSource src = ctx.getSource();
        Waypoint wp = get(ctx);
        if (wp == null) return 0;

        wp.setEnabled(true);
        save(src, wp);

        src.sendFeedback(() -> Text.literal("§aWaypoint '" + wp.getName() + "' enabled"), false);
        return 1;
    }

    private static int disable(CommandContext<ServerCommandSource> ctx) { //Todo: method จัดการปิดใช้งาน waypoint
        ServerCommandSource src = ctx.getSource();
        Waypoint wp = get(ctx);
        if (wp == null) return 0;

        wp.setEnabled(false);
        save(src, wp);

        src.sendFeedback(() -> Text.literal("§eWaypoint '" + wp.getName() + "' disabled"), false);
        return 1;
    }

    private static int remove(CommandContext<ServerCommandSource> ctx) {
        ServerCommandSource src = ctx.getSource();

        String name = StringArgumentType.getString(ctx, "name");
        WaypointPersistentState state = WaypointPersistentState.get(src.getServer());

        if (!state.hasWaypoint(name)) {
            src.sendError(Text.literal("§cWaypoint not found"));
            return 0;
        }

        state.removeWaypoint(name);
        src.sendFeedback(() -> Text.literal("§aWaypoint removed"), false);
        return 1;
    }

    private static int list(CommandContext<ServerCommandSource> ctx) {
        ServerCommandSource src = ctx.getSource();
        var map = WaypointPersistentState.get(src.getServer()).getAllWaypoints();

        if (map.isEmpty()) {
            src.sendFeedback(() -> Text.literal("§eNo waypoints"), false);
            return 1;
        }

        src.sendFeedback(() -> Text.literal("§6=== Waypoints ==="), false);

        map.values().forEach(wp ->
                src.sendFeedback(() -> Text.literal(
                        (wp.isEnabled() ? "§a[ON] " : "§c[OFF] ") //Todo: แสดงสถานะเปิด/ปิดใน list
                                + "§b" + wp.getName()
                                + " §7: " + fmt(wp.getPos1()) + " → " + fmt(wp.getPos2())
                                + " §7[" + wp.getFromDimension() + " → " + wp.getToDimension() + "]"
                                + (wp.getParticleId() != null ? " §a[particle=" + wp.getParticleId() + "]" : "")
                                + (wp.getSummonEntityId() != null ? " §e[summon=" + wp.getSummonEntityId() + "]" : "")
                                + (wp.getSoundId() != null ? " §d[sound=" + wp.getSoundId() + "]" : "")
                ), false)
        );

        return 1;
    }

    private static int openGui(CommandContext<ServerCommandSource> ctx) {
        ServerCommandSource src = ctx.getSource();
        ServerPlayerEntity player = src.getPlayer();

        if (player == null) {
            src.sendError(Text.literal("§cThis command requires a player"));
            return 0;
        }

        WaypointGuiPackets.sendOpenGui(player);
        return 1;
    }

    private static int debugMspt(CommandContext<ServerCommandSource> ctx) {
        ctx.getSource().sendFeedback(
                () -> Text.literal("§dTick Time: §b" + WaypointTickHandler.lastMspt + " µs"),
                false
        );
        return 1;
    }

    private static int debugActive(CommandContext<ServerCommandSource> ctx) {
        ServerCommandSource src = ctx.getSource();
        var server = src.getServer();

        var map = WaypointPersistentState.get(server).getAllWaypoints();

        src.sendFeedback(() -> Text.literal("§b=== Active Waypoints ==="), false);

        boolean found = false;

        for (Waypoint wp : map.values()) {
            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {

                double d = p.getPos().distanceTo(wp.getPos1());
                if (d <= WaypointTickHandler.ACTIVATION_RADIUS) {
                    found = true;
                    final double displayDist = d;
                    final String wpName = wp.getName();
                    src.sendFeedback(() ->
                            Text.literal("§a" + wpName + " active (" + String.format("%.2f", displayDist) + "m)"), false);
                }
            }
        }

        if (!found)
            src.sendFeedback(() -> Text.literal("§7No active waypoints"), false);

        return 1;
    }

    private static Waypoint get(CommandContext<ServerCommandSource> ctx) {
        String name = StringArgumentType.getString(ctx, "name");
        Waypoint wp = WaypointPersistentState.get(ctx.getSource().getServer()).getWaypoint(name);

        if (wp == null)
            ctx.getSource().sendError(Text.literal("§cWaypoint '" + name + "' not found"));

        return wp;
    }

    private static void save(ServerCommandSource src, Waypoint wp) {
        WaypointPersistentState.get(src.getServer()).addWaypoint(wp);
    }

    private static String fmt(Vec3d v) {
        return "%.1f %.1f %.1f".formatted(v.x, v.y, v.z);
    }
}