package com.newyears;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

/**
 * New Years Client: cosmetic HUD, menu, and local-player visual decorations.
 * No combat automation, player targeting, or anti-cheat functionality.
 */
public class TargetHud implements ClientModInitializer {

    public static boolean targetHud = true;
    public static boolean handAura = true;
    public static boolean jumpEffect = true;
    public static boolean wings = true;
    public static boolean chineseHat = true;

    private static KeyBinding menuKey;
    private static int animation = 0;
    private static boolean wasOnGround = true;
    private static int jumpFlash = 0;

    @Override
    public void onInitializeClient() {
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.newyears.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            animation++;
            if (client.player != null) {
                boolean onGround = client.player.isOnGround();
                if (wasOnGround && !onGround && jumpEffect) jumpFlash = 12;
                wasOnGround = onGround;
            }
            if (jumpFlash > 0) jumpFlash--;

            while (menuKey.wasPressed()) {
                client.setScreen(new TargetMenu());
            }
        });

        HudElementRegistry.addLast(
                Identifier.of("newyears", "visual_hud"),
                (context, tickCounter) -> renderHud(context)
        );

        WorldRenderEvents.AFTER_ENTITIES.register(context -> renderPlayerDecorations(context));
    }

    private static void renderHud(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;

        int width = mc.getWindow().getScaledWidth();
        int color = animation % 100 < 50 ? 0xFFB36CFF : 0xFF52CFFF;

        if (targetHud) {
            int x = width - 166;
            int y = 16;
            ctx.fill(x, y, x + 153, y + 67, 0xE817102B);
            ctx.fill(x, y, x + 153, y + 2, color);
            ctx.fill(x, y + 65, x + 153, y + 67, 0xFF573C91);
            ctx.fill(x, y, x + 1, y + 67, 0xFF7044A8);
            ctx.fill(x + 152, y, x + 153, y + 67, 0xFF7044A8);

            ctx.drawText(mc.textRenderer, "✦ NEW YEARS CLIENT", x + 9, y + 8, 0xFFEAD8FF, false);
            ctx.drawText(mc.textRenderer, "COSMIC VISUAL EDITION", x + 9, y + 21, 0xFFBBA6D8, false);

            float health = mc.player.getHealth();
            float maxHealth = Math.max(1.0f, mc.player.getMaxHealth());
            float progress = Math.max(0, Math.min(1, health / maxHealth));
            ctx.fill(x + 9, y + 40, x + 144, y + 47, 0xFF332746);
            ctx.fill(x + 9, y + 40, x + 9 + (int)(135 * progress), y + 47, color);
            ctx.drawText(mc.textRenderer, "HP " + (int)health + " / " + (int)maxHealth,
                    x + 9, y + 52, 0xFFFFFFFF, false);
        }

        if (handAura) {
            int pulse = animation % 40;
            int auraColor = pulse < 20 ? 0xFFB66CFF : 0xFF55D8FF;
            int x = 12;
            int y = mc.getWindow().getScaledHeight() - 42;
            ctx.fill(x, y, x + 28, y + 3, auraColor);
            ctx.fill(x, y + 25, x + 28, y + 28, auraColor);
            ctx.fill(x, y, x + 3, y + 28, auraColor);
            ctx.fill(x + 25, y, x + 28, y + 28, auraColor);
            ctx.drawText(mc.textRenderer, "AURA", x + 35, y + 9, 0xFFDCCBFF, false);
        }

        if (jumpEffect && jumpFlash > 0) {
            int h = mc.getWindow().getScaledHeight();
            int alpha = Math.min(180, jumpFlash * 15);
            int pulseColor = (alpha << 24) | 0x00A96CFF;
            ctx.fill(0, h - 5, width, h, pulseColor);
            ctx.fill(0, h - 5, width, h - 3, 0xFFB36CFF);
        }
    }

    private static void renderPlayerDecorations(
            net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;

        MatrixStack matrices = context.matrixStack();
        VertexConsumerProvider consumers = context.consumers();
        if (matrices == null || consumers == null) return;

        double x = mc.player.getX() - context.camera().getPos().x;
        double y = mc.player.getY() - context.camera().getPos().y;
        double z = mc.player.getZ() - context.camera().getPos().z;

        matrices.push();
        matrices.translate(x, y, z);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-mc.player.getYaw()));
        VertexConsumer lines = consumers.getBuffer(RenderLayer.getLines());

        if (wings) drawWings(matrices, lines);
        if (chineseHat) drawHat(matrices, lines);

        matrices.pop();
    }

    private static void drawWings(MatrixStack matrices, VertexConsumer out) {
        matrices.push();
        matrices.translate(0.0, 1.15, 0.22);
        feather(matrices, out, -0.10f, 0.02f, -0.05f, -0.72f, 0.62f, 0.02f);
        feather(matrices, out, -0.12f, 0.00f, -0.04f, -0.92f, 0.28f, 0.05f);
        feather(matrices, out, -0.10f,-0.02f, -0.03f, -0.80f,-0.12f, 0.04f);
        feather(matrices, out,  0.10f, 0.02f, -0.05f,  0.72f, 0.62f, 0.02f);
        feather(matrices, out,  0.12f, 0.00f, -0.04f,  0.92f, 0.28f, 0.05f);
        feather(matrices, out,  0.10f,-0.02f, -0.03f,  0.80f,-0.12f, 0.04f);
        matrices.pop();
    }

    private static void feather(MatrixStack matrices, VertexConsumer out,
                                float x1, float y1, float z1,
                                float x2, float y2, float z2) {
        Matrix4f m = matrices.peek().getPositionMatrix();
        line(out, m, x1, y1, z1, x2, y2, z2);
        line(out, m, x2, y2, z2, x2 * 0.82f, y2 - 0.12f, z2);
    }

    private static void drawHat(MatrixStack matrices, VertexConsumer out) {
        matrices.push();
        matrices.translate(0.0, 2.08, 0.0);
        Matrix4f m = matrices.peek().getPositionMatrix();
        line(out, m, -0.42f, 0, -0.34f, 0.42f, 0, -0.34f);
        line(out, m, 0.42f, 0, -0.34f, 0.42f, 0, 0.34f);
        line(out, m, 0.42f, 0, 0.34f, -0.42f, 0, 0.34f);
        line(out, m, -0.42f, 0, 0.34f, -0.42f, 0, -0.34f);
        line(out, m, -0.22f, 0.02f, -0.18f, -0.15f, 0.25f, -0.12f);
        line(out, m, -0.15f, 0.25f, -0.12f, 0.15f, 0.25f, -0.12f);
        line(out, m, 0.15f, 0.25f, -0.12f, 0.22f, 0.02f, -0.18f);
        line(out, m, 0.22f, 0.02f, -0.18f, -0.22f, 0.02f, -0.18f);
        line(out, m, -0.22f, 0.02f, 0.18f, -0.15f, 0.25f, 0.12f);
        line(out, m, -0.15f, 0.25f, 0.12f, 0.15f, 0.25f, 0.12f);
        line(out, m, 0.15f, 0.25f, 0.12f, 0.22f, 0.02f, 0.18f);
        line(out, m, 0.22f, 0.02f, 0.18f, -0.22f, 0.02f, 0.18f);
        matrices.pop();
    }

    private static void line(VertexConsumer out, Matrix4f m,
                             float x1, float y1, float z1,
                             float x2, float y2, float z2) {
        out.vertex(m, x1, y1, z1).color(0.72f, 0.35f, 1.0f, 1.0f);
        out.vertex(m, x2, y2, z2).color(0.25f, 0.82f, 1.0f, 1.0f);
    }

    private static class TargetMenu extends Screen {
        private int tab = 0;

        protected TargetMenu() {
            super(Text.literal("New Years Client"));
        }

        @Override
        protected void init() {
            clearChildren();
            int center = width / 2;
            int top = height / 2 - 65;

            addDrawableChild(ButtonWidget.builder(Text.literal(tab == 0 ? "✦ VISUALS •" : "✦ VISUALS"),
                    b -> { tab = 0; init(); }).dimensions(center - 150, top, 96, 22).build());
            addDrawableChild(ButtonWidget.builder(Text.literal(tab == 1 ? "HUD •" : "HUD"),
                    b -> { tab = 1; init(); }).dimensions(center - 50, top, 96, 22).build());
            addDrawableChild(ButtonWidget.builder(Text.literal(tab == 2 ? "EFFECTS •" : "EFFECTS"),
                    b -> { tab = 2; init(); }).dimensions(center + 50, top, 96, 22).build());

            int y = top + 36;
            if (tab == 0) {
                toggle(center, y, "3D Wings", () -> wings, v -> wings = v);
                toggle(center, y + 29, "Chinese Hat", () -> chineseHat, v -> chineseHat = v);
                toggle(center, y + 58, "Hand Aura", () -> handAura, v -> handAura = v);
            } else if (tab == 1) {
                toggle(center, y, "Target HUD", () -> targetHud, v -> targetHud = v);
            } else {
                toggle(center, y, "Jump Effect", () -> jumpEffect, v -> jumpEffect = v);
            }

            addDrawableChild(ButtonWidget.builder(Text.literal("CLOSE"),
                    b -> close()).dimensions(center - 70, top + 112, 140, 22).build());
        }

        private void toggle(int center, int y, String name,
                            java.util.function.BooleanSupplier getter,
                            java.util.function.Consumer<Boolean> setter) {
            boolean enabled = getter.getAsBoolean();
            addDrawableChild(ButtonWidget.builder(
                    Text.literal(name + ": " + (enabled ? "ON" : "OFF")),
                    b -> {
                        setter.accept(!getter.getAsBoolean());
                        b.setMessage(Text.literal(name + ": " +
                                (getter.getAsBoolean() ? "ON" : "OFF")));
                    }).dimensions(center - 105, y, 210, 22).build());
        }

        @Override
        public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
            ctx.fill(0, 0, width, height, 0xCC080514);
            int center = width / 2;
            int top = height / 2 - 90;
            ctx.fill(center - 165, top, center + 165, top + 160, 0xF01B1230);
            ctx.fill(center - 165, top, center + 165, top + 3, 0xFFB36CFF);
            ctx.fill(center - 165, top + 157, center + 165, top + 160, 0xFF52CFFF);
            ctx.drawCenteredTextWithShadow(textRenderer,
                    "✦ NEW YEARS CLIENT ✦", center, top + 12, 0xFFE5C5FF);
            ctx.drawCenteredTextWithShadow(textRenderer,
                    "PREMIUM COSMIC VISUALS", center, top + 25, 0xFFBBA6D8);
            super.render(ctx, mouseX, mouseY, delta);
        }

        @Override
        public boolean shouldPause() {
            return false;
        }
    }
}
