package vn.tutienvn.progression;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Canonical progression data for prompt sections 5-7:
 * plane-specific ranks, cross-plane power comparison, and item/weapon taxonomy.
 *
 * This is data and rules foundation; it deliberately does not claim to implement
 * dimension travel, item registration, combat, or a full forging UI yet.
 */
public final class ProgressionCatalog {
    public enum Plane {
        MORTAL("Phàm Giới", "Luyện Khí", "Trúc Cơ", "Kim Đan", "Nguyên Anh", "Hóa Thần", "Luyện Hư", "Hợp Thể", "Đại Thừa", "Độ Kiếp"),
        SPIRIT("Linh Giới", "Linh Sĩ", "Linh Sư", "Linh Tướng", "Linh Vương", "Linh Hoàng", "Linh Tôn", "Linh Đế"),
        IMMORTAL("Tiên Giới", "Chân Tiên", "Thiên Tiên", "Kim Tiên", "Thái Ất", "Đại La", "Tiên Quân", "Tiên Vương", "Tiên Hoàng", "Tiên Đế"),
        DEMON("Ma Giới", "Ma Binh", "Ma Tướng", "Ma Soái", "Ma Vương", "Ma Hoàng", "Ma Tôn", "Ma Đế"),
        BEAST("Yêu Giới", "Yêu Binh", "Yêu Tướng", "Yêu Vương", "Yêu Hoàng", "Yêu Thánh", "Yêu Tổ"),
        UNDERWORLD("Minh Giới", "Âm Hồn", "Quỷ Tốt", "Quỷ Tướng", "Quỷ Vương", "Quỷ Đế", "Minh Chủ"),
        DRAGON("Long Giới", "Ấu Long", "Chân Long", "Cổ Long", "Tổ Long", "Long Đế"),
        BUDDHA("Phật Giới", "Sa Di", "La Hán", "Bồ Tát", "Phật Tôn", "Cổ Phật"),
        DIVINE("Thần Giới", "Thần Binh", "Thần Tướng", "Thần Vương", "Thần Hoàng", "Thần Đế"),
        CHAOS("Hỗn Độn Giới", "Hỗn Độn Sinh Linh", "Hỗn Độn Vương", "Hỗn Độn Chúa Tể", "Hỗn Độn Đế"),
        ANCIENT("Thái Cổ Giới", "Thái Cổ Sinh Linh", "Cổ Vương", "Cổ Hoàng", "Tổ Cảnh"),
        VOID("Vô Tận Hư Không", "Hư Không Hành Giả", "Không Chủ", "Hư Không Chúa Tể", "Hư Không Đế"),
        ORIGIN("Bản Nguyên Giới", "Đạo Sứ", "Đạo Quân", "Đạo Chủ", "Bản Nguyên Chưởng Khống Giả"),
        SUPREME("Chí Cao Thần Vực", "Chí Tôn", "Vô Thượng", "Siêu Thoát"),
        SWORD("Kiếm Giới", "Kiếm Tu", "Kiếm Tôn", "Kiếm Vương", "Kiếm Đế", "Kiếm Tổ"),
        OCEAN("Hải Thần Giới", "Hải Linh", "Hải Vương", "Hải Hoàng", "Hải Thần"),
        STELLAR("Tinh Thần Giới", "Tinh Sĩ", "Tinh Quân", "Tinh Vương", "Tinh Đế"),
        DREAM("Mộng Cảnh Giới", "Mộng Linh", "Mộng Chủ", "Huyễn Đế", "Mộng Đạo Chí Tôn");

        private final String displayName;
        private final List<String> ranks;

        Plane(String displayName, String... ranks) {
            this.displayName = displayName;
            this.ranks = List.of(ranks);
        }
        public String displayName() { return displayName; }
        public List<String> ranks() { return ranks; }
        public String rankName(int index) {
            if (index < 0 || index >= ranks.size()) throw new IndexOutOfBoundsException("Rank " + index + " for " + displayName);
            return ranks.get(index);
        }
    }

