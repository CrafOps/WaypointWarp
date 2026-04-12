package net.ppekkungz.waypointwarp.client.ui.screen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.ppekkungz.waypointwarp.client.ui.ClientWaypoint;

import java.util.ArrayList;
import java.util.List;

public class WaypointEditScreen extends Screen {

    private final ClientWaypoint wp;
    private final Screen parent;

    private int scrollOffset = 0;
    private static final int ROW_H    = 24;
    private static final int VISIBLE  = 10;

    // field entries
    private record Entry(String label, String field, String value) {}
    private final List<Entry> entries = new ArrayList<>();

    public WaypointEditScreen(ClientWaypoint wp, Screen parent) {
        super(Text.literal("Edit: " + wp.name));
        this.wp     = wp;
        this.parent = parent;
    }

    private void buildEntries() {
        entries.clear();
        entries.add(new Entry("From X",      "fromX",      fmt(wp.fromX)));
        entries.add(new Entry("From Y",      "fromY",      fmt(wp.fromY)));
        entries.add(new Entry("From Z",      "fromZ",      fmt(wp.fromZ)));
        entries.add(new Entry("Radius",      "radius",     fmt(wp.radius)));
        entries.add(new Entry("To X",        "toX",        fmt(wp.toX)));
        entries.add(new Entry("To Y",        "toY",        fmt(wp.toY)));
        entries.add(new Entry("To Z",        "toZ",        fmt(wp.toZ)));
        entries.add(new Entry("Yaw",         "toYaw",      fmt(wp.toYaw)));
        entries.add(new Entry("Pitch",       "toPitch",    fmt(wp.toPitch)));
        entries.add(new Entry("From Dim",    "fromDim",    wp.fromDim));
        entries.add(new Entry("To Dim",      "toDim",      wp.toDim));
        entries.add(new Entry("Particle",    "particle",   wp.particleId));
        entries.add(new Entry("Sound",       "sound",      wp.soundId));
        entries.add(new Entry("Sound Vol",   "soundVol",   fmt(wp.soundVolume)));
        entries.add(new Entry("Sound Pitch", "soundPitch", fmt(wp.soundPitch)));
        entries.add(new Entry("Summon",      "summon",     wp.summonEntityId));
        entries.add(new Entry("Summon DY",   "summonDy",   fmt(wp.summonDy)));
    }

    @Override
    protected void init() {
        buildEntries();

        // Back
        addDrawableChild(ButtonWidget.builder(Text.literal("← Back"),
                        b -> MinecraftClient.getInstance().setScreen(parent))
                .dimensions(8, 8, 50, 16).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fillGradient(0, 0, width, height, 0xD0101010, 0xD0101010);

        ctx.drawCenteredTextWithShadow(textRenderer, "Edit  §8" + wp.name,
                width / 2, 12, 0xFFFFFF);

        int lx   = width / 2 - 120;
        int rw   = 240;
        int startY = 36;

        for (int i = 0; i < VISIBLE; i++) {
            int idx = i + scrollOffset;
            if (idx >= entries.size()) break;

            Entry e = entries.get(idx);
            int y = startY + i * ROW_H;

            boolean hovered = mouseX >= lx && mouseX <= lx + rw
                    && mouseY >= y && mouseY < y + ROW_H - 2;

            // row bg
            ctx.fill(lx, y, lx + rw, y + ROW_H - 2, hovered ? 0x30FFFFFF : 0x15FFFFFF);

            // label
            ctx.drawTextWithShadow(textRenderer, "§8" + e.label(), lx + 6, y + 7, 0xFFFFFF);

            // value — จัดชิดขวา
            String val = e.value().isBlank() ? "§8—" : "§f" + e.value();
            int vw = textRenderer.getWidth(val.replaceAll("§.", ""));
            ctx.drawTextWithShadow(textRenderer, val, lx + rw - vw - 20, y + 7, 0xFFFFFF);

            // arrow
            ctx.drawTextWithShadow(textRenderer, "§7›", lx + rw - 10, y + 7, 0xFFFFFF);
        }

        // scroll bar
        if (entries.size() > VISIBLE) {
            int totalH = VISIBLE * ROW_H;
            int barH   = (int) ((float) VISIBLE / entries.size() * totalH);
            int barY   = startY + (int) ((float) scrollOffset / entries.size() * totalH);
            ctx.fill(lx + rw + 2, startY, lx + rw + 4, startY + totalH, 0x20FFFFFF);
            ctx.fill(lx + rw + 2, barY,   lx + rw + 4, barY + barH,     0x70FFFFFF);
        }

        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        int lx     = width / 2 - 120;
        int rw     = 240;
        int startY = 36;

        for (int i = 0; i < VISIBLE; i++) {
            int idx = i + scrollOffset;
            if (idx >= entries.size()) break;

            int y = startY + i * ROW_H;
            if (mx >= lx && mx <= lx + rw && my >= y && my < y + ROW_H - 2) {
                Entry e = entries.get(idx);
                MinecraftClient.getInstance().setScreen(
                        new WaypointInputScreen(wp, e.field(), e.value(), e.label(), this));
                return true;
            }
        }
        return super.mouseClicked(mx, my, btn);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double amount) {
        int max = Math.max(0, entries.size() - VISIBLE);
        scrollOffset = (int) Math.max(0, Math.min(max, scrollOffset - amount));
        return true;
    }

    @Override
    public boolean shouldPause() { return false; }

    private String fmt(double v) { return "%.2f".formatted(v); }
    private String fmt(float v)  { return "%.2f".formatted(v); }
}