
package com.newyears;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class NewYearsScreen extends Screen {

    public NewYearsScreen() {
        super(Text.literal("NEW YEARS CLIENT"));
    }

    @Override
    protected void init() {
        int panelWidth = 340;
        int left = (width - panelWidth) / 2;
        int top = (height - 230) / 2;

        addDrawableChild(ButtonWidget.builder(Text.literal("VISUALS"), button -> {})
                .dimensions(left + 30, top + 75, 280, 25).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("HUD"), button -> {})
                .dimensions(left + 30, top + 110, 280, 25).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("CLOSE"), button -> close())
                .dimensions(left + 30, top + 165, 280, 25).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0x99000000);

        int panelWidth = 340;
        int panelHeight = 230;
        int left = (width - panelWidth) / 2;
        int top = (height - panelHeight) / 2;

        context.fill(left, top, left + panelWidth, top + panelHeight, 0xFF111126);
        context.fill(left, top, left + panelWidth, top + 3, 0xFF9B5CFF);

        context.drawCenteredTextWithShadow(textRenderer, "NEW YEARS CLIENT",
                width / 2, top + 22, 0xFFD8B8FF);

        context.drawCenteredTextWithShadow(textRenderer, "Visual experience",
                width / 2, top + 43, 0xFFAAAAC8);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        if (client != null) {
            client.setScreen(null);
        }
    }
}
