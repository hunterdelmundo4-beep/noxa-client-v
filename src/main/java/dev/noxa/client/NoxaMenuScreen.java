package dev.noxa.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

public final class NoxaMenuScreen extends Screen {
    private final NoxaConfig config;
    private final KeyMapping openKey;

    public NoxaMenuScreen(NoxaConfig config, KeyMapping openKey) {
        super(Component.literal("NOXA CLIENT"));
        this.config = config;
        this.openKey = openKey;
    }

    @Override
    protected void init() {
        int top = this.height / 2 - 60;
        Feature[] features = Feature.values();
        for (int i = 0; i < features.length; i++) {
            Feature feature = features[i];
            int x = this.width / 2 - 122 + (i % 2) * 124;
            this.addRenderableWidget(Button.builder(label(feature), button -> {
                        config.toggle(feature);
                        button.setMessage(label(feature));
                    })
                    .bounds(x, top + (i / 2) * 22, 120, 20)
                    .build());
        }
        this.addRenderableWidget(Button.builder(Component.literal("Done"), button -> this.onClose())
                .bounds(this.width / 2 - 60, top + 116, 120, 20)
                .build());
    }

    private Component label(Feature feature) {
        return Component.literal(feature.title + ": " + (config.on(feature) ? "ON" : "OFF"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        int left = this.width / 2 - 132;
        int top = this.height / 2 - 92;
        graphics.fill(left, top, left + 264, top + 180, 0xD00B0B14);
        graphics.fill(left, top, left + 264, top + 2, 0xFF9B6BFF);
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(this.font, this.title, this.width / 2, top + 12, 0xFFC9A7FF);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (openKey.matches(event)) {
            this.onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
