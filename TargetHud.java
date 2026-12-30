package com.newyears;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.*;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class NewYearsClient implements ClientModInitializer {

    public static KeyBinding openPanel;

    public static class Config {
        public static boolean wings = true;
        public static boolean hat = true;
        public static boolean aura = true;
        public static boolean killAura = false;
        public static float range = 4.0f;
    }

    @Override
    public void onInitializeClient() {
        openPanel = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.newyears.panel", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.newyears"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (openPanel.wasPressed()) client.setScreen(new PremiumPanel());
            tickKillAura(client);
        });

        WorldRenderEvents.LAST.register(this::renderVisuals);
    }

    private static long lastAttack = 0;

    private static void tickKillAura(MinecraftClient mc) {
        if (!Config.killAura || mc.player == null || mc.world == null) return;
        PlayerEntity target = null;
        double best = Config.range;
        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player || p.isDead()) continue;
            double d = mc.player.distanceTo(p);
            if (d < best) { best = d; target = p; }
        }
        if (target != null && System.currentTimeMillis() - lastAttack > 100) {
            mc.interactionManager.attackEntity(mc.player, target);
            mc.player.swingHand(Hand.MAIN_HAND);
            lastAttack = System.currentTimeMillis();
        }
    }

    private static void renderVisuals(WorldRenderContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        MatrixStack ms = ctx.matrixStack();
        Vec3d cam = ctx.camera().getPos();
        Vec3d pos = mc.player.getPos().subtract(cam);

        if (Config.hat) {
            ms.push();
            ms.translate(pos.x, pos.y + 2.2, pos.z);
            VertexConsumer vc = ctx.consumers().getBuffer(RenderLayer.getLines());
            ms.pop();
        }

        if (Config.wings) {
            ms.push();
            ms.translate(pos.x, pos.y + 1.5, pos.z);
            VertexConsumer vc = ctx.consumers().getBuffer(RenderLayer.getLines());
            ms.pop();
        }

        if (Config.aura) {
            mc.player.getWorld().addParticle(ParticleTypes.END_ROD,
                    mc.player.getX(), mc.player.getY() + 1.0, mc.player.getZ(),
                    0, 0.05, 0);
        }
    }

    public static class PremiumPanel extends Screen {
        private int tab = 0;
        private final String[] tabs = {"Visuals", "HUD", "Effects", "Settings"};

        public PremiumPanel() {
            super(Text.literal("New Years Launcher"));
        }

        @Override
        public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
            this.renderBackground(ctx, mouseX, mouseY, delta);
            int x = 30, y = 30, w = 320, h = 220;
            ctx.fill(x, y, x + w, y + h, 0xCC1A0033);

            for (int i = 0; i < tabs.length; i++) {
                int tx = x + 10 + i * 75;
                ctx.fill(tx, y + 10, tx + 70, y + 30, tab == i ? 0xFF6A0DAD : 0xAA2A004D);
                ctx.drawText(this.textRenderer, tabs[i], tx + 5, y + 16, 0xFFFFFF, false);
            }

            ctx.drawText(this.textRenderer, "New Years Launcher v1.0", x + 10, y + 50, 0x00FFFF, false);
            ctx.drawText(this.textRenderer, "Wings: " + Config.wings, x + 10, y + 70, 0xFFFFFF, false);
            ctx.drawText(this.textRenderer, "Hat: " + Config.hat, x + 10, y + 90, 0xFFFFFF, false);
            ctx.drawText(this.textRenderer, "Aura: " + Config.aura, x + 10, y + 110, 0xFFFFFF, false);
            ctx.drawText(this.textRenderer, "KillAura: " + Config.killAura, x + 10, y + 130,
                    Config.killAura ? 0x00FF00 : 0xFF0000, false);
        }

        @Override
        public boolean mouseClicked(double mx, double my, int button) {
            int x = 30, y = 30;
            for (int i = 0; i < tabs.length; i++) {
                int tx = x + 10 + i * 75;
                if (mx >= tx && mx <= tx + 70 && my >= y + 10 && my <= y + 30) {
                    tab = i;
                    return true;
                }
            }
            if (mx >= x + 10 && mx <= x + 200 && my >= y + 65 && my <= y + 80) { Config.wings = !Config.wings; return true; }
            if (mx >= x + 10 && mx <= x + 200 && my >= y + 85 && my <= y + 100) { Config.hat = !Config.hat; return true; }
            if (mx >= x + 10 && mx <= x + 200 && my >= y + 105 && my <= y + 120) { Config.aura = !Config.aura; return true; }
            if (mx >= x + 10 && mx <= x + 200 && my >= y + 125 && my <= y + 140) { Config.killAura = !Config.killAura; return true; }
            return super.mouseClicked(mx, my, button);
        }

        @Override
        public boolean shouldPause() { return false; }
    }
}
