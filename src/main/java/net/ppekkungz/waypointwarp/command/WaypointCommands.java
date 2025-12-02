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

import static net.minecraft.server.command.CommandManager.literal;
import static net.minecraft.server.command.CommandManager.argument;

public class WaypointCommands {


    private static final SuggestionProvider<ServerCommandSource> ENTITY_SUGGESTIONS =
            (ctx, builder) -> CommandSource.suggestIdentifiers(Registries.ENTITY_TYPE.getIds(), builder);

    private static final SuggestionProvider<ServerCommandSource> PARTICLE_SUGGESTIONS =
            (ctx, builder) -> CommandSource.suggestIdentifiers(Registries.PARTICLE_TYPE.getIds(), builder);



    // =========================================================================
    // REGISTER
    // =========================================================================
    public static void register() {

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {

            dispatcher.register(
                    literal("waypoint")
                            .requires(src -> src.hasPermissionLevel(2))


                            // ============================
                            // /waypoint set
                            // ============================
                            .then(literal("set")
                                    .then(argument("name", StringArgumentType.word())
                                            .then(argument("fromPos", Vec3ArgumentType.vec3())
                                                    .then(argument("toPos", Vec3ArgumentType.vec3())

                                                            .executes(ctx -> executeSet(ctx, null, null, 0))

                                                            .then(literal("summon")
                                                                    .then(argument("entityId", IdentifierArgumentType.identifier())
                                                                            .suggests(ENTITY_SUGGESTIONS)
                                                                            .then(argument("dy", DoubleArgumentType.doubleArg())
                                                                                    .executes(ctx -> executeSet(
                                                                                            ctx,
                                                                                            IdentifierArgumentType.getIdentifier(ctx, "entityId").toString(),
                                                                                            null,
                                                                                            DoubleArgumentType.getDouble(ctx, "dy")
                                                                                    ))
                                                                            )
                                                                    )
                                                            )

                                                            .then(literal("particle")
                                                                    .then(argument("particleId", IdentifierArgumentType.identifier())
                                                                            .suggests(PARTICLE_SUGGESTIONS)
                                                                            .executes(ctx -> executeSet(
                                                                                    ctx,
                                                                                    null,
                                                                                    IdentifierArgumentType.getIdentifier(ctx, "particleId").toString(),
                                                                                    0
                                                                            ))
                                                                    )
                                                            )
                                                    )
                                            )
                                    )
                            )


                            // ============================
                            // /waypoint edit
                            // ============================
                            .then(literal("edit")
                                    .then(argument("name", StringArgumentType.word())

                                            .then(literal("from")
                                                    .then(argument("pos", Vec3ArgumentType.vec3())
                                                            .executes(WaypointCommands::executeEditFrom)
                                                    )
                                            )

                                            .then(literal("to")
                                                    .then(argument("pos", Vec3ArgumentType.vec3())
                                                            .executes(WaypointCommands::executeEditTo)
                                                    )
                                            )

                                            .then(literal("radius")
                                                    .then(argument("value", DoubleArgumentType.doubleArg(0.1))
                                                            .executes(WaypointCommands::executeEditRadius)
                                                    )
                                            )

                                            .then(literal("particle")
                                                    .then(argument("id", IdentifierArgumentType.identifier())
                                                            .suggests(PARTICLE_SUGGESTIONS)
                                                            .executes(WaypointCommands::executeEditParticle)
                                                    )
                                            )

                                            .then(literal("summon")
                                                    .then(argument("entity", IdentifierArgumentType.identifier())
                                                            .suggests(ENTITY_SUGGESTIONS)
                                                            .then(argument("dy", DoubleArgumentType.doubleArg())
                                                                    .executes(WaypointCommands::executeEditSummon)
                                                            )
                                                    )
                                            )
                                    )
                            )


                            // ============================
                            // /waypoint distance
                            // ============================
                            .then(literal("distance")
                                    .then(argument("name", StringArgumentType.word())
                                            .then(argument("radius", DoubleArgumentType.doubleArg(0.1))
                                                    .executes(WaypointCommands::executeDistance)
                                            )
                                    )
                            )


                            // ============================
                            // /waypoint remove
                            // ============================
                            .then(literal("remove")
                                    .then(argument("name", StringArgumentType.word())
                                            .executes(WaypointCommands::executeRemove)
                                    )
                            )


                            // ============================
                            // /waypoint list
                            // ============================
                            .then(literal("list")
                                    .executes(WaypointCommands::executeList)
                            )


                            // ============================
                            // /waypoint debug
                            // ============================
                            .then(literal("debug")
                                    .then(literal("mspt")
                                            .executes(WaypointCommands::executeDebugMspt)
                                    )
                                    .then(literal("active")
                                            .executes(WaypointCommands::executeDebugActive)
                                    )
                            )
            );
        });
    }



    // =========================================================================
    // EXECUTION
    // =========================================================================

    private static int executeSet(CommandContext<ServerCommandSource> ctx,
                                  String summonId,
                                  String particleId,
                                  double dy) {

        ServerCommandSource src = ctx.getSource();
        String name = StringArgumentType.getString(ctx, "name");

        Vec3d pos1 = Vec3ArgumentType.getVec3(ctx, "fromPos");
        Vec3d pos2 = Vec3ArgumentType.getVec3(ctx, "toPos");

        WaypointPersistentState state = WaypointPersistentState.get(src.getServer());
        Waypoint old = state.getWaypoint(name);

        Waypoint wp = new Waypoint(
                name,
                pos1,
                pos2,
                old != null ? old.getRadius() : 2.0,
                particleId != null ? particleId : (old != null ? old.getParticleId() : null),
                summonId != null ? summonId : (old != null ? old.getSummonEntityId() : null),
                dy != 0 ? dy : (old != null ? old.getSummonDy() : 0)
        );

        state.addWaypoint(wp);

        src.sendFeedback(() -> Text.literal("§aWaypoint '" + name + "' saved."), false);
        return 1;
    }


    private static int executeEditFrom(CommandContext<ServerCommandSource> ctx) {
        ServerCommandSource src = ctx.getSource();

        String name = StringArgumentType.getString(ctx, "name");
        Vec3d pos = Vec3ArgumentType.getVec3(ctx, "pos");

        Waypoint wp = getOrError(src, name);
        if (wp == null) return 0;

        wp.setPos1(pos);
        save(src, wp);

        src.sendFeedback(() -> Text.literal("§aUpdated FROM position."), false);
        return 1;
    }


    private static int executeEditTo(CommandContext<ServerCommandSource> ctx) {
        ServerCommandSource src = ctx.getSource();

        String name = StringArgumentType.getString(ctx, "name");
        Vec3d pos = Vec3ArgumentType.getVec3(ctx, "pos");

        Waypoint wp = getOrError(src, name);
        if (wp == null) return 0;

        wp.setPos2(pos);
        save(src, wp);

        src.sendFeedback(() -> Text.literal("§aUpdated TO position."), false);
        return 1;
    }


    private static int executeEditRadius(CommandContext<ServerCommandSource> ctx) {
        ServerCommandSource src = ctx.getSource();

        String name = StringArgumentType.getString(ctx, "name");
        double r = DoubleArgumentType.getDouble(ctx, "value");

        Waypoint wp = getOrError(src, name);
        if (wp == null) return 0;

        wp.setRadius(r);
        save(src, wp);

        src.sendFeedback(() -> Text.literal("§aRadius updated to " + r), false);
        return 1;
    }


    private static int executeEditParticle(CommandContext<ServerCommandSource> ctx) {
        ServerCommandSource src = ctx.getSource();

        String name = StringArgumentType.getString(ctx, "name");
        Identifier id = IdentifierArgumentType.getIdentifier(ctx, "id");

        Waypoint wp = getOrError(src, name);
        if (wp == null) return 0;

        wp.setParticleId(id.toString());
        save(src, wp);

        src.sendFeedback(() -> Text.literal("§aUpdated particle."), false);
        return 1;
    }


    private static int executeEditSummon(CommandContext<ServerCommandSource> ctx) {
        ServerCommandSource src = ctx.getSource();

        String name = StringArgumentType.getString(ctx, "name");
        Identifier id = IdentifierArgumentType.getIdentifier(ctx, "entity");
        double dy = DoubleArgumentType.getDouble(ctx, "dy");

        Waypoint wp = getOrError(src, name);
        if (wp == null) return 0;

        wp.setSummonEntityId(id.toString());
        wp.setSummonDy(dy);
        save(src, wp);

        src.sendFeedback(() -> Text.literal("§aUpdated summon."), false);
        return 1;
    }


    private static int executeDistance(CommandContext<ServerCommandSource> ctx) {
        ServerCommandSource src = ctx.getSource();

        String name = StringArgumentType.getString(ctx, "name");
        double r = DoubleArgumentType.getDouble(ctx, "radius");

        Waypoint wp = getOrError(src, name);
        if (wp == null) return 0;

        wp.setRadius(r);
        save(src, wp);

        src.sendFeedback(() -> Text.literal("§aRadius set to " + r), false);
        return 1;
    }


    private static int executeRemove(CommandContext<ServerCommandSource> ctx) {
        ServerCommandSource src = ctx.getSource();
        String name = StringArgumentType.getString(ctx, "name");

        WaypointPersistentState state = WaypointPersistentState.get(src.getServer());

        if (!state.hasWaypoint(name)) {
            src.sendError(Text.literal("§cWaypoint not found."));
            return 0;
        }

        state.removeWaypoint(name);
        src.sendFeedback(() -> Text.literal("§aRemoved waypoint '" + name + "'"), false);
        return 1;
    }


    private static int executeList(CommandContext<ServerCommandSource> ctx) {
        ServerCommandSource src = ctx.getSource();

        var map = WaypointPersistentState.get(src.getServer()).getAllWaypoints();

        if (map.isEmpty()) {
            src.sendFeedback(() -> Text.literal("§eNo waypoints."), false);
            return 1;
        }

        src.sendFeedback(() -> Text.literal("§6=== Waypoints (" + map.size() + ") ==="), false);

        map.values().forEach(wp -> {
            src.sendFeedback(() ->
                    Text.literal("§b" + wp.getName() + " §7: "
                            + format(wp.getPos1()) + " → " + format(wp.getPos2())
                            + " §7(r=" + wp.getRadius() + ")"
                            + (wp.getSummonEntityId() != null ? " §e[summon=" + wp.getSummonEntityId() + "]" : "")
                            + (wp.getParticleId() != null ? " §a[particle=" + wp.getParticleId() + "]" : "")
                    ), false);
        });

        return 1;
    }


    private static int executeDebugMspt(CommandContext<ServerCommandSource> ctx) {
        ctx.getSource().sendFeedback(
                () -> Text.literal("§d[Debug] Tick Time: §b" + WaypointTickHandler.lastMspt + " µs"),
                false
        );
        return 1;
    }


    private static int executeDebugActive(CommandContext<ServerCommandSource> ctx) {

        ServerCommandSource src = ctx.getSource();
        var server = src.getServer();

        src.sendFeedback(() -> Text.literal("§b=== Active Waypoints ==="), false);

        var map = WaypointPersistentState.get(server).getAllWaypoints();

        boolean found = false;

        for (Waypoint wp : map.values()) {

            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {

                double dist = player.getPos().distanceTo(wp.getPos1());

                // ใช้ค่าเดียวกับ TickHandler
                if (dist <= WaypointTickHandler.ACTIVATION_RADIUS) {
                    found = true;

                    src.sendFeedback(() ->
                                    Text.literal("§a" + wp.getName()
                                            + " §7active (player "
                                            + player.getName().getString()
                                            + ", " + String.format("%.1f", dist) + "m)"
                                    ),
                            false
                    );
                }
            }
        }

        if (!found) {
            src.sendFeedback(() -> Text.literal("§7(no active waypoints)"), false);
        }

        return 1;
    }

    // =========================================================================
    // HELPERS
    // =========================================================================

    private static Waypoint getOrError(ServerCommandSource src, String name) {
        Waypoint wp = WaypointPersistentState.get(src.getServer()).getWaypoint(name);

        if (wp == null)
            src.sendError(Text.literal("§cWaypoint '" + name + "' not found."));

        return wp;
    }

    private static void save(ServerCommandSource src, Waypoint wp) {
        WaypointPersistentState.get(src.getServer()).addWaypoint(wp);
    }

    private static String format(Vec3d v) {
        return String.format("%.1f %.1f %.1f", v.x, v.y, v.z);
    }
}
