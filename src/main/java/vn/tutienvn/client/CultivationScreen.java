package vn.tutienvn.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import vn.tutienvn.cultivation.CultivationClientData;
import vn.tutienvn.cultivation.CultivationNetwork;
import vn.tutienvn.cultivation.CultivationRealms;

/** In-game cultivation panel. */
public final class CultivationScreen extends Screen {
    public CultivationScreen() { super(Component.literal("Bảng tu luyện")); }

    @Override
    protected void init() {
        int center = width / 2;
        addRenderableWidget(Button.builder(Component.literal("Làm mới"),
                button -> CultivationNetwork.requestRefresh())
                .bounds(center - 104, height / 2 + 48, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Đóng"), button -> onClose())
                .bounds(center + 4, height / 2 + 48, 100, 20).build());
        CultivationNetwork.requestRefresh();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Do not call Screen.renderBackground here: in 1.21.10 it requests a
        // blur pass, which may already have been requested during this frame.
        // A simple dim overlay is stable and avoids the duplicate-blur crash.
        graphics.fill(0, 0, width, height, 0x99000000);
        int left = width / 2 - 130;
        int top = height / 2 - 70;
        graphics.fill(left, top, left + 260, top + 104, 0xE8202533);
        graphics.fill(left + 1, top + 1, left + 259, top + 2, 0xFFB58A45);
        graphics.drawCenteredString(font, title, width / 2, top + 12, 0xFFFFD889);
        graphics.drawString(font, "Cảnh giới: " + CultivationRealms.name(CultivationClientData.realm()),
                left + 18, top + 36, 0xFFFFFFFF);
        graphics.drawString(font, "Tiểu cảnh: " + CultivationClientData.stage(),
                left + 18, top + 51, 0xFFB8C7E8);
        graphics.drawString(font, "Linh khí: " + CultivationClientData.qi()
                        + " / " + CultivationClientData.required(),
                left + 18, top + 66, 0xFF8BE4FF);
        int barX = left + 18, barY = top + 84, barWidth = 224;
        graphics.fill(barX, barY, barX + barWidth, barY + 7, 0xFF303747);
        double progress = Math.min(1.0, CultivationClientData.qi() / (double)CultivationClientData.required());
        graphics.fill(barX, barY, barX + (int)(barWidth * progress), barY + 7, 0xFF36B9A5);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
