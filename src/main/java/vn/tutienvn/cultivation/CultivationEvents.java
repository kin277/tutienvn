package vn.tutienvn.cultivation;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;

@Mod.EventBusSubscriber(modid = "tutienvn")
public final class CultivationEvents {
    private CultivationEvents() {}

    @SubscribeEvent
    public static void attachPlayerData(AttachCapabilitiesEvent<Entity> event) {
        if (!(event.getObject() instanceof Player)) return;
        CultivationProvider provider = new CultivationProvider();
        event.addCapability(CultivationCapability.ID, provider);
        event.addListener(provider::invalidate);
    }

    @SubscribeEvent
    public static void copyOnRespawn(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) return;
        event.getOriginal().reviveCaps();
        event.getOriginal().getCapability(CultivationCapability.INSTANCE).ifPresent(oldData ->
                event.getEntity().getCapability(CultivationCapability.INSTANCE)
                        .ifPresent(newData -> newData.copyFrom(oldData)));
        event.getOriginal().invalidateCaps();
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide()) return;
        Player player = event.player;
        player.getCapability(CultivationCapability.INSTANCE).ifPresent(data -> {
            boolean meditating = player.isCrouching()
                    && player.onGround()
                    && player.getDeltaMovement().horizontalDistanceSqr() < 0.0004D;
            if (meditating) {
                data.tickMeditation();
                if (data.meditationTicks() == 0) {
                    player.displayClientMessage(Component.literal("§bTĩnh tọa: hấp thu 1 điểm linh khí."), true);
                }
            } else {
                data.stopMeditation();
            }
        });
    }

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("tutienvn")
                .then(Commands.literal("status").executes(context -> {
                    Player player = context.getSource().getPlayerOrException();
                    CultivationCapability.INSTANCE.getClass();
                    player.getCapability(CultivationCapability.INSTANCE).ifPresent(data -> {
                        String realm = CultivationRealms.name(data.realmIndex());
                        player.displayClientMessage(Component.literal(
                                "§6[" + realm + "] §fLinh khí: §b" + data.spiritualQi()
                                        + "§7 / §b" + data.qiRequiredForNextRealm()
                                        + " §8| §7Bấm Shift và đứng yên để tĩnh tọa."), false);
                    });
                    return 1;
                }))
                .then(Commands.literal("breakthrough").executes(context -> {
                    Player player = context.getSource().getPlayerOrException();
                    player.getCapability(CultivationCapability.INSTANCE).ifPresent(data -> {
                        if (data.breakThrough()) {
                            player.displayClientMessage(Component.literal(
                                    "§dĐột phá thành công! Cảnh giới mới: §6"
                                            + CultivationRealms.name(data.realmIndex())), false);
                        } else if (data.realmIndex() >= CultivationRealms.NAMES.length - 1) {
                            player.displayClientMessage(Component.literal("§cBạn đã đạt Độ Kiếp; hệ thống phi thăng sẽ được triển khai ở giai đoạn sau."), false);
                        } else {
                            player.displayClientMessage(Component.literal(
                                    "§cLinh khí chưa đủ. Cần " + data.qiRequiredForNextRealm()
                                            + " điểm để đột phá."), false);
                        }
                    });
                    return 1;
                })));
    }

    private static final class CultivationProvider implements ICapabilitySerializable<CompoundTag> {
        private final CultivationData backend = new CultivationData();
        private final LazyOptional<CultivationData> optional = LazyOptional.of(() -> backend);

        @Override
        public <T> LazyOptional<T> getCapability(net.minecraftforge.common.capabilities.Capability<T> capability,
                                                  net.minecraft.core.Direction side) {
            return CultivationCapability.resolve(capability, optional);
        }

        @Override
        public CompoundTag serializeNBT() {
            return backend.serializeNBT();
        }

        @Override
        public void deserializeNBT(CompoundTag tag) {
            backend.deserializeNBT(tag);
        }

        private void invalidate() {
            optional.invalidate();
        }
    }
}
