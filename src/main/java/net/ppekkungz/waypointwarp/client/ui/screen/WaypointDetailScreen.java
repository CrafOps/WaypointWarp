package net.ppekkungz.waypointwarp.client.ui.screen;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Text;
import net.ppekkungz.waypointwarp.client.ui.ClientWaypoint;
import net.ppekkungz.waypointwarp.network.WaypointGuiPackets;

public class WaypointDetailScreen extends Screen {

    private final ClientWaypoint wp;
    private final Screen parent;

    public WaypointDetailScreen(ClientWaypoint wp, Screen parent) {
        super(Text.literal(wp.name));
        this.wp = wp;
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = width / 2;
        int bw = 90;
        int bh = 20;
        int by = height - 36;

        addDrawableChild(ButtonWidget.builder(Text.literal("TP From"),
                        b -> { teleport(false); close(); })
                .dimensions(cx - bw * 2 - 6, by, bw, bh).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("TP To"),
                        b -> { teleport(true); close(); })
                .dimensions(cx - bw - 2, by, bw, bh).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Edit"),
                        b -> MinecraftClient.getInstance().setScreen(new WaypointEditScreen(wp, this)))
                .dimensions(cx + 2, by, bw, bh).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Delete"),
                        b -> {
                            PacketByteBuf buf = PacketByteBufs.create();
                            buf.writeString(wp.name);
                            ClientPlayNetworking.send(WaypointGuiPackets.DELETE_WAYPOINT, buf);
                            MinecraftClient.getInstance().setScreen(parent);
                        })
                .dimensions(cx + bw + 6, by, bw, bh).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("← Back"),
                        b -> MinecraftClient.getInstance().setScreen(parent))
                .dimensions(8, 8, 50, 16).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fillGradient(0, 0, width, height, 0xD0101010, 0xD0101010);

        int cx = width / 2;
        int y  = 36;
        int lh = 14;
        int lx = cx - 120;

        // title
        ctx.drawCenteredTextWithShadow(textRenderer, wp.name, cx, y, 0xFFFFFF);
        y += lh + 4;
        ctx.fill(lx, y, lx + 240, y + 1, 0x40FFFFFF);
        y += 8;

        // FROM
        row(ctx, lx, y, "From", wp.fmtFrom()); y += lh;
        row(ctx, lx, y, "Dim",  dimLabel(wp.fromDim)); y += lh;
        row(ctx, lx, y, "Radius", "%.1f".formatted(wp.radius)); y += lh + 8;

        ctx.fill(lx, y, lx + 240, y + 1, 0x20FFFFFF);
        y += 8;

        // TO
        row(ctx, lx, y, "To",    wp.fmtTo()); y += lh;
        row(ctx, lx, y, "Dim",   dimLabel(wp.toDim)); y += lh;
        row(ctx, lx, y, "Facing","yaw %.0f  pitch %.0f".formatted(wp.toYaw, wp.toPitch)); y += lh + 8;

        // EXTRAS — แสดงเฉพาะที่มี
        if (!wp.particleId.isBlank() || !wp.soundId.isBlank() || !wp.summonEntityId.isBlank()) {
            ctx.fill(lx, y, lx + 240, y + 1, 0x20FFFFFF);
            y += 8;
            if (!wp.particleId.isBlank())    { row(ctx, lx, y, "Particle", shortId(wp.particleId));    y += lh; }
            if (!wp.soundId.isBlank())       { row(ctx, lx, y, "Sound",    shortId(wp.soundId));       y += lh; }
            if (!wp.summonEntityId.isBlank()){ row(ctx, lx, y, "Summon",   shortId(wp.summonEntityId)); }
        }

        super.render(ctx, mouseX, mouseY, delta);
    }

    private void row(DrawContext ctx, int x, int y, String key, String val) {
        ctx.drawTextWithShadow(textRenderer, "§8" + key, x, y, 0xFFFFFF);
        ctx.drawTextWithShadow(textRenderer, "§f" + val, x + 70, y, 0xFFFFFF);
    }

    private void teleport(boolean to) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeString(wp.name);
        buf.writeBoolean(to);
        ClientPlayNetworking.send(WaypointGuiPackets.TELEPORT_TO_POS, buf);
    }

    private String dimLabel(String d) {
        if (d == null || d.isBlank()) return "any";
        if (d.contains("overworld")) return "Overworld";
        if (d.contains("nether"))    return "Nether";
        if (d.contains("the_end"))   return "The End";
        return d;
    }

    private String shortId(String id) {
        return (id != null && id.contains(":")) ? id.split(":")[1] : id;
    }

    @Override
    public boolean shouldPause() { return false; }
}