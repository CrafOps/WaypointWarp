package net.ppekkungz.waypointwarp.client.ui.screen;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.ppekkungz.waypointwarp.client.ui.ClientWaypoint;
import net.ppekkungz.waypointwarp.network.WaypointGuiPackets;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class WaypointInputScreen extends Screen {

    private final ClientWaypoint wp;
    private final String field;
    private final String label;
    private final Screen parent;
    private final String current;

    private TextFieldWidget input;

    // suggestion state
    private List<String> suggestions = new ArrayList<>();
    private int selectedSuggestion   = -1;
    private static final int MAX_SUGGEST = 6;
    private static final int SUGGEST_H   = 12;

    // fields ที่ต้อง suggest
    private static final Set<String> PARTICLE_FIELDS = Set.of("particle");
    private static final Set<String> SOUND_FIELDS    = Set.of("sound");
    private static final Set<String> ENTITY_FIELDS   = Set.of("summon");
    private static final Set<String> DIM_FIELDS      = Set.of("fromDim", "toDim");

    public WaypointInputScreen(ClientWaypoint wp, String field,
                               String current, String label, Screen parent) {
        super(Text.literal(label));
        this.wp      = wp;
        this.field   = field;
        this.current = current != null ? current : "";
        this.label   = label;
        this.parent  = parent;
    }

    @Override
    protected void init() {
        int cx = width / 2;
        int cy = height / 2;
        int fw = Math.min(240, width - 40);

        input = new TextFieldWidget(textRenderer,
                cx - fw / 2, cy - 10, fw, 20,
                Text.literal("value"));
        input.setText(current);
        input.setMaxLength(128);
        input.setFocused(true);
        input.setChangedListener(text -> updateSuggestions(text));
        addDrawableChild(input);

        int bw = fw / 2 - 2;

        addDrawableChild(ButtonWidget.builder(Text.literal("Confirm"), b -> confirm())
                .dimensions(cx - fw / 2 + 250, cy - 10, bw, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Cancel"),
                        b -> MinecraftClient.getInstance().setScreen(parent))
                .dimensions(cx + 2 + 128, cy + 16, bw, 20).build());

        // init suggestions
        updateSuggestions(current);
    }

    // ============================================================
    // SUGGESTIONS
    // ============================================================
    private void updateSuggestions(String text) {
        suggestions.clear();
        selectedSuggestion = -1;

        if (!needsSuggestion()) return;
        if (text.isBlank()) return;

        String query = text.toLowerCase();

        List<Identifier> pool = getPool();
        for (Identifier id : pool) {
            String full = id.toString();
            String path = id.getPath();
            if (full.contains(query) || path.contains(query)) {
                suggestions.add(full);
                if (suggestions.size() >= MAX_SUGGEST) break;
            }
        }
    }

    private boolean needsSuggestion() {
        return PARTICLE_FIELDS.contains(field)
                || SOUND_FIELDS.contains(field)
                || ENTITY_FIELDS.contains(field)
                || DIM_FIELDS.contains(field);
    }

    private List<Identifier> getPool() {
        if (PARTICLE_FIELDS.contains(field))
            return new ArrayList<>(Registries.PARTICLE_TYPE.getIds());
        if (SOUND_FIELDS.contains(field))
            return new ArrayList<>(Registries.SOUND_EVENT.getIds());
        if (ENTITY_FIELDS.contains(field))
            return new ArrayList<>(Registries.ENTITY_TYPE.getIds());
        if (DIM_FIELDS.contains(field)) {
            // dimension ดึงจาก server world keys ไม่ได้ใน client — fallback hardcode
            return List.of(
                    new Identifier("minecraft", "overworld"),
                    new Identifier("minecraft", "the_nether"),
                    new Identifier("minecraft", "the_end")
            );
        }
        return List.of();
    }

    // ============================================================
    // RENDER
    // ============================================================
    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fillGradient(0, 0, width, height, 0xD0101010, 0xD0101010);

        int cx = width / 2;
        int cy = height / 2;

        ctx.drawCenteredTextWithShadow(textRenderer, "§f" + label, cx, cy - 36, 0xFFFFFF);

        if (!current.isBlank()) {
            ctx.drawCenteredTextWithShadow(textRenderer,
                    "§8current: §7" + current, cx, cy - 24, 0xFFFFFF);
        }

        super.render(ctx, mouseX, mouseY, delta);

        // วาด dropdown suggestions ทับ widget
        if (!suggestions.isEmpty()) {
            int fw   = Math.min(240, width - 40);
            int sx   = cx - fw / 2;
            int sy   = cy + 12; // ใต้ input field

            // bg
            ctx.fill(sx, sy, sx + fw, sy + suggestions.size() * SUGGEST_H + 4, 0xF0181818);
            ctx.fill(sx, sy, sx + fw, sy + 1, 0x60FFFFFF);

            for (int i = 0; i < suggestions.size(); i++) {
                int ry = sy + 2 + i * SUGGEST_H;
                boolean sel = i == selectedSuggestion;
                boolean hov = mouseX >= sx && mouseX <= sx + fw
                        && mouseY >= ry && mouseY < ry + SUGGEST_H;

                if (sel || hov)
                    ctx.fill(sx, ry, sx + fw, ry + SUGGEST_H, 0x40FFFFFF);

                // ตัด namespace ออกถ้าเป็น minecraft: ให้ดูไม่รก
                String display = suggestions.get(i);
                if (display.startsWith("minecraft:"))
                    display = "§8mc:§7" + display.substring(10);
                else
                    display = "§7" + display;

                ctx.drawTextWithShadow(textRenderer, display, sx + 4, ry + 2, 0xFFFFFF);
            }
        }
    }

    // ============================================================
    // INPUT
    // ============================================================
    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        if (!suggestions.isEmpty()) {
            int cx = width / 2;
            int fw = Math.min(240, width - 40);
            int sx = cx - fw / 2;
            int sy = height / 2 + 12;

            for (int i = 0; i < suggestions.size(); i++) {
                int ry = sy + 2 + i * SUGGEST_H;
                if (mx >= sx && mx <= sx + fw && my >= ry && my < ry + SUGGEST_H) {
                    input.setText(suggestions.get(i));
                    suggestions.clear();
                    return true;
                }
            }
        }
        return super.mouseClicked(mx, my, btn);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // Tab / ↓ = เลื่อน suggestion ลง
        if ((keyCode == 258 || keyCode == 264) && !suggestions.isEmpty()) {
            selectedSuggestion = (selectedSuggestion + 1) % suggestions.size();
            return true;
        }
        // ↑ = เลื่อน suggestion ขึ้น
        if (keyCode == 265 && !suggestions.isEmpty()) {
            selectedSuggestion = (selectedSuggestion - 1 + suggestions.size()) % suggestions.size();
            return true;
        }
        // Enter = เลือก suggestion หรือ confirm
        if (keyCode == 257 || keyCode == 335) {
            if (selectedSuggestion >= 0 && selectedSuggestion < suggestions.size()) {
                input.setText(suggestions.get(selectedSuggestion));
                suggestions.clear();
                selectedSuggestion = -1;
            } else {
                confirm();
            }
            return true;
        }
        // Escape
        if (keyCode == 256) {
            if (!suggestions.isEmpty()) {
                suggestions.clear();
            } else {
                MinecraftClient.getInstance().setScreen(parent);
            }
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() { return false; }

    // ============================================================
    // CONFIRM
    // ============================================================
    private void confirm() {
        String value = input.getText().trim();
        if (!value.isBlank()) {
            PacketByteBuf buf = PacketByteBufs.create();
            buf.writeString(wp.name);
            buf.writeString(field);
            buf.writeString(value);
            ClientPlayNetworking.send(WaypointGuiPackets.EDIT_WAYPOINT_FIELD, buf);
            applyLocal(value);
        }
        MinecraftClient.getInstance().setScreen(parent);
    }

    private void applyLocal(String v) {
        try {
            switch (field) {
                case "radius"      -> wp.radius         = Double.parseDouble(v);
                case "fromX"       -> wp.fromX          = Double.parseDouble(v);
                case "fromY"       -> wp.fromY          = Double.parseDouble(v);
                case "fromZ"       -> wp.fromZ          = Double.parseDouble(v);
                case "toX"         -> wp.toX            = Double.parseDouble(v);
                case "toY"         -> wp.toY            = Double.parseDouble(v);
                case "toZ"         -> wp.toZ            = Double.parseDouble(v);
                case "toYaw"       -> wp.toYaw          = Float.parseFloat(v);
                case "toPitch"     -> wp.toPitch        = Float.parseFloat(v);
                case "fromDim"     -> wp.fromDim        = v;
                case "toDim"       -> wp.toDim          = v;
                case "sound"       -> wp.soundId        = v;
                case "particle"    -> wp.particleId     = v;
                case "soundVol"    -> wp.soundVolume    = Float.parseFloat(v);
                case "soundPitch"  -> wp.soundPitch     = Float.parseFloat(v);
                case "summon"      -> wp.summonEntityId = v;
                case "summonDy"    -> wp.summonDy       = Double.parseDouble(v);
            }
        } catch (NumberFormatException ignored) {}
    }
}