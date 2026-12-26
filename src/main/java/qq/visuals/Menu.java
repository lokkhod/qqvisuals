package qq.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class Menu extends Screen {
    public Menu() { super(Text.literal("qqvisuals")); }

    @Override
    protected void init() {
        Feature[] all = Feature.values();
        int rows = (all.length + 3) / 4;
        int w = Math.min(120, (width - 10) / 4), h = Math.min(20, (height - 70) / rows);
        int left = (width - w * 4) / 2;
        for (int i = 0; i < all.length; i++) {
            Feature f = all[i];
            int x = left + i % 4 * w, y = 25 + i / 4 * h;
            boolean has = f.settings.length > 0;
            addDrawableChild(ButtonWidget.builder(label(f), b -> { f.on = !f.on; b.setMessage(label(f)); })
                    .dimensions(x, y, w - (has ? 20 : 2), h - 2).build());
            if (has) addDrawableChild(ButtonWidget.builder(Text.literal("⚙"), b -> client.setScreen(new SettingsScreen(f)))
                    .dimensions(x + w - 20, y, 18, h - 2).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Передвинуть HUD"), b -> client.setScreen(new HudEditor()))
                .dimensions(width / 2 - 125, 28 + rows * h, 120, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Сменить цвет"),
                        b -> Config.color = (Config.color + 1) % (Config.COLORS.length + 1))
                .dimensions(width / 2 + 5, 28 + rows * h, 120, 20).build());
    }

    private static Text label(Feature f) { return Text.literal((f.on ? "§a" : "§7") + f.title); }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, "qqvisuals", width / 2, 10, 0xFF000000 | Config.rgb());
    }

    @Override public void removed() { Config.save(); }
    @Override public boolean shouldPause() { return false; }
}
