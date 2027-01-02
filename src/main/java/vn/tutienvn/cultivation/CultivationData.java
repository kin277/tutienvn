package vn.tutienvn.cultivation;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.util.INBTSerializable;

/** Persistent per-player cultivation progress. */
public final class CultivationData implements INBTSerializable<CompoundTag> {
    private static final String REALM_KEY = "RealmIndex";
    private static final String STAGE_KEY = "RealmStage";
    private static final String QI_KEY = "SpiritualQi";
    private static final String MEDITATION_KEY = "MeditationTicks";
    private static final String TECHNIQUE_KEY = "EquippedTechnique";
    private static final String MASTERY_KEY = "TechniqueMastery";

    private int realmIndex;
    private int realmStage = 1;
    private long spiritualQi;
    private int meditationTicks;
    private String techniqueId = TechniqueRegistry.startingTechnique().id();
    private int techniqueMastery;

    public int realmIndex() { return realmIndex; }
    public int realmStage() { return realmStage; }
    public long spiritualQi() { return spiritualQi; }
    public int meditationTicks() { return meditationTicks; }
    public String techniqueId() { return techniqueId; }
    public int techniqueMastery() { return techniqueMastery; }

    public boolean setTechnique(String id) {
        if (TechniqueRegistry.find(id).isEmpty()) return false;
        techniqueId = id;
        return true;
    }
    public void addTechniqueMastery(int amount) {
        if (amount > 0) techniqueMastery = Math.min(1000, techniqueMastery + amount);
    }

    public void addQi(long amount) {
        if (amount > 0) spiritualQi = spiritualQi > Long.MAX_VALUE - amount
                ? Long.MAX_VALUE : spiritualQi + amount;
    }

    public boolean canBreakThrough() { return spiritualQi >= qiRequiredForNextRealm(); }
    public long qiRequiredForNextRealm() { return 100L * (realmIndex + 1); }

    public boolean breakThrough() {
        if (realmIndex >= CultivationRealms.NAMES.length - 1 || !canBreakThrough()) return false;
        spiritualQi -= qiRequiredForNextRealm();
        realmIndex++;
        realmStage = 1;
        meditationTicks = 0;
        return true;
    }

    public boolean tickMeditation() {
        meditationTicks++;
        if (meditationTicks >= 100) {
            meditationTicks = 0;
            addQi(1);
            return true;
        }
        return false;
    }

    public void stopMeditation() { meditationTicks = 0; }
    public void copyFrom(CultivationData other) {
        realmIndex = other.realmIndex;
        realmStage = other.realmStage;
        spiritualQi = other.spiritualQi;
        techniqueId = other.techniqueId;
        techniqueMastery = other.techniqueMastery;
        meditationTicks = 0;
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putInt(REALM_KEY, realmIndex);
        tag.putInt(STAGE_KEY, realmStage);
        tag.putLong(QI_KEY, spiritualQi);
        tag.putInt(MEDITATION_KEY, meditationTicks);
        tag.putString(TECHNIQUE_KEY, techniqueId);
        tag.putInt(MASTERY_KEY, techniqueMastery);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        realmIndex = Math.max(0, Math.min(CultivationRealms.NAMES.length - 1, tag.getInt(REALM_KEY).orElse(0)));
        realmStage = Math.max(1, Math.min(9, tag.getInt(STAGE_KEY).orElse(1)));
        spiritualQi = Math.max(0L, tag.getLong(QI_KEY).orElse(0L));
        meditationTicks = Math.max(0, Math.min(99, tag.getInt(MEDITATION_KEY).orElse(0)));
        techniqueId = tag.getString(TECHNIQUE_KEY).orElse(TechniqueRegistry.startingTechnique().id());
        if (TechniqueRegistry.find(techniqueId).isEmpty()) techniqueId = TechniqueRegistry.startingTechnique().id();
        techniqueMastery = Math.max(0, Math.min(1000, tag.getInt(MASTERY_KEY).orElse(0)));
    }
}
