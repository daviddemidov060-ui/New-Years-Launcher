
package com.newyears;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;

public class TargetHud {

    public static void register() {
        HudRenderCallback.EVENT.register((context, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();

            if (client.player == null || client.world == null) return;

            PlayerEntity target = null;
            double bestDistance = 6.0;

            for (PlayerEntity player : client.world.getPlayers()) {
                if (player == client.player) continue;

                double distance = client.player.distanceTo(player);

                if (distance < bestDistance) {
                    bestDistance = distance;
                    target = player;
                }
            }

            if (target == null) return;

            draw(context, client, target);
        });
    }

    private static void draw(DrawContext context, MinecraftClient client,
                             PlayerEntity target) {
        int x = 15;
        int y = 35;

        context.fill(x, y, x + 190, y + 62, 0xDD111126);
        context.fill(x, y, x + 190, y + 2, 0xFF9B5CFF);

        context.drawTextWithShadow(
                client.textRenderer,
                target.getName(),
                x + 12, y + 12,
                0xFFFFFFFF
        );

        float health = MathHelper.clamp(
                target.getHealth() / target.getMaxHealth(), 0.0F, 1.0F
        );

        context.fill(x + 12, y + 35, x + 172, y + 43, 0xFF33334D);
        context.fill(x + 12, y + 35,
                x + 12 + (int)(160 * health), y + 43,
                0xFF9B5CFF);

        context.drawTextWithShadow(
                client.textRenderer,
                String.format("%.1f HP", target.getHealth()),
                x + 12, y + 47,
                0xFFD8B8FF
        );
    }
}

