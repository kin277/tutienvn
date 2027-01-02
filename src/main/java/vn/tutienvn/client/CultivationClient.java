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
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraftforge.client.gui.overlay.ForgeLayeredDraw;
import net.minecraftforge.event.TickEvent;
import org.lwjgl.glfw.GLFW;
import vn.tutienvn.cultivation.CultivationClientData;
import vn.tutienvn.cultivation.CultivationNetwork;
import vn.tutienvn.cultivation.CultivationRealms;

/**
 * A compact cultivation status panel, deliberately limited to Survival.
 * It never replaces vanilla inventory, hotbar, crosshair or key bindings.
 */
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
        ScreenEvent.Opening.BUS.addListener(CultivationClient::onScreenOpening);
    }

    private static void onScreenOpening(ScreenEvent.Opening event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.getNewScreen() instanceof InventoryScreen
                && !(event.getNewScreen() instanceof SurvivalInventoryScreen)
                && mc.player != null && mc.gameMode != null
                && mc.gameMode.getPlayerMode() == GameType.SURVIVAL) {
            event.setNewScreen(new SurvivalInventoryScreen(mc.player));
        }
    }

    private static void registerKey(RegisterKeyMappingsEvent event) {
        event.register(OPEN_SCREEN);
    }

    private static void onClientTick(TickEvent.ClientTickEvent.Post event) {
        while (OPEN_SCREEN.consumeClick()) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player != null
                    && minecraft.gameMode != null
                    && minecraft.gameMode.getPlayerMode() == GameType.SURVIVAL) {
                CultivationNetwork.requestRefresh();
                minecraft.setScreen(new CultivationScreen());
            }
        }
    }

    private static void addHudLayer(AddGuiOverlayLayersEvent event) {
        event.getLayeredDraw().add(ForgeLayeredDraw.VANILLA_ROOT, HUD_ID, CultivationClient::renderHud);
    }

    private static void renderHud(GuiGraphics g, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null || mc.gameMode == null
                || mc.gameMode.getPlayerMode() != GameType.SURVIVAL) return;

        var player = mc.player;
        final int x = 7, y = 7, w = 174, h = 62;
        final int gold = 0xFFE5C47D;
        final int mutedGold = 0xFF8D7044;

        // Compact dark-glass MMORPG status panel. No hunger or armor readouts.
        g.fill(x + 2, y + 3, x + w + 2, y + h + 3, 0x50000000);
        g.fill(x, y, x + w, y + h, 0xE5101723);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xA91B2938);
        g.fill(x, y, x + w, y + 2, gold);
        g.fill(x, y + h - 2, x + w, y + h, mutedGold);
        g.fill(x, y, x + 2, y + h, mutedGold);
        g.fill(x + w - 2, y, x + w, y + h, mutedGold);

        g.fill(x + 7, y + 8, x + 34, y + 35, 0xFF101B2A);
        g.fill(x + 8, y + 9, x + 33, y + 10, gold);
        g.fill(x + 8, y + 33, x + 33, y + 34, mutedGold);
        g.drawCenteredString(mc.font, Component.literal("道"), x + 20, y + 16, 0xFFFFE5A8);

        String playerName = player.getName().getString();
        String realm = CultivationRealms.name(CultivationClientData.realm());
        g.drawString(mc.font, Component.literal(playerName), x + 40, y + 5, 0xFFF4EAD5, false);
        g.drawString(mc.font, Component.literal(realm + " · T" + CultivationClientData.stage()),
                x + 40, y + 16, gold, false);

        int barX = x + 40, barW = 126;
        drawBar(g, barX, y + 29, barW, 5,
                player.getHealth() / Math.max(1.0F, player.getMaxHealth()),
                0xFFE65D61, 0xFF48242D);
        g.drawString(mc.font, Component.literal("Sinh lực " + Math.round(player.getHealth())
                + "/" + Math.round(player.getMaxHealth())), barX, y + 35, 0xFFEBD9D5, false);

        double qi = CultivationClientData.qi();
        double required = Math.max(1L, CultivationClientData.required());
        drawBar(g, barX, y + 47, barW, 5, qi / required, 0xFF48C6D5, 0xFF193C4A);
        g.drawString(mc.font, Component.literal("Linh khí " + qi + "/" + required),
                barX, y + 53, 0xFFA5EAF0, false);

    }

    private static void drawBar(GuiGraphics g, int x, int y, int width, int height,
                                double progress, int fillColor, int backgroundColor) {
        g.fill(x, y, x + width, y + height, 0xFF090F18);
        g.fill(x + 1, y + 1, x + width - 1, y + height - 1, backgroundColor);
        int innerWidth = width - 2;
        int filled = (int) Math.round(innerWidth * Math.max(0.0D, Math.min(1.0D, progress)));
        if (filled > 0) g.fill(x + 1, y + 1, x + 1 + filled, y + height - 1, fillColor);
        g.fill(x + 1, y + 1, x + width - 1, y + 2, 0x558FFFFF);
    }
}
