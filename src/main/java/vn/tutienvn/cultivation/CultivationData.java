package vn.tutienvn.cultivation;

import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.util.INBTSerializable;

/**
 * Persistent per-player cultivation progress.
 *
 * Qi is stored as long-lived player data; meditation progress is transient and
 * deliberately reset whenever the player stops meditating.
 */
public final class CultivationData implements INBTSerializable<CompoundTag> {
    private static final String REALM_KEY = "RealmIndex";
    private static final String STAGE_KEY = "RealmStage";
    private static final String QI_KEY = "SpiritualQi";
    private static final String MEDITATION_KEY = "MeditationTicks";

    private int realmIndex;
    private int realmStage = 1;
    private long spiritualQi;
    private int meditationTicks;

    public int realmIndex() { return realmIndex; }
    public int realmStage() { return realmStage; }
    public long spiritualQi() { return spiritualQi; }
    public int meditationTicks() { return meditationTicks; }

    public void addQi(long amount) {
        if (amount > 0) spiritualQi = Math.min(Long.MAX_VALUE - amount, spiritualQi) + amount;
    }

    public boolean canBreakThrough() {
        return spiritualQi >= qiRequiredForNextRealm();
    }

    public long qiRequiredForNextRealm() {
        return 100L * (realmIndex + 1);
    }

    public boolean breakThrough() {
        if (realmIndex >= CultivationRealms.NAMES.length - 1 || !canBreakThrough()) return false;
        spiritualQi -= qiRequiredForNextRealm();
        realmIndex++;
        realmStage = 1;
        meditationTicks = 0;
        return true;
    }

    public void tickMeditation() {
        meditationTicks++;
        if (meditationTicks >= 100) {
            meditationTicks = 0;
            addQi(1);
        }
    }

    public void stopMeditation() {
        meditationTicks = 0;
    }

    public void copyFrom(CultivationData other) {
        this.realmIndex = other.realmIndex;
        this.realmStage = other.realmStage;
        this.spiritualQi = other.spiritualQi;
        this.meditationTicks = 0;
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putInt(REALM_KEY, realmIndex);
        tag.putInt(STAGE_KEY, realmStage);
        tag.putLong(QI_KEY, spiritualQi);
        tag.putInt(MEDITATION_KEY, meditationTicks);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        realmIndex = Math.max(0, Math.min(CultivationRealms.NAMES.length - 1, tag.getInt(REALM_KEY)));
        realmStage = Math.max(1, Math.min(9, tag.getInt(STAGE_KEY)));
        spiritualQi = Math.max(0L, tag.getLong(QI_KEY));
        meditationTicks = Math.max(0, Math.min(99, tag.getInt(MEDITATION_KEY)));
    }
}
