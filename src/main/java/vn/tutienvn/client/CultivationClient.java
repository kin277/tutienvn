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
import vn.tutienvn.cultivation.TechniqueRegistry;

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
        final int x = 5, y = 5, w = 132, h = 43;
        final int gold = 0xFFE4C47C;
        g.fill(x + 2, y + 2, x + w + 2, y + h + 3, 0x48000000);
        g.fill(x, y, x + w, y + h, 0xD9101B29);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xA9213040);
        g.fill(x, y, x + w, y + 1, gold);
        g.fill(x, y + h - 1, x + w, y + h, 0xFF80663F);

        g.fill(x + 6, y + 7, x + 27, y + 28, 0xFF111A25);
        g.drawCenteredString(mc.font, Component.literal("道"), x + 16, y + 13, 0xFFFFE8B2);
        String playerName = player.getName().getString();
        if (playerName.length() > 12) playerName = playerName.substring(0, 12);
        g.drawString(mc.font, Component.literal(playerName), x + 33, y + 4, 0xFFF4EAD5, false);
        g.drawString(mc.font, Component.literal(CultivationRealms.name(CultivationClientData.realm())
                + " · " + CultivationClientData.stage()), x + 33, y + 15, gold, false);
        bar(g, x + 33, y + 27, 91, 4,
                player.getHealth() / Math.max(1.0F, player.getMaxHealth()), 0xFFE15C65, 0xFF48242D);
        bar(g, x + 6, y + 34, 118, 4,
                CultivationClientData.qi() / (double)Math.max(1L, CultivationClientData.required()),
                0xFF42C4D3, 0xFF183B49);

        String coords = "X " + player.blockPosition().getX() + "  Z " + player.blockPosition().getZ();
        int rw = mc.font.width(coords) + 14;
        int rx = mc.getWindow().getGuiScaledWidth() - rw - 6;
        g.fill(rx + 1, 6 + 2, rx + rw + 1, 29, 0x48000000);
        g.fill(rx, 6, rx + rw, 27, 0xC9101B29);
        g.fill(rx, 6, rx + rw, 7, gold);
        g.drawString(mc.font, Component.literal("TỌA ĐỘ"), rx + 7, 9, gold, false);
        g.drawString(mc.font, Component.literal(coords), rx + 7, 18, 0xFFD8E4EE, false);

        // A discreet technique-progress strip sits above the hotbar, not over the hunger row.
        String techniqueName = TechniqueRegistry.find(CultivationClientData.technique())
                .map(TechniqueRegistry.Technique::name).orElse("Công pháp");
        int labelWidth = mc.font.width(techniqueName);
        int center = mc.getWindow().getGuiScaledWidth() / 2;
        int bx = center - 61;
        int by = mc.getWindow().getGuiScaledHeight() - 54;
        g.fill(bx - 4, by - 11, bx + 126, by + 7, 0xA9101B29);
        g.drawCenteredString(mc.font, Component.literal(techniqueName + " · " + CultivationClientData.mastery()),
                center, by - 9, 0xFFE8D8B8);
        bar(g, bx, by, 122, 4, CultivationClientData.mastery() / 1000.0D,
                0xFFB89550, 0xFF403526);
    }

    private static void bar(GuiGraphics g, int x, int y, int width, int height,
                            double progress, int fillColor, int backgroundColor) {
        g.fill(x, y, x + width, y + height, 0xFF090F18);
        g.fill(x + 1, y + 1, x + width - 1, y + height - 1, backgroundColor);
        int filled = (int)Math.round((width - 2) * Math.max(0.0D, Math.min(1.0D, progress)));
        if (filled > 0) g.fill(x + 1, y + 1, x + 1 + filled, y + height - 1, fillColor);
    }
}
