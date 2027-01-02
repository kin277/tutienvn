package vn.tutienvn.cultivation;

import java.util.List;
import java.util.Optional;

/** Starter cultivation techniques; each path has a distinct combat identity. */
public final class TechniqueRegistry {
    public record Technique(String id, String name, String path, String element,
                            int minimumRealm, float bonusDamage) {}

    private static final List<Technique> TECHNIQUES = List.of(
            new Technique("sword_ki", "Kiếm Khí Quyết", "Kiếm tu", "Kim", 0, 1.5F),
            new Technique("body_temper", "Bất Động Thể", "Thể tu", "Thổ", 0, 1.0F),
            new Technique("flame_palm", "Xích Viêm Chưởng", "Pháp tu", "Hỏa", 0, 1.25F)
    );

    private TechniqueRegistry() {}
    public static List<Technique> all() { return TECHNIQUES; }
    public static Optional<Technique> find(String id) {
        return TECHNIQUES.stream().filter(value -> value.id().equals(id)).findFirst();
    }
    public static Technique startingTechnique() { return TECHNIQUES.getFirst(); }
}
