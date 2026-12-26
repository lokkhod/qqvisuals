package qq.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Hud {
    private static int y;
    public static boolean editing;

    private static void at(Feature f, int x, int y, int w, int h) {
        f.bx = x + f.dx; f.by = y + f.dy; f.bw = w; f.bh = h;
    }

    private static boolean on(Feature f) { return f.on; }

    private static void box(DrawContext c, int x, int y, String s, int color) {
        var tr = MinecraftClient.getInstance().textRenderer;
        c.fill(x, y, x + tr.getWidth(s) + 6, y + 12, 0x90000000);
        c.drawTextWithShadow(tr, s, x + 3, y + 2, 0xFF000000 | color);
    }

    private static void line(DrawContext c, Feature f, String s) {
        if (!on(f)) return;
        at(f, 4, y, MinecraftClient.getInstance().textRenderer.getWidth(s) + 6, 12);
        box(c, f.bx, f.by, s, 0xFFFFFF);
        y += 13;
    }

    public static void render(DrawContext c) {
        var mc = MinecraftClient.getInstance();
        var p = mc.player;
        if (p == null || mc.options.hudHidden) return;
        int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight(), col = Config.rgb();
        y = 4;
        for (Feature f : Feature.values()) f.bw = 0;
        if (on(Feature.WATERMARK)) {
            at(Feature.WATERMARK, 4, y, mc.textRenderer.getWidth("qqvisuals") + 6, 12);
            box(c, Feature.WATERMARK.bx, Feature.WATERMARK.by, "qqvisuals", col);
            y += 13;
        }
        line(c, Feature.FPS, "FPS: " + mc.getCurrentFps());
        PlayerListEntry e = mc.getNetworkHandler() == null ? null : mc.getNetworkHandler().getPlayerListEntry(p.getUuid());
        line(c, Feature.PING, "Пинг: " + (e == null ? 0 : e.getLatency()) + " мс");
        line(c, Feature.COORDS, "XYZ: " + p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ());
        line(c, Feature.DIRECTION, "Смотришь: " + p.getHorizontalFacing().asString());
        line(c, Feature.SPEED, String.format("%.1f бл/с", Math.hypot(p.getX() - p.lastX, p.getZ() - p.lastZ) * 20));
        line(c, Feature.CLOCK, LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
        line(c, Feature.CPS, "CPS: " + Effects.clicks.size());
        line(c, Feature.TOTEMS, "Тотемы: " + p.getInventory().count(Items.TOTEM_OF_UNDYING));

        if (on(Feature.LIST)) {
            Feature l = Feature.LIST;
            int ly = 4;
            for (Feature f : Feature.values()) {
                if (!f.on) continue;
                if (ly > h / 2) break;
                box(c, w - mc.textRenderer.getWidth(f.title) - 10 + l.dx, ly + l.dy, f.title, col);
                ly += 12;
            }
            at(l, w - 100, 4, 96, ly - 4);
        }
        if (on(Feature.EFFECTS)) {
            Feature f = Feature.EFFECTS;
            int ey = h / 2 + 10;
            for (StatusEffectInstance s : p.getStatusEffects()) {
                int sec = s.getDuration() / 20;
                String t = s.getEffectType().value().getName().getString() + " " + (s.getAmplifier() + 1)
                        + (s.isInfinite() ? "" : String.format(" %d:%02d", sec / 60, sec % 60));
                box(c, w - mc.textRenderer.getWidth(t) - 10 + f.dx, ey + f.dy, t, 0xFFFFFF);
                ey += 13;
            }
            if (editing && ey == h / 2 + 10) box(c, w - 60 + f.dx, ey + f.dy, "Эффекты", col);
            at(f, w - 100, h / 2 + 10, 96, Math.max(12, ey - h / 2 - 10));
        }
        if (on(Feature.KEYS)) {
            var o = mc.options;
            at(Feature.KEYS, 4, h - 70, 64, 64);
            int x = Feature.KEYS.bx, by = Feature.KEYS.by;
            key(c, o.forwardKey, "W", x + 22, by, 20);
            key(c, o.leftKey, "A", x, by + 22, 20);
            key(c, o.backKey, "S", x + 22, by + 22, 20);
            key(c, o.rightKey, "D", x + 44, by + 22, 20);
            key(c, o.jumpKey, "___", x, by + 44, 64);
        }
        if (on(Feature.ARMOR)) {
            at(Feature.ARMOR, w / 2 + 95, h - 20, 72, 18);
            int x = Feature.ARMOR.bx, ay = Feature.ARMOR.by;
            for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack item = p.getEquippedStack(s);
                c.drawItem(item, x, ay);
                c.drawStackOverlay(mc.textRenderer, item, x, ay);
                x += 18;
            }
        }
        LivingEntity t = Effects.target != null ? Effects.target : editing ? p : null;
        if (on(Feature.TARGET_HUD) && t != null) {
            at(Feature.TARGET_HUD, w / 2 + 20, h / 2 + 20, 120, 34);
            int x = Feature.TARGET_HUD.bx, ty = Feature.TARGET_HUD.by;
            c.fill(x, ty, x + 120, ty + 34, 0xA0000000);
            c.drawTextWithShadow(mc.textRenderer, t.getName(), x + 5, ty + 4, 0xFFFFFFFF);
            c.drawTextWithShadow(mc.textRenderer, String.format("HP %.1f", t.getHealth()), x + 5, ty + 15, 0xFFFFFFFF);
            c.fill(x + 5, ty + 27, x + 5 + (int) (110 * Math.min(1, t.getHealth() / t.getMaxHealth())), ty + 30, 0xFF000000 | col);
        }
        if (on(Feature.CROSSHAIR) && mc.options.getPerspective().isFirstPerson()) {
            int x = w / 2, cy = h / 2, k = 0xFF000000 | col;
            int len = (int) Feature.CROSSHAIR.get(0), gap = (int) Feature.CROSSHAIR.get(1);
            c.fill(x - gap - len, cy, x - gap, cy + 1, k);
            c.fill(x + 1 + gap, cy, x + 1 + gap + len, cy + 1, k);
            c.fill(x, cy - gap - len, x + 1, cy - gap, k);
            c.fill(x, cy + 1 + gap, x + 1, cy + 1 + gap + len, k);
        }
    }

    private static void key(DrawContext c, KeyBinding k, String s, int x, int y, int w) {
        c.fill(x, y, x + w, y + 20, k.isPressed() ? 0xC0000000 | Config.rgb() : 0x90000000);
        c.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, s, x + w / 2, y + 6, 0xFFFFFFFF);
    }
}
