package dev.noxa.client;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

public final class NoxaHud implements HudElement {
    private final NoxaConfig config;
    private final ArrayDeque<Long> leftClicks = new ArrayDeque<>();
    private final ArrayDeque<Long> rightClicks = new ArrayDeque<>();
    private boolean leftWasDown;
    private boolean rightWasDown;

    public NoxaHud(NoxaConfig config) {
        this.config = config;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) {
            return;
        }

        // Count new presses for CPS.
        long now = System.currentTimeMillis();
        boolean left = client.options.keyAttack.isDown();
        boolean right = client.options.keyUse.isDown();
        if (left && !leftWasDown) leftClicks.add(now);
        if (right && !rightWasDown) rightClicks.add(now);
        leftWasDown = left;
        rightWasDown = right;
        while (!leftClicks.isEmpty() && now - leftClicks.peek() > 1000) leftClicks.remove();
        while (!rightClicks.isEmpty() && now - rightClicks.peek() > 1000) rightClicks.remove();

        if (!config.on(Feature.HUD) || client.gui.hud.isHidden()) {
            return;
        }
        int accent = accent(now);

        List<String> lines = new ArrayList<>();
        if (config.on(Feature.FPS)) lines.add("FPS  " + client.getFps());
        if (config.on(Feature.PING) && client.getConnection() != null) {
            PlayerInfo info = client.getConnection().getPlayerInfo(client.player.getUUID());
            if (info != null) lines.add("Ping  " + info.getLatency() + " ms");
        }
        if (config.on(Feature.CPS)) lines.add("CPS  " + leftClicks.size() + " | " + rightClicks.size());
        if (config.on(Feature.COORDINATES)) {
            BlockPos pos = client.player.blockPosition();
            lines.add("XYZ  " + pos.getX() + " / " + pos.getY() + " / " + pos.getZ());
        }
        if (config.on(Feature.TOGGLE_SPRINT)) lines.add("Sprint  ON");

        int width = client.font.width("NOXA CLIENT");
        for (String line : lines) {
            width = Math.max(width, client.font.width(line));
        }
        int bottom = 22 + lines.size() * 12;
        graphics.fill(4, 4, width + 16, bottom, 0xB00B0B14);
        graphics.fill(4, 4, 6, bottom, accent);
        graphics.text(client.font, "NOXA CLIENT", 10, 9, accent, true);
        int y = 22;
        for (String line : lines) {
            graphics.text(client.font, line, 10, y, 0xFFFFFFFF, true);
            y += 12;
        }

        if (config.on(Feature.KEYSTROKES)) {
            int top = bottom + 6;
            key(graphics, client, client.options.keyUp, "W", 26, top, 20, accent);
            key(graphics, client, client.options.keyLeft, "A", 4, top + 22, 20, accent);
            key(graphics, client, client.options.keyDown, "S", 26, top + 22, 20, accent);
            key(graphics, client, client.options.keyRight, "D", 48, top + 22, 20, accent);
            key(graphics, client, client.options.keyAttack, "LMB", 4, top + 44, 31, accent);
            key(graphics, client, client.options.keyUse, "RMB", 37, top + 44, 31, accent);
            key(graphics, client, client.options.keyJump, "SPACE", 4, top + 66, 64, accent);
        }

        if (config.on(Feature.ARMOR)) {
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                    EquipmentSlot.LEGS, EquipmentSlot.FEET};
            int x = graphics.guiWidth() - 22;
            int armorY = graphics.guiHeight() / 2 - 36;
            for (EquipmentSlot slot : slots) {
                ItemStack stack = client.player.getItemBySlot(slot);
                if (!stack.isEmpty()) {
                    graphics.item(stack, x, armorY);
                    if (stack.isDamageableItem()) {
                        String uses = Integer.toString(stack.getMaxDamage() - stack.getDamageValue());
                        graphics.text(client.font, uses, x - client.font.width(uses) - 3,
                                armorY + 4, 0xFFFFFFFF, true);
                    }
                }
                armorY += 18;
            }
        }

        if (config.on(Feature.CROSSHAIR)) {
            int cx = graphics.guiWidth() / 2;
            int cy = graphics.guiHeight() / 2;
            graphics.fill(cx - 8, cy, cx - 5, cy + 1, accent);
            graphics.fill(cx + 6, cy, cx + 9, cy + 1, accent);
            graphics.fill(cx, cy - 8, cx + 1, cy - 5, accent);
            graphics.fill(cx, cy + 6, cx + 1, cy + 9, accent);
        }
    }

    private int accent(long now) {
        if (!config.on(Feature.RAINBOW)) {
            return 0xFF9B6BFF;
        }
        double t = (now % 4000) / 4000.0 * Math.PI * 2;
        int r = (int) (170 + 85 * Math.sin(t));
        int g = (int) (170 + 85 * Math.sin(t + 2.094));
        int b = (int) (170 + 85 * Math.sin(t + 4.188));
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    private static void key(GuiGraphicsExtractor graphics, Minecraft client, KeyMapping key,
                            String label, int x, int y, int width, int accent) {
        graphics.fill(x, y, x + width, y + 20, key.isDown() ? accent : 0x900B0B14);
        graphics.text(client.font, label, x + (width - client.font.width(label)) / 2, y + 6,
                0xFFFFFFFF, true);
    }
}
