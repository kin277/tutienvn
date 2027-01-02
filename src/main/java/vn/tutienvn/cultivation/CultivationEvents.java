package vn.tutienvn.cultivation;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

/** Wires cultivation persistence, meditation, commands and client synchronization. */
public final class CultivationEvents {
    private CultivationEvents() {}

    public static void register() {
        AttachCapabilitiesEvent.Entities.BUS.addListener(CultivationEvents::attachPlayerData);
        PlayerEvent.Clone.BUS.addListener(CultivationEvents::copyOnRespawn);
        PlayerEvent.PlayerLoggedInEvent.BUS.addListener(CultivationEvents::onLogin);
        TickEvent.PlayerTickEvent.Post.BUS.addListener(CultivationEvents::onPlayerTick);
        RegisterCommandsEvent.BUS.addListener(CultivationEvents::registerCommands);
        CultivationCombatEvents.register();
    }

    private static void attachPlayerData(AttachCapabilitiesEvent.Entities event) {
        Entity entity = event.getObject();
        if (!(entity instanceof Player)) return;
        CultivationProvider provider = new CultivationProvider();
        event.addCapability(CultivationCapability.ID, provider);
        event.addListener(provider::invalidate);
    }

    private static void copyOnRespawn(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) return;
        event.getOriginal().reviveCaps();
        event.getOriginal().getCapability(CultivationCapability.INSTANCE).ifPresent(oldData ->
                event.getEntity().getCapability(CultivationCapability.INSTANCE)
                        .ifPresent(newData -> newData.copyFrom(oldData)));
        event.getOriginal().invalidateCaps();
    }

    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
            player.getCapability(CultivationCapability.INSTANCE).ifPresent(data ->
                    CultivationNetwork.sync(player, data));
        }
    }

    private static void onPlayerTick(TickEvent.PlayerTickEvent.Post event) {
        Player player = event.player();
        if (event.side().isClient() || player.level().isClientSide()) return;
        player.getCapability(CultivationCapability.INSTANCE).ifPresent(data -> {
            boolean meditating = player.isCrouching() && player.onGround()
                    && player.getDeltaMovement().horizontalDistanceSqr() < 0.0004D;
            if (meditating) {
                if (data.tickMeditation() && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                    CultivationNetwork.sync(serverPlayer, data);
                    player.displayClientMessage(Component.literal("§bTĩnh tọa: hấp thu 1 điểm linh khí."), true);
                }
            } else {
                data.stopMeditation();
            }
        });
    }

    private static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(net.minecraft.commands.Commands.literal("tutienvn")
                .then(net.minecraft.commands.Commands.literal("status").executes(context -> {
                    Player player = context.getSource().getPlayerOrException();
                    player.getCapability(CultivationCapability.INSTANCE).ifPresent(data ->
                            player.displayClientMessage(Component.literal(
                                    "§6[" + CultivationRealms.name(data.realmIndex()) + "] §fLinh khí: §b"
                                            + data.spiritualQi() + "§7 / §b" + data.qiRequiredForNextRealm()
                                            + " §8| §7Giữ Shift và đứng yên để tĩnh tọa."), false));
                    return 1;
                }))
                .then(net.minecraft.commands.Commands.literal("technique")
                        .then(net.minecraft.commands.Commands.argument("id",
                                com.mojang.brigadier.arguments.StringArgumentType.word())
                                .suggests((context, builder) -> {
                                    TechniqueRegistry.all().forEach(value -> builder.suggest(value.id()));
                                    return builder.buildFuture();
                                }).executes(context -> {
                                    Player player = context.getSource().getPlayerOrException();
                                    String id = com.mojang.brigadier.arguments.StringArgumentType.getString(context, "id");
                                    player.getCapability(CultivationCapability.INSTANCE).ifPresent(data -> {
                                        if (data.setTechnique(id)) {
                                            player.displayClientMessage(Component.literal("§bĐã trang bị công pháp: §f"
                                                    + TechniqueRegistry.find(id).orElseThrow().name()), false);
                                            if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer)
                                                CultivationNetwork.sync(serverPlayer, data);
                                        } else player.displayClientMessage(Component.literal("§cKhông tìm thấy công pháp."), false);
                                    });
                                    return 1;
                                })))
                .then(net.minecraft.commands.Commands.literal("breakthrough").executes(context -> {
                    Player player = context.getSource().getPlayerOrException();
                    player.getCapability(CultivationCapability.INSTANCE).ifPresent(data -> {
                        if (data.breakThrough()) {
                            player.displayClientMessage(Component.literal("§dĐột phá thành công! Cảnh giới mới: §6"
                                    + CultivationRealms.name(data.realmIndex())), false);
                            if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer)
                                CultivationNetwork.sync(serverPlayer, data);
                        } else if (data.realmIndex() >= CultivationRealms.NAMES.length - 1) {
                            player.displayClientMessage(Component.literal("§cBạn đã đạt Độ Kiếp; hệ thống phi thăng sẽ được triển khai ở giai đoạn sau."), false);
                        } else {
                            player.displayClientMessage(Component.literal("§cLinh khí chưa đủ. Cần "
                                    + data.qiRequiredForNextRealm() + " điểm để đột phá."), false);
                        }
                    });
                    return 1;
                })));
    }

    private static final class CultivationProvider implements ICapabilitySerializable<CompoundTag> {
        private final CultivationData backend = new CultivationData();
        private final LazyOptional<CultivationData> optional = LazyOptional.of(() -> backend);

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> capability, net.minecraft.core.Direction side) {
            return CultivationCapability.resolve(capability, optional);
        }
        @Override
        public CompoundTag serializeNBT(net.minecraft.core.HolderLookup.Provider provider) {
            return backend.serializeNBT(provider);
        }
        @Override
        public void deserializeNBT(net.minecraft.core.HolderLookup.Provider provider, CompoundTag tag) {
            backend.deserializeNBT(provider, tag);
        }
        private void invalidate() { optional.invalidate(); }
    }
}
