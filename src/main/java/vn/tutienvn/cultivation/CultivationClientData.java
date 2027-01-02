package vn.tutienvn.cultivation;

/** Last server-confirmed cultivation snapshot displayed on the client. */
public final class CultivationClientData {
    private static int realm;
    private static int stage = 1;
    private static long qi;
    private static long required = 100;
    private static String technique = TechniqueRegistry.startingTechnique().id();
    private static int mastery;
    private CultivationClientData() {}

    public static void update(int newRealm, int newStage, long newQi, long newRequired,
                              String newTechnique, int newMastery) {
        realm = Math.max(0, Math.min(CultivationRealms.NAMES.length - 1, newRealm));
        stage = Math.max(1, Math.min(9, newStage));
        qi = Math.max(0L, newQi);
        required = Math.max(1L, newRequired);
        technique = TechniqueRegistry.find(newTechnique).isPresent()
                ? newTechnique : TechniqueRegistry.startingTechnique().id();
        mastery = Math.max(0, Math.min(1000, newMastery));
    }
    public static int realm() { return realm; }
    public static int stage() { return stage; }
    public static long qi() { return qi; }
    public static long required() { return required; }
    public static String technique() { return technique; }
    public static int mastery() { return mastery; }
}
