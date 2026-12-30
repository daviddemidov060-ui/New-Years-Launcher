package com.newyears;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class TargetHud implements ClientModInitializer {

    public static boolean targetHud = true;
    public static boolean handAura = true;
    public static boolean jumpEffect = true;

    private static KeyBinding menuKey;
    private static int animation = 0;
    private static boolean wasOnGround = true;
    private static int jumpFlash = 0;

    @Override
    public void onInitializeClient() {
        menuKey = KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                "key.newyears.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.MISC
            )
        );

        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            animation++;

            if (mc.player != null) {
                boolean onGround = mc.player.isOnGround();
                if (wasOnGround && !onGround && jumpEffect) {
                    jumpFlash = 12;
                }
                wasOnGround = onGround;
            } else {
                wasOnGround = true;
            }

            if (jumpFlash > 0) jumpFlash--;

            while (menuKey.wasPressed()) {
                mc.setScreen(new TargetMenu());
            }
        });

        HudElementRegistry.addLast(
            Identifier.of("newyears", "visual_hud"),
            (context, tickCounter) -> renderHud(context)
        );
    }

    private static void renderHud(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;

        int width = mc.getWindow().getScaledWidth();
        int height = mc.getWindow().getScaledHeight();
        int pulseColor = animation % 80 < 40 ? 0xFFB36CFF : 0xFF52CFFF;

        if (targetHud) {
            int x = width - 145;
            int y = 15;

            ctx.fill(x, y, x + 132, y + 58, 0xE817102B);
            ctx.fill(x, y, x + 132, y + 2, pulseColor);
            ctx.fill(x, y + 56, x + 132, y + 58, 0xFF573C91);

            ctx.drawText(mc.textRenderer, "NEW YEARS", x + 9, y + 8, 0xFFE7CEFF, false);
            ctx.drawText(mc.textRenderer, "VISUAL CLIENT", x + 9, y + 21, 0xFFBBA6D8, false);

            float health = mc.player.getHealth();
            float maxHealth = Math.max(1.0F, mc.player.getMaxHealth());
            float progress = Math.max(0, Math.min(1, health / maxHealth));

            ctx.fill(x + 9, y + 39, x + 122, y + 45, 0xFF332746);
            ctx.fill(x + 9, y + 39, x + 9 + (int)(113 * progress), y + 45, pulseColor);
            ctx.drawText(mc.textRenderer, "HP: " + (int)health, x + 9, y + 47, 0xFFFFFFFF, false);
        }

        // Decorative aura drawn on the HUD; it does not track or affect other players.
        if (handAura) {
            int cx = width / 2;
            int cy = height - 48;
            int color = animation % 40 < 20 ? 0xFFB66CFF : 0xFF55D8FF;

            ctx.fill(cx - 22, cy - 2, cx - 12, cy + 2, color);
            ctx.fill(cx + 12, cy - 2, cx + 22, cy + 2, color);
            ctx.fill(cx - 2, cy - 15, cx + 2, cy - 9, color);
            ctx.fill(cx - 2, cy + 9, cx + 2, cy + 15, color);
            ctx.fill(cx - 1, cy - 1, cx + 1, cy + 1, 0xFFFFFFFF);
        }

        // Short visual pulse when the local player jumps.
        if (jumpEffect && jumpFlash > 0) {
            int cx = width / 2;
            int cy = height / 2 + 28;
            int alpha = Math.min(220, jumpFlash * 18);
            int color = (alpha << 24) | 0x00A96CFF;
            ctx.fill(cx - 18, cy + 7, cx + 18, cy + 9, color);
            ctx.fill(cx - 13, cy + 3, cx + 13, cy + 5, color);
            ctx.fill(cx - 7, cy - 1, cx + 7, cy + 1, color);
        }
    }

    private static class TargetMenu extends Screen {
        protected TargetMenu() {
            super(Text.literal("New Years Client"));
        }

        @Override
        protected void init() {
            int center = width / 2;
            int top = height / 2 - 54;

            addDrawableChild(ButtonWidget.builder(
                Text.literal("Target HUD: " + (targetHud ? "ON" : "OFF")),
                button -> {
                    targetHud = !targetHud;
                    button.setMessage(Text.literal("Target HUD: " + (targetHud ? "ON" : "OFF")));
                }
            ).dimensions(center - 100, top, 200, 22).build());

            addDrawableChild(ButtonWidget.builder(
                Text.literal("Hand Aura: " + (handAura ? "ON" : "OFF")),
                button -> {
                    handAura = !handAura;
                    button.setMessage(Text.literal("Hand Aura: " + (handAura ? "ON" : "OFF")));
                }
            ).dimensions(center - 100, top + 28, 200, 22).build());

            addDrawableChild(ButtonWidget.builder(
                Text.literal("Jump Effect: " + (jumpEffect ? "ON" : "OFF")),
                button -> {
                    jumpEffect = !jumpEffect;
                    button.setMessage(Text.literal("Jump Effect: " + (jumpEffect ? "ON" : "OFF")));
                }
            ).dimensions(center - 100, top + 56, 200, 22).build());

            addDrawableChild(ButtonWidget.builder(
                Text.literal("CLOSE"),
                button -> close()
            ).dimensions(center - 100, top + 88, 200, 22).build());
        }

        @Override
        public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
            ctx.fill(0, 0, width, height, 0xCC080514);

            int center = width / 2;
            int top = height / 2 - 82;

            ctx.fill(center - 115, top, center + 115, top + 174, 0xF01B1230);
            ctx.fill(center - 115, top, center + 115, top + 3, 0xFFB36CFF);

            ctx.drawCenteredTextWithShadow(
                textRenderer,
                "✦ NEW YEARS CLIENT ✦",
                center,
                top + 13,
                0xFFE5C5FF
            );

            super.render(ctx, mouseX, mouseY, delta);
        }

        @Override
        public boolean shouldPause() {
            return false;
        }
    }
}
