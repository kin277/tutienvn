package vn.tutienvn.cultivation;

import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;

/** Registers the cultivation capability with Forge 1.21.10. */
public final class CultivationCapabilityRegistration {
    private CultivationCapabilityRegistration() {}

    public static void register() {
        RegisterCapabilitiesEvent.BUS.addListener(CultivationCapabilityRegistration::registerCapabilities);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.register(CultivationData.class);
    }
}
