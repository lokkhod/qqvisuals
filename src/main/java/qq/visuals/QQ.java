package qq.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class QQ implements ClientModInitializer {
    public static KeyBinding menu, zoom;
    private static final KeyBinding.Category CATEGORY = KeyBinding.Category.create(Identifier.of("qqvisuals", "main"));

    @Override
    public void onInitializeClient() {
        Config.load();
        menu = key("qqvisuals: меню", GLFW.GLFW_KEY_RIGHT_SHIFT);
        zoom = key("qqvisuals: зум", GLFW.GLFW_KEY_C);
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.wasPressed()) mc.setScreen(new Menu());
            Effects.tick(mc);
        });
        HudElementRegistry.addLast(Identifier.of("qqvisuals", "hud"), (ctx, counter) -> Hud.render(ctx));
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient()) Effects.hit(player, entity);
            return ActionResult.PASS;
        });
    }

    private static KeyBinding key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(name, InputUtil.Type.KEYSYM, code, CATEGORY));
    }
}
