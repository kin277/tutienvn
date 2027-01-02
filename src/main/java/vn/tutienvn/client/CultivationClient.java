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
import net.minecraftforge.client.gui.overlay.ForgeLayeredDraw;
import net.minecraftforge.event.TickEvent;
import org.lwjgl.glfw.GLFW;
import vn.tutienvn.cultivation.CultivationClientData;
import vn.tutienvn.cultivation.CultivationNetwork;
import vn.tutienvn.cultivation.CultivationRealms;

/** Survival-only cultivation HUD and inventory entry point. */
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
        // Creative uses CreativeModeInventoryScreen, not InventoryScreen. Only
        // intercept the ordinary survival inventory and leave Creative untouched.
        if (event.getNewScreen() instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen
                && mc.player != null && mc.gameMode != null
                && mc.gameMode.getPlayerMode() == GameType.SURVIVAL) {
            event.setNewScreen(new SurvivalInventoryScreen(mc.player));
        }
    }

    private static void registerKey(RegisterKeyMappingsEvent event) { event.register(OPEN_SCREEN); }

    private static void onClientTick(TickEvent.ClientTickEvent.Post event) {
        while (OPEN_SCREEN.consumeClick()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && mc.gameMode != null
                    && mc.gameMode.getPlayerMode() == GameType.SURVIVAL) {
                CultivationNetwork.requestRefresh();
                mc.setScreen(new CultivationScreen());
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
        final int x = 6, y = 6, w = 158, h = 55;
        final int gold = 0xFFE5C47D;
        final int mutedGold = 0xFF8D7044;

        // Compact portrait/status block: health, cultivation Qi and vanilla XP.
        g.fill(x + 2, y + 3, x + w + 2, y + h + 3, 0x50000000);
        g.fill(x, y, x + w, y + h, 0xE5101723);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xA91B2938);
        g.fill(x, y, x + w, y + 2, gold);
        g.fill(x, y + h - 2, x + w, y + h, mutedGold);
        g.fill(x, y, x + 2, y + h, mutedGold);
        g.fill(x + w - 2, y, x + w, y + h, mutedGold);

        g.fill(x + 7, y + 8, x + 31, y + 32, 0xFF101B2A);
        g.fill(x + 8, y + 9, x + 30, y + 10, gold);
        g.drawCenteredString(mc.font, Component.literal("道"), x + 19, y + 15, 0xFFFFE5A8);

        int textX = x + 37;
        String playerName = player.getName().getString();
        if (playerName.length() > 15) playerName = playerName.substring(0, 15);
        g.drawString(mc.font, Component.literal(playerName), textX, y + 5, 0xFFF4EAD5, false);
        g.drawString(mc.font, Component.literal(CultivationRealms.name(CultivationClientData.realm())
                + " · T" + CultivationClientData.stage()), textX, y + 16, gold, false);

        int barW = 112;
        drawBar(g, textX, y + 29, barW, 5,
                player.getHealth() / Math.max(1.0F, player.getMaxHealth()),
                0xFFE65D61, 0xFF48242D);
        g.drawString(mc.font, Component.literal("HP " + Math.round(player.getHealth())
                + "/" + Math.round(player.getMaxHealth())), textX, y + 35, 0xFFEBD9D5, false);

        drawBar(g, x + 8, y + 45, 93, 5,
                CultivationClientData.qi() / (double)Math.max(1L, CultivationClientData.required()),
                0xFF48C6D5, 0xFF193C4A);
        g.drawString(mc.font, Component.literal("Linh khí"), x + 105, y + 43, 0xFFA5EAF0, false);
        drawBar(g, x + 105, y + 51, 45, 2, player.experienceProgress,
                0xFF9BD36B, 0xFF263B27);

        // A separate tiny location readout is useful while exploring, without
        // pretending to be a minimap or taking over the vanilla screen.
        String coords = "X " + player.blockPosition().getX() + "  Z " + player.blockPosition().getZ();
        int locationWidth = mc.font.width(coords) + 16;
        int rx = mc.getWindow().getGuiScaledWidth() - locationWidth - 7;
        int ry = 7;
        g.fill(rx + 1, ry + 2, rx + locationWidth + 1, ry + 27, 0x50000000);
        g.fill(rx, ry, rx + locationWidth, ry + 25, 0xC9101723);
        g.fill(rx, ry, rx + locationWidth, ry + 1, mutedGold);
        g.drawString(mc.font, Component.literal("VỊ TRÍ"), rx + 8, ry + 4, gold, false);
        g.drawString(mc.font, Component.literal(coords), rx + 8, ry + 14, 0xFFD8E4EE, false);
    }

    private static void drawBar(GuiGraphics g, int x, int y, int width, int height,
                                double progress, int fillColor, int backgroundColor) {
        g.fill(x, y, x + width, y + height, 0xFF090F18);
        g.fill(x + 1, y + 1, x + width - 1, y + height - 1, backgroundColor);
        int innerWidth = width - 2;
        int filled = (int)Math.round(innerWidth * Math.max(0.0D, Math.min(1.0D, progress)));
        if (filled > 0) g.fill(x + 1, y + 1, x + 1 + filled, y + height - 1, fillColor);
    }
}
