package qq.visuals;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class HudEditor extends Screen {
    private Feature held;
    private double grabX, grabY;

    public HudEditor() { super(Text.literal("HUD")); }

    @Override
    protected void init() {
        Hud.editing = true;
        addDrawableChild(ButtonWidget.builder(Text.literal("Сбросить позиции"), b -> {
            for (Feature f : Feature.values()) { f.dx = 0; f.dy = 0; }
        }).dimensions(width / 2 - 60, height / 2 - 40, 120, 20).build());
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        for (Feature f : Feature.values()) {
            if (f.on && f.bw > 0 && click.x() >= f.bx && click.x() < f.bx + f.bw && click.y() >= f.by && click.y() < f.by + f.bh) {
                held = f;
                grabX = click.x() - f.dx;
                grabY = click.y() - f.dy;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (held == null) return super.mouseDragged(click, offsetX, offsetY);
        held.dx = (int) (click.x() - grabX);
        held.dy = (int) (click.y() - grabY);
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        held = null;
        return super.mouseReleased(click);
    }

    @Override public void renderBackground(DrawContext ctx, int mx, int my, float delta) { }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, "Перетаскивай мышкой. Esc: сохранить", width / 2, height / 2 - 55, 0xFFFFFFFF);
        for (Feature f : Feature.values())
            if (f.on && f.bw > 0) ctx.fill(f.bx, f.by, f.bx + f.bw, f.by + f.bh, 0x40FFFFFF);
    }

    @Override public void removed() { Hud.editing = false; Config.save(); }
    @Override public boolean shouldPause() { return false; }
}
