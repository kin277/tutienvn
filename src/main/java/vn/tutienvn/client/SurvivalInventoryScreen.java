package vn.tutienvn.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import vn.tutienvn.cultivation.CultivationClientData;
import vn.tutienvn.cultivation.CultivationRealms;

/**
 * Survival inventory extension. Vanilla inventory slots and click handling
 * remain provided by InventoryScreen; the side panels add cultivation menus.
 */
public final class SurvivalInventoryScreen extends InventoryScreen {
    private static final String[] TABS = {
            "Tổng quan", "Tu luyện", "Trang bị", "Công pháp", "Đột phá"
    };
    private final int tab;

    public SurvivalInventoryScreen(Player player) { this(player, 0); }

    private SurvivalInventoryScreen(Player player, int tab) {
        super(player);
        this.tab = tab;
    }

    private int menuX() { return Math.max(4, leftPos - 158); }
    private int panelY() { return Math.max(4, topPos - 2); }
    private int detailX() { return Math.min(width - 202, leftPos + 182); }

    @Override
    protected void init() {
        super.init();
        int px = menuX();
        int py = panelY();
        for (int i = 0; i < TABS.length; i++) {
            final int selected = i;
            addRenderableWidget(Button.builder(Component.literal((i == tab ? "◆ " : "◇ ") + TABS[i]), b -> {
                if (minecraft.player != null) {
                    minecraft.setScreen(new SurvivalInventoryScreen(minecraft.player, selected));
                }
            }).bounds(px + 7, py + 34 + i * 27, 142, 21).build());
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        super.renderBg(g, partialTick, mouseX, mouseY);
        int px = menuX();
        int py = panelY();
        int dx = detailX();

        drawPanel(g, px, py, 156, 190);
        drawPanel(g, dx, py, 198, 190);

        g.drawString(font, Component.literal("TU TIÊN"), px + 12, py + 10, 0xFFFFD889);
        g.drawString(font, Component.literal("NHÂN VẬT"), dx + 12, py + 10, 0xFFFFD889);
        g.fill(px + 8, py + 27, px + 148, py + 28, 0xFF6E604A);
        g.fill(dx + 8, py + 27, dx + 190, py + 28, 0xFF6E604A);
    }

    private static void drawPanel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x + 2, y + 3, x + w + 2, y + h + 3, 0x50000000);
        g.fill(x, y, x + w, y + h, 0xE5101723);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xD91B2938);
        g.fill(x, y, x + w, y + 2, 0xFFE5C47D);
        g.fill(x, y + h - 2, x + w, y + h, 0xFF8D7044);
        g.fill(x, y, x + 2, y + h, 0xFF8D7044);
        g.fill(x + w - 2, y, x + w, y + h, 0xFF8D7044);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        super.renderLabels(g, mouseX, mouseY);
        int px = menuX() - leftPos;
        int py = panelY() - topPos;
        int dx = detailX() - leftPos;
        String heading = switch (tab) {
            case 1 -> "Trạng thái tu luyện";
            case 2 -> "Trang bị hiện tại";
            case 3 -> "Công pháp và kỹ năng";
            case 4 -> "Tiến độ đột phá";
            default -> "Thông tin cơ bản";
        };
        g.drawString(font, Component.literal("DANH MỤC"), px + 12, py + 20, 0xFF9DB6C9);
        g.drawString(font, Component.literal(heading), dx + 12, py + 37, 0xFFE9E1D2);

        Player p = minecraft.player;
        if (p == null) return;
        String[] rows = switch (tab) {
            case 1 -> new String[] {
                    "Cảnh giới: " + CultivationRealms.name(CultivationClientData.realm()),
                    "Tiểu cảnh: " + CultivationClientData.stage(),
                    "Linh khí: " + CultivationClientData.qi() + " / " + CultivationClientData.required(),
                    "Tĩnh tọa: Shift + đứng yên"
            };
            case 2 -> new String[] {
                    "Tay chính: " + shortName(p.getMainHandItem().getHoverName().getString()),
                    "Tay phụ: " + shortName(p.getOffhandItem().getHoverName().getString()),
                    "Giáp: " + p.getArmorValue(),
                    "Kinh nghiệm: cấp " + p.experienceLevel
            };
            case 3 -> new String[] {
                    "Công pháp đang tu: Chưa chọn",
                    "Kỹ năng chủ động: Chưa mở khóa",
                    "Kỹ năng bị động: Chưa mở khóa",
                    "Hệ thống công pháp đang phát triển"
            };
            case 4 -> new String[] {
                    "Cảnh giới: " + CultivationRealms.name(CultivationClientData.realm()),
                    "Linh khí hiện có: " + CultivationClientData.qi(),
                    "Linh khí cần: " + CultivationClientData.required(),
                    "Dùng /tutienvn breakthrough"
            };
            default -> new String[] {
                    "Sinh lực: " + Math.round(p.getHealth()) + "/" + Math.round(p.getMaxHealth()),
                    "Cảnh giới: " + CultivationRealms.name(CultivationClientData.realm()),
                    "Cấp kinh nghiệm: " + p.experienceLevel,
                    "Tọa độ: " + p.blockPosition().getX() + ", " + p.blockPosition().getY()
                            + ", " + p.blockPosition().getZ()
            };
        };
        int lineY = py + 56;
        for (String line : rows) {
            g.drawString(font, Component.literal(line), dx + 12, lineY, 0xFFD8E4EE);
            lineY += 17;
        }

        if (tab == 1 || tab == 4) {
            int bx = dx + 12;
            int by = py + 132;
            int bw = 172;
            g.fill(bx, by, bx + bw, by + 7, 0xFF090F18);
            double progress = Math.min(1.0D, CultivationClientData.qi()
                    / (double)Math.max(1L, CultivationClientData.required()));
            g.fill(bx + 1, by + 1, bx + 1 + (int)((bw - 2) * progress), by + 6, 0xFF48C6D5);
            g.drawString(font, Component.literal("TIẾN ĐỘ LINH KHÍ"), bx, by + 13, 0xFFA5EAF0);
        } else if (tab == 0) {
            g.drawString(font, Component.literal("Sinh tồn · Tu luyện · Khám phá"), dx + 12,
                    py + 132, 0xFFB9C7D5);
        }
    }

    private static String shortName(String value) {
        return value.length() > 19 ? value.substring(0, 18) + "…" : value;
    }
}
