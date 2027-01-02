package vn.tutienvn.cultivation;

/** The nine mortal cultivation realms defined by the game specification. */
public final class CultivationRealms {
    public static final String[] NAMES = {
            "Luyện Khí", "Trúc Cơ", "Kim Đan", "Nguyên Anh", "Hóa Thần",
            "Luyện Hư", "Hợp Thể", "Đại Thừa", "Độ Kiếp"
    };

    private CultivationRealms() {}

    public static String name(int index) {
        if (index < 0 || index >= NAMES.length) return NAMES[0];
        return NAMES[index];
    }
}