    public enum MinorStage {
        INITIAL("Sơ Kỳ"), MIDDLE("Trung Kỳ"), LATE("Hậu Kỳ"), GREAT_CIRCLE("Đại Viên Mãn");
        private final String displayName;
        MinorStage(String displayName) { this.displayName = displayName; }
        public String displayName() { return displayName; }
    }

    public enum ItemGrade {
        MORTAL("Phàm Phẩm"), SPIRIT("Linh Phẩm"), MYSTIC("Huyền Phẩm"), EARTH("Địa Phẩm"),
        HEAVEN("Thiên Phẩm"), KING("Vương Phẩm"), EMPEROR("Hoàng Phẩm"), SAINT("Thánh Phẩm"),
        QUASI_IMMORTAL("Chuẩn Tiên Khí"), IMMORTAL("Tiên Khí"), TRUE_IMMORTAL("Chân Tiên Khí"),
        IMMORTAL_KING("Tiên Vương Khí"), IMMORTAL_EMPEROR("Tiên Đế Khí"), DIVINE("Thần Khí"),
        CHAOS("Hỗn Độn Chí Bảo"), ANCIENT("Thái Cổ Thần Binh"), ORIGIN("Bản Nguyên Chí Bảo"),
        SUPREME("Vô Thượng Đạo Khí");
        private final String displayName;
        ItemGrade(String displayName) { this.displayName = displayName; }
        public String displayName() { return displayName; }
        public int ordinalPower() { return ordinal() * 4; }
    }

    public enum ItemQuality {
        LOW("Sơ Phẩm"), MID("Trung Phẩm"), HIGH("Thượng Phẩm"), PEAK("Cực Phẩm");
        private final String displayName;
        ItemQuality(String displayName) { this.displayName = displayName; }
        public String displayName() { return displayName; }
    }

    public enum WeaponType {
        SWORD("Kiếm"), SABER("Đao"), SPEAR("Thương"), HALBERD("Kích"), BOW("Cung"),
        CROSSBOW("Nỏ"), STAFF("Trượng"), DHARMA_WHEEL("Pháp Luân"), FLYING_SWORD("Phi Kiếm"),
        DUAL_SWORDS("Song Kiếm"), GAUNTLETS("Quyền Sáo"), SHIELD("Khiên"),
        DHARMA_TREASURE("Pháp Bảo"), DIVINE_WEAPON("Thần Khí"), NATAL_WEAPON("Vũ Khí Bản Mệnh");
        private final String displayName;
        WeaponType(String displayName) { this.displayName = displayName; }
        public String displayName() { return displayName; }
    }

    public enum EquipmentSlot {
        HEAD("Mũ"), CHEST("Giáp"), LEGS("Quần"), FEET("Giày"), HANDS("Găng Tay"),
        NECKLACE("Dây Chuyền"), RING("Nhẫn"), JADE_PENDANT("Ngọc Bội"), GUARDIAN_TREASURE("Hộ Thân Pháp Bảo");
        private final String displayName;
        EquipmentSlot(String displayName) { this.displayName = displayName; }
        public String displayName() { return displayName; }
    }

    /** Rank in a plane. The rank index is local to that plane, never a global level. */
    public record PlaneRank(Plane plane, int rankIndex, MinorStage stage) {
        public PlaneRank {
            Objects.requireNonNull(plane, "plane");
            Objects.requireNonNull(stage, "stage");
            if (rankIndex < 0 || rankIndex >= plane.ranks().size())
                throw new IllegalArgumentException("Invalid rank index for " + plane.displayName());
        }
        public String displayName() { return plane.rankName(rankIndex) + " · " + stage.displayName(); }
    }

    /** A comparable power estimate, not a promise that combat outcome is deterministic. */
    public record PowerProfile(PlaneRank rank, int cultivation, int foundation, int bloodline,
                               int physique, int technique, int law, int skill, int equipment,
                               int formation, int counterBonus, int planeAffinity) {
        public PowerProfile {
            Objects.requireNonNull(rank, "rank");
            if (cultivation < 0 || foundation < 0 || bloodline < 0 || physique < 0 || technique < 0
                    || law < 0 || skill < 0 || equipment < 0 || formation < 0 || counterBonus < 0)
                throw new IllegalArgumentException("Power profile components cannot be negative");
        }
    }

