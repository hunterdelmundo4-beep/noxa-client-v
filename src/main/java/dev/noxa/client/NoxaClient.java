package dev.noxa.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public final class NoxaClient implements ClientModInitializer {
    public static final String MOD_ID = "noxa";

    private static boolean forcingSprint;

    @Override
    public void onInitializeClient() {
        NoxaConfig config = NoxaConfig.load();

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main"));
        KeyMapping openMenu = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.noxa.open_menu",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_RSHIFT,
                category));

        ClientTickEvents.START_CLIENT_TICK.register(client -> updateSprint(client, config));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.consumeClick()) {
                client.gui.setScreen(new NoxaMenuScreen(config, openMenu));
            }
        });

        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath(MOD_ID, "hud"),
                new NoxaHud(config));
    }

    private static void updateSprint(Minecraft client, NoxaConfig config) {
        KeyMapping sprint = client.options.keySprint;
        if (config.on(Feature.TOGGLE_SPRINT) && client.player != null) {
            if (!sprint.isDown()) {
                sprint.setDown(true);
            }
            forcingSprint = true;
        } else if (forcingSprint) {
            sprint.setDown(false);
            // With vanilla "Sprint: Toggle", releasing does nothing; a second press turns it off.
            if (sprint.isDown()) {
                sprint.setDown(true);
            }
            forcingSprint = false;
        }
    }
}
