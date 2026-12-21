
package com.newyears;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class NewYearsScreen extends Screen {

    public NewYearsScreen() {
        super(Text.literal("New Years Client"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int width = this.width;
        int height = this.height;

        context.fill(0, 0, width, height, 0xFF080817);

        int panelWidth = 420;
        int panelHeight = 270;
        int left = (width - panelWidth) / 2;
        int top = (height - panelHeight) / 2;

        context.fill(left, top, left + panelWidth, top + panelHeight, 0xFF111126);
        context.fill(left, top, left + panelWidth, top + 3, 0xFF9B5CFF);

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                "NEW YEARS CLIENT",
                width / 2,
                top + 22,
                0xFFC9A7FF
        );

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                "Visual client",
                width / 2,
                top + 43,
                0xFFAAAAC8
        );

        super.render(context, mouseX, mouseY, delta);
    }
}