    public record ItemRating(ItemGrade grade, ItemQuality quality) {
        public ItemRating {
            Objects.requireNonNull(grade, "grade");
            Objects.requireNonNull(quality, "quality");
        }
        public int powerValue() { return grade.ordinalPower() + quality.ordinal(); }
        public String displayName() { return quality.displayName() + " " + grade.displayName(); }
    }

    private static final Map<Plane, Integer> PLANE_BASELINES;
    static {
        Map<Plane, Integer> baselines = new LinkedHashMap<>();
        // Baselines represent the pressure of the plane's laws, not automatic character strength.
        Plane[] planes = Plane.values();
        for (int i = 0; i < planes.length; i++) baselines.put(planes[i], i * 12);
        PLANE_BASELINES = Collections.unmodifiableMap(baselines);
        validateCatalog();
    }

    private ProgressionCatalog() {}

    public static List<Plane> planes() { return List.of(Plane.values()); }
    public static List<ItemGrade> itemGrades() { return List.of(ItemGrade.values()); }
    public static List<WeaponType> weaponTypes() { return List.of(WeaponType.values()); }
    public static List<EquipmentSlot> equipmentSlots() { return List.of(EquipmentSlot.values()); }

    /**
     * Cross-plane comparison combines local rank, cultivation and build dimensions.
     * Plane pressure penalizes an outsider when their affinity is below the destination baseline.
     */
    public static long estimatePower(PowerProfile profile) {
        Objects.requireNonNull(profile, "profile");
        int stageBonus = profile.rank().stage().ordinal() * 2;
        long localRank = (long) profile.rank().rankIndex() * 16L + stageBonus;
        long build = (long) profile.cultivation() + profile.foundation() + profile.bloodline()
                + profile.physique() + profile.technique() + profile.law() + profile.skill()
                + profile.equipment() + profile.formation() + profile.counterBonus();
        int pressure = PLANE_BASELINES.get(profile.rank().plane());
        int affinityDelta = profile.planeAffinity() - pressure;
        long suppression = affinityDelta >= 0 ? 0 : Math.min(120, -(long) affinityDelta);
        return Math.max(0, localRank + build - suppression);
    }

    public static int planePressure(Plane plane) {
        return PLANE_BASELINES.get(Objects.requireNonNull(plane, "plane"));
    }

    public static boolean canUseInPlane(ItemRating item, Plane destination, int compatibility) {
        Objects.requireNonNull(item, "item");
        Objects.requireNonNull(destination, "destination");
        int required = planePressure(destination);
        return item.powerValue() + Math.max(0, compatibility) >= required;
    }

    public static List<String> rankProgression(Plane plane) {
        Objects.requireNonNull(plane, "plane");
        List<String> result = new ArrayList<>();
        for (String rank : plane.ranks()) {
            for (MinorStage stage : MinorStage.values()) result.add(rank + " · " + stage.displayName());
        }
        return List.copyOf(result);
    }

    private static void validateCatalog() {
        if (Plane.values().length != 18) throw new ExceptionInInitializerError("Expected exactly 18 planes");
        if (ItemGrade.values().length != 18) throw new ExceptionInInitializerError("Expected exactly 18 item grades");
        if (ItemQuality.values().length != 4) throw new ExceptionInInitializerError("Expected four item qualities");
        if (WeaponType.values().length != 15) throw new ExceptionInInitializerError("Expected 15 weapon types");
        if (EquipmentSlot.values().length != 9) throw new ExceptionInInitializerError("Expected nine equipment slots");
        for (Plane plane : Plane.values()) if (plane.ranks().isEmpty())
            throw new ExceptionInInitializerError("Plane has no ranks: " + plane);
    }
}
