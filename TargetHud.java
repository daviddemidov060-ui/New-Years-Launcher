
package com.newyears;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class TargetHud implements ClientModInitializer {

    public static boolean targetHud = true;
    public static boolean handAura = true;

    private static KeyBinding menuKey;
    private static int animation = 0;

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

        MinecraftClient client = MinecraftClient.getInstance();

        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            animation++;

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

        if (targetHud) {
            int x = width - 145;
            int y = 15;

            int color = animation % 80 < 40
                ? 0xFFB36CFF
                : 0xFF52CFFF;

            // Фон панели
            ctx.fill(x, y, x + 132, y + 58, 0xE817102B);

            // Светящиеся полосы
            ctx.fill(x, y, x + 132, y + 2, color);
            ctx.fill(x, y + 56, x + 132, y + 58, 0xFF573C91);

            // Заголовок
            ctx.drawText(
                mc.textRenderer,
                "NEW YEARS",
                x + 9, y + 8,
                0xFFE7CEFF,
                false
            );

            ctx.drawText(
                mc.textRenderer,
                "VISUAL CLIENT",
                x + 9, y + 21,
                0xFFBBA6D8,
                false
            );

            // Здоровье игрока
            float health = mc.player.getHealth();
            float maxHealth = mc.player.getMaxHealth();
            float progress = Math.max(0, Math.min(1, health / maxHealth));

            ctx.fill(x + 9, y + 39, x + 122, y + 45, 0xFF332746);
            ctx.fill(
                x + 9, y + 39,
                x + 9 + (int)(113 * progress), y + 45,
                color
            );

            ctx.drawText(
                mc.textRenderer,
                "HP: " + (int)health,
                x + 9, y + 47,
                0xFFFFFFFF,
                false
            );
        }

        // Декоративный индикатор ауры
        if (handAura) {
            int pulse = animation % 40;
            int color = pulse < 20 ? 0xFFB66CFF : 0xFF55D8FF;

            ctx.fill(8, 8, 11, 29, color);
            ctx.fill(12, 8, 20, 11, color);
            ctx.fill(12, 26, 20, 29, color);
        }
    }

    private static class TargetMenu extends Screen {

        protected TargetMenu() {
            super(Text.literal("New Years Client"));
        }

        @Override
        protected void init() {
            int center = width / 2;
            int top = height / 2 - 45;

            addDrawableChild(
                net.minecraft.client.gui.widget.ButtonWidget.builder(
                    Text.literal("Target HUD: " + (targetHud ? "ON" : "OFF")),
                    button -> {
                        targetHud = !targetHud;
                        button.setMessage(Text.literal(
                            "Target HUD: " + (targetHud ? "ON" : "OFF")
                        ));
                    }
                ).dimensions(center - 100, top, 200, 22).build()
            );

            addDrawableChild(
                net.minecraft.client.gui.widget.ButtonWidget.builder(
                    Text.literal("Hand Aura: " + (handAura ? "ON" : "OFF")),
                    button -> {
                        handAura = !handAura;
                        button.setMessage(Text.literal(
                            "Hand Aura: " + (handAura ? "ON" : "OFF")
                        ));
                    }
                ).dimensions(center - 100, top + 28, 200, 22).build()
            );

            addDrawableChild(
                net.minecraft.client.gui.widget.ButtonWidget.builder(
                    Text.literal("CLOSE"),
                    button -> close()
                ).dimensions(center - 100, top + 60, 200, 22).build()
            );
        }

        @Override
        public void render(
            DrawContext ctx,
            int mouseX,
            int mouseY,
            float delta
        ) {
            ctx.fill(0, 0, width, height, 0xCC080514);

            int center = width / 2;
            int top = height / 2 - 75;

            ctx.fill(
                center - 115, top,
                center + 115, top + 150,
                0xF01B1230
            );

            ctx.fill(
                center - 115, top,
                center + 115, top + 3,
                0xFFB36CFF
            );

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
