package dev.noxa.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class NoxaClient implements ClientModInitializer {
    private static KeyMapping toggleHud;
    private static boolean hudEnabled = true;

    @Override
    public void onInitializeClient() {
        toggleHud = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.noxa.toggle_hud",
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "key.category.noxa"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleHud.consumeClick()) {
                hudEnabled = !hudEnabled;
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            if (!hudEnabled) return;
            Minecraft client = Minecraft.getInstance();
            if (client.player == null || client.options.hideGui) return;

            int x = 8;
            int y = 8;
            drawContext.fill(x - 4, y - 4, x + 132, y + 49, 0x990B0B14);
            drawContext.fill(x - 4, y - 4, x + 132, y - 2, 0xFF9B6BFF);
            drawContext.drawString(client.font, Component.literal("NOXA CLIENT"), x, y, 0xFFC9A7FF, false);
            drawContext.drawString(client.font, Component.literal("FPS  " + client.getFps()), x, y + 14, 0xFFFFFFFF, false);
            drawContext.drawString(client.font, Component.literal(
                    "XYZ  " + (int) client.player.getX() + " / " +
                    (int) client.player.getY() + " / " + (int) client.player.getZ()
            ), x, y + 28, 0xFFD4D4E0, false);
        });
    }
}
