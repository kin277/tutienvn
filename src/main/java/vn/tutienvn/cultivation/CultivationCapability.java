package vn.tutienvn.cultivation;

import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.util.LazyOptional;

public final class CultivationCapability {
    public static final Capability<CultivationData> INSTANCE =
            CapabilityManager.get(new CapabilityToken<>() {});
    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath("tutienvn", "cultivation");

    private CultivationCapability() {}

    public static <T> LazyOptional<T> resolve(Capability<T> requested, LazyOptional<CultivationData> data) {
        return INSTANCE.orEmpty(requested, data);
    }
}
