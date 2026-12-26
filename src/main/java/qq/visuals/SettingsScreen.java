package qq.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class SettingsScreen extends Screen {
    private final Feature feature;

    public SettingsScreen(Feature feature) { super(Text.literal(feature.title)); this.feature = feature; }

    @Override
    protected void init() {
        int y = 40;
        for (Setting s : feature.settings) {
            button("<", width / 2 - 100, y, 20, () -> s.change(-1));
            button(">", width / 2 + 80, y, 20, () -> s.change(1));
            y += 24;
        }
        if (feature == Feature.HIT_SOUND)
            button("Прослушать", width / 2 - 60, y, 120, () -> { if (client.player != null) Effects.playHit(client.player); });
        button("Назад", width / 2 - 60, y + 28, 120, () -> client.setScreen(new Menu()));
    }

    private void button(String text, int x, int y, int w, Runnable run) {
        addDrawableChild(ButtonWidget.builder(Text.literal(text), b -> run.run()).dimensions(x, y, w, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 18, 0xFF000000 | Config.rgb());
        int y = 46;
        for (Setting s : feature.settings) {
            ctx.drawCenteredTextWithShadow(textRenderer, s.text(), width / 2, y, 0xFFFFFFFF);
            y += 24;
        }
    }

    @Override public void removed() { Config.save(); }
    @Override public boolean shouldPause() { return false; }
}
