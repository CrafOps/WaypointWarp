package net.ppekkungz.waypointwarp.client.ui.screen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.ppekkungz.waypointwarp.client.ui.ClientWaypoint;

import java.util.List;

public class WaypointListScreen extends Screen {

    private final List<ClientWaypoint> waypoints;
    private int scrollOffset = 0;

    private static final int ENTRY_HEIGHT = 22;
    private static final int VISIBLE      = 8;
    private static final int PAD          = 10;

    public WaypointListScreen(List<ClientWaypoint> waypoints) {
        super(Text.literal("Waypoints"));
        this.waypoints = waypoints;
    }

    @Override
    protected void init() {
        // Close button
        addDrawableChild(ButtonWidget.builder(
                Text.literal("✕"),
                b -> close()
        ).dimensions(width - 28, PAD, 18, 18).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // dim background
        ctx.fillGradient(0, 0, width, height, 0xC0101010, 0xC0101010);

        // title
        ctx.drawCenteredTextWithShadow(textRenderer, "§fWaypoints §7(" + waypoints.size() + ")",
                width / 2, PAD + 2, 0xFFFFFF);

        // divider
        ctx.fill(PAD, PAD + 16, width - PAD, PAD + 17, 0x40FFFFFF);

        if (waypoints.isEmpty()) {
            ctx.drawCenteredTextWithShadow(textRenderer, "§7No waypoints",
                    width / 2, height / 2 - 4, 0xFFFFFF);
            super.render(ctx, mouseX, mouseY, delta);
            return;
        }

        int startY = PAD + 22;
        int listW  = width - PAD * 2;

        for (int i = 0; i < VISIBLE; i++) {
            int idx = i + scrollOffset;
            if (idx >= waypoints.size()) break;

            ClientWaypoint wp = waypoints.get(idx);
            int y = startY + i * ENTRY_HEIGHT;

            // hover highlight
            boolean hovered = mouseX >= PAD && mouseX <= PAD + listW
                    && mouseY >= y && mouseY < y + ENTRY_HEIGHT - 2;

            ctx.fill(PAD, y, PAD + listW, y + ENTRY_HEIGHT - 2,
                    hovered ? 0x30FFFFFF : 0x18FFFFFF);

            // name
            ctx.drawTextWithShadow(textRenderer, wp.name,
                    PAD + 6, y + 5, 0xFFFFFF);

            // dim info
            String dimInfo = dimShort(wp.fromDim) + " → " + dimShort(wp.toDim);
            int dimW = textRenderer.getWidth(dimInfo);
            ctx.drawTextWithShadow(textRenderer, "§8" + dimInfo,
                    PAD + listW - dimW - 6, y + 5, 0xFFFFFF);
        }

        // scroll indicator
        int total = waypoints.size();
        if (total > VISIBLE) {
            int barH   = (int) ((float) VISIBLE / total * (VISIBLE * ENTRY_HEIGHT));
            int barY   = startY + (int) ((float) scrollOffset / total * (VISIBLE * ENTRY_HEIGHT));
            ctx.fill(width - PAD, startY, width - PAD + 2, startY + VISIBLE * ENTRY_HEIGHT, 0x20FFFFFF);
            ctx.fill(width - PAD, barY, width - PAD + 2, barY + barH, 0x80FFFFFF);
        }

        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int startY = PAD + 22;
        int listW  = width - PAD * 2;

        for (int i = 0; i < VISIBLE; i++) {
            int idx = i + scrollOffset;
            if (idx >= waypoints.size()) break;

            int y = startY + i * ENTRY_HEIGHT;
            if (mx >= PAD && mx <= PAD + listW && my >= y && my < y + ENTRY_HEIGHT - 2) {
                MinecraftClient.getInstance().setScreen(
                        new WaypointDetailScreen(waypoints.get(idx), this));
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double amount) {
        int max = Math.max(0, waypoints.size() - VISIBLE);
        scrollOffset = (int) Math.max(0, Math.min(max, scrollOffset - amount));
        return true;
    }

    @Override
    public boolean shouldPause() { return false; }

    private String dimShort(String dim) {
        if (dim == null || dim.isBlank()) return "?";
        if (dim.contains("overworld")) return "OW";
        if (dim.contains("nether"))    return "NE";
        if (dim.contains("the_end"))   return "END";
        return dim.contains(":") ? dim.split(":")[1] : dim;
    }
}