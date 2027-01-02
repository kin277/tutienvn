package vn.tutienvn.cultivation;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

/** Combat progression: equipped techniques improve through successful player attacks. */
public final class CultivationCombatEvents {
    private CultivationCombatEvents() {}

    public static void register() {
        LivingHurtEvent.BUS.addListener(CultivationCombatEvents::onLivingHurt);
    }

    private static void onLivingHurt(LivingHurtEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer attacker)
                || event.getEntity() == attacker || event.getEntity().level().isClientSide()) return;

        attacker.getCapability(CultivationCapability.INSTANCE).ifPresent(data -> {
            TechniqueRegistry.find(data.techniqueId()).ifPresent(technique -> {
                if (data.realmIndex() < technique.minimumRealm()) return;
                float masteryBonus = Math.min(2.0F, data.techniqueMastery() / 10.0F);
                event.setAmount(event.getAmount() + technique.bonusDamage() + masteryBonus);
                data.addTechniqueMastery(1);
                CultivationNetwork.sync(attacker, data);
            });
        });
    }
}
