package vn.tutienvn.cultivation;

import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "tutienvn", bus = Mod.EventBusSubscriber.Bus.MOD)
public final class CultivationCapabilityRegistration {
    private CultivationCapabilityRegistration() {}

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.register(CultivationData.class);
    }
}
