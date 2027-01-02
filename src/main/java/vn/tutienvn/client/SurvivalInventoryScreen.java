package vn.tutienvn.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import vn.tutienvn.cultivation.CultivationClientData;
import vn.tutienvn.cultivation.CultivationRealms;

/** Survival-only extension of vanilla inventory; all vanilla slots remain active. */
public final class SurvivalInventoryScreen extends InventoryScreen {
    private final int tab;

    public SurvivalInventoryScreen(Player player) { this(player, 0); }

    private SurvivalInventoryScreen(Player player, int tab) {
        super(player);
        this.tab = tab;
    }

    @Override
    protected void init() {
        super.init();
        int panelX = Math.max(4, leftPos - 150);
        int panelY = topPos + 5;
        String[] names = {"Tổng quan", "Tu luyện", "Trang bị", "Công pháp", "Đột phá"};
        for (int i = 0; i < names.length; i++) {
            final int selected = i;
            addRenderableWidget(Button.builder(Component.literal(names[i]), b -> {
                if (minecraft.player != null) minecraft.setScreen(new SurvivalInventoryScreen(minecraft.player, selected));
            }).bounds(panelX + 5, panelY + 7 + i * 25, 136, 20).build());
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        super.renderBg(g, partialTick, mouseX, mouseY);
        int panelX = Math.max(4, leftPos - 150);
        int panelY = topPos + 5;
        g.fill(panelX, panelY, panelX + 146, panelY + 206, 0xE5101723);
        g.fill(panelX, panelY, panelX + 146, panelY + 2, 0xFFE5C47D);
        g.fill(panelX, panelY + 204, panelX + 146, panelY + 206, 0xFF8D7044);
        g.fill(panelX, panelY, panelX + 2, panelY + 206, 0xFF8D7044);
        g.fill(panelX + 144, panelY, panelX + 146, panelY + 206, 0xFF8D7044);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        super.renderLabels(g, mouseX, mouseY);
        int panelX = Math.max(4, leftPos - 150);
        int panelY = 5;
        String heading = switch (tab) {
            case 1 -> "Trạng thái tu luyện";
            case 2 -> "Trang bị hiện tại";
            case 3 -> "Công pháp";
            case 4 -> "Đột phá cảnh giới";
            default -> "Thông tin nhân vật";
        };
        int textX = panelX + 8 - leftPos;
        g.drawString(font, Component.literal("TU TIÊN · NHÂN VẬT"), textX, panelY + 139, 0xFFFFD889);
        g.drawString(font, Component.literal(heading), textX, panelY + 151, 0xFFE9E1D2);
        String line1;
        String line2;
        String line3;
        switch (tab) {
            case 1 -> {
                line1 = "Cảnh giới: " + CultivationRealms.name(CultivationClientData.realm());
                line2 = "Tiểu cảnh: " + CultivationClientData.stage();
                line3 = "Linh khí: " + CultivationClientData.qi() + "/" + CultivationClientData.required();
            }
            case 2 -> {
                var p = minecraft.player;
                line1 = "Tay chính: " + p.getMainHandItem().getHoverName().getString();
                line2 = "Tay phụ: " + p.getOffhandItem().getHoverName().getString();
                line3 = "Giáp: " + p.getArmorValue();
            }
            case 3 -> {
                line1 = "Chưa trang bị công pháp.";
                line2 = "Mục công pháp sẽ kết nối";
                line3 = "với hệ thống kỹ năng sau.";
            }
            case 4 -> {
                line1 = "Cảnh giới hiện tại:";
                line2 = CultivationRealms.name(CultivationClientData.realm());
                line3 = "Tích đủ linh khí để đột phá.";
            }
            default -> {
                var p = minecraft.player;
                line1 = "Sinh lực: " + Math.round(p.getHealth()) + "/" + Math.round(p.getMaxHealth());
                line2 = "Cấp kinh nghiệm: " + p.experienceLevel;
                line3 = "Tọa độ: " + p.blockPosition().getX() + ", " + p.blockPosition().getY()
                        + ", " + p.blockPosition().getZ();
            }
        }
        g.drawString(font, Component.literal(line1), textX, panelY + 166, 0xFFD8E4EE);
        g.drawString(font, Component.literal(line2), textX, panelY + 178, 0xFFD8E4EE);
        g.drawString(font, Component.literal(line3), textX, panelY + 190, 0xFFD8E4EE);
    }
}
