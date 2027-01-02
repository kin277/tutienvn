package vn.tutienvn.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.GameType;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.gui.overlay.ForgeLayeredDraw;
import net.minecraftforge.event.TickEvent;
import org.lwjgl.glfw.GLFW;
import vn.tutienvn.cultivation.CultivationClientData;
import vn.tutienvn.cultivation.CultivationNetwork;
import vn.tutienvn.cultivation.CultivationRealms;

/** Survival-only cultivation HUD and cultivation screen keybind. */
public final class CultivationClient {
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            ResourceLocation.fromNamespaceAndPath("tutienvn", "cultivation"));
    private static final KeyMapping OPEN_SCREEN = new KeyMapping(
            "key.tutienvn.cultivation", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, CATEGORY);
    private static final ResourceLocation HUD_ID =
            ResourceLocation.fromNamespaceAndPath("tutienvn", "cultivation_hud");

    private CultivationClient() {}

    public static void register() {
        RegisterKeyMappingsEvent.BUS.addListener(CultivationClient::registerKey);
        TickEvent.ClientTickEvent.Post.BUS.addListener(CultivationClient::onClientTick);
        AddGuiOverlayLayersEvent.BUS.addListener(CultivationClient::addHudLayer);
    }

    private static void registerKey(RegisterKeyMappingsEvent event) {
        event.register(OPEN_SCREEN);
    }

    private static void onClientTick(TickEvent.ClientTickEvent.Post event) {
        while (OPEN_SCREEN.consumeClick()) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player != null) {
                CultivationNetwork.requestRefresh();
                minecraft.setScreen(new CultivationScreen());
            }
        }
    }

    private static void addHudLayer(AddGuiOverlayLayersEvent event) {
        event.getLayeredDraw().add(ForgeLayeredDraw.VANILLA_ROOT, HUD_ID, CultivationClient::renderHud);
    }

    private static void renderHud(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.screen != null || minecraft.gameMode == null
                || minecraft.gameMode.getPlayerMode() != GameType.SURVIVAL) return;

        var player = minecraft.player;
        int x = 9;
        int y = 9;
        int width = 178;
        int height = 58;

        // Compact fantasy status card. The vanilla hotbar, crosshair and inventory remain untouched.
        graphics.fill(x + 2, y + 3, x + width + 2, y + height + 3, 0x44000000);
        graphics.fill(x, y, x + width, y + height, 0xC9101724);
        graphics.fill(x, y, x + width, y + 1, 0xFFE0B96C);
        graphics.fill(x, y + height - 1, x + width, y + height, 0xFF8C6B3E);
        graphics.fill(x, y, x + 1, y + height, 0xFF8C6B3E);
        graphics.fill(x + width - 1, y, x + width, y + height, 0xFF8C6B3E);

        // Dao seal emblem.
        graphics.fill(x + 7, y + 8, x + 34, y + 35, 0xFF25364A);
        graphics.fill(x + 8, y + 9, x + 33, y + 10, 0xFFD6B36B);
        graphics.drawCenteredString(minecraft.font, Component.literal("道"), x + 20, y + 15, 0xFFFFE0A0);

        String realm = CultivationRealms.name(CultivationClientData.realm());
        graphics.drawString(minecraft.font, Component.literal(player.getGameProfile().getName()),
                x + 41, y + 7, 0xFFF2E7CF, false);
        graphics.drawString(minecraft.font, Component.literal(realm),
                x + 41, y + 19, 0xFFFFD27A, false);

        int barX = x + 41;
        int barWidth = 128;
        drawBar(graphics, barX, y + 31, barWidth, 5,
                player.getHealth() / Math.max(1.0F, player.getMaxHealth()),
                0xFFE15B59, 0xFF48252C);
        graphics.drawString(minecraft.font,
                Component.literal("Sinh lực " + Math.round(player.getHealth()) + "/" + Math.round(player.getMaxHealth())),
                barX, y + 37, 0xFFE9D9D0, false);

        double qiRatio = CultivationClientData.qi()
                / (double) Math.max(1L, CultivationClientData.required());
        drawBar(graphics, barX, y + 48, barWidth, 5, qiRatio, 0xFF45C5D8, 0xFF193B4C);
        graphics.drawString(minecraft.font,
                Component.literal("Linh khí " + CultivationClientData.qi() + "/" + CultivationClientData.required()),
                x + 7, y + 42, 0xFF9DEBFA, false);
        graphics.drawString(minecraft.font,
                Component.literal("Đói " + player.getFoodData().getFoodLevel() + "  Giáp " + player.getArmorValue()),
                x + 41, y + 54, 0xFFC8D2DE, false);
    }

    private static void drawBar(GuiGraphics graphics, int x, int y, int width, int height,
                                double progress, int fillColor, int backgroundColor) {
        graphics.fill(x, y, x + width, y + height, backgroundColor);
        int filled = (int) Math.round(width * Math.max(0.0D, Math.min(1.0D, progress)));
        if (filled > 0) graphics.fill(x, y, x + filled, y + height, fillColor);
        graphics.fill(x, y, x + width, y + 1, 0x557FFFFFFF);
    }
}
