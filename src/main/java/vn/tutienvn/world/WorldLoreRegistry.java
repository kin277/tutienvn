package vn.tutienvn.world;

import java.util.List;

/** Data catalogue for major regions and diverse playable/NPC races. */
public final class WorldLoreRegistry {
    public record Region(String id, String name, String dominantRace, String terrain,
            String resources, String rulingPowers, String danger, String historyHook) {}
    public record Race(String id, String name, String lifespan, String forms, String bloodline,
            String talent, String cultivation, String culture, String diplomacy,
            String strength, String weakness, String evolution) {}

    private static final List<Region> REGIONS = List.of(
        new Region("human_ancient","Nhân Tộc Cổ Vực","Nhân tộc","Sơn hà, cổ thành, linh mạch","Linh thạch, linh dược, di tích","Các hoàng triều và cổ tông","Đại Hung","Tàn tích các triều đại tranh đoạt long mạch."),
        new Region("demon_mountain","Yêu Tộc Thập Vạn Đại Sơn","Yêu tộc","Rừng cổ, núi linh thú","Yêu đan, linh mộc, huyết tinh","Yêu đình và các bộ lạc","Đại Hung","Cổ huyết mạch đang thức tỉnh."),
        new Region("nine_hells","Ma Tộc Cửu U Ma Vực","Ma tộc","Địa uyên, ma hà","Ma tinh, âm sát","Ma điện và ma quốc","Tuyệt Địa","Phong ấn cổ xưa có dấu hiệu suy yếu."),
        new Region("dragon_ancestral","Long Tộc Tổ Vực","Long tộc","Tổ sơn, long mạch","Long tủy, tổ kim","Long cung và các chi tộc","Cấm Khu","Tranh chấp quyền kế thừa tổ long."),
        new Region("phoenix_heaven","Phượng Hoàng Thiên Vực","Phượng tộc","Hỏa sơn, ngô đồng lâm","Phượng huyết, hỏa tinh","Phượng đình","Đại Hung","Niết bàn cổ tổ để lại truyền thừa."),
        new Region("divine_ruins","Thần Tộc Thần Khư","Thần tộc","Thần điện đổ nát","Thần tinh, thần văn","Các thần hệ","Cấm Khu","Di sản một thần hệ đã biến mất."),
        new Region("underworld","Minh Tộc U Minh Vực","Minh tộc","U hà, minh thổ","Minh tinh, hồn thạch","Minh phủ","Tuyệt Địa","Cửa luân hồi bị nhiễu loạn."),
        new Region("endless_sea","Hải Tộc Vô Tận Hải","Hải tộc","Quần đảo, vực sâu","San hô linh, thủy tinh","Thủy cung và hải minh","Nguy Hiểm","Dòng hải lưu nối tới dị giới."),
        new Region("myriad_spirits","Linh Tộc Vạn Linh Vực","Linh tộc","Rừng linh, thung lũng","Linh mộc, nguyên dịch","Linh đình","Nguy Hiểm","Một vùng đất đang sinh ra linh trí."),
        new Region("primordial","Cổ Tộc Thái Cổ Vực","Cổ tộc","Di tích thái cổ","Cổ cốt, tổ huyết","Cổ tộc thế gia","Đại Hung","Bia đá ghi lại lịch sử bị xóa."),
        new Region("chaos_sea","Hỗn Độn Hải","Hỗn Độn tộc","Biển năng lượng hỗn độn","Hỗn độn tinh sa","Các hạm đội và đạo thống","Vô Thượng Tuyệt Địa","Có lối đi chưa ổn định giữa các vị diện."),
        new Region("blood_prison","Huyết Ngục","Huyết tộc","Huyết hồ, sa mạc đỏ","Huyết tinh, huyết liên","Huyết thành","Tuyệt Địa","Huyết nguyệt chu kỳ dài sắp xuất hiện."),
        new Region("ghost_abyss","Quỷ Uyên","Quỷ tộc","Hẻm vực âm u","Quỷ tinh, âm mộc","Quỷ thành và bộ tộc","Cấm Khu","Tiếng gọi từ tầng sâu chưa được giải mã."),
        new Region("holy_light","Thánh Quang Vực","Thiên sứ tộc","Thánh sơn, quang nguyên","Quang tinh, thánh dịch","Các thánh điện","Đại Hung","Các phe bất đồng về lời tiên tri."),
        new Region("ancient_mountains","Viễn Cổ Sơn Mạch","Cự nhân tộc","Sơn mạch khổng lồ","Khoáng thạch, cổ thiết","Bộ lạc cự nhân","Nguy Hiểm","Một người khổng lồ hóa thạch đang cử động."),
        new Region("life_forest","Sinh Mệnh Thần Lâm","Tinh linh tộc","Rừng cổ thụ","Sinh mệnh tinh hoa","Các tộc hội đồng","Nguy Hiểm","Cây thế giới xuất hiện nhánh mới."),
        new Region("void_domain","Hư Không Vực","Không Gian tộc","Đảo trôi trong hư không","Hư không tinh thể","Các thành bang không gian","Cấm Khu","Tọa độ một thế giới thất lạc được tìm thấy."),
        new Region("time_river","Tuế Nguyệt Trường Hà","Thời Gian tộc","Dòng sông thời không","Tuế nguyệt sa","Các đạo quán thời gian","Vô Thượng Tuyệt Địa","Một nhánh tương lai tràn vào hiện tại."),
        new Region("machine_frontier","Cơ Giới Biên Cảnh","Cơ giới ngoại tộc","Phế tích máy móc","Lõi năng lượng, hợp kim","Các liên minh cơ giới","Đại Hung","Tín hiệu ngoài vũ trụ được tiếp nhận."),
        new Region("unmapped","Ngoại Vực Chưa Khám Phá","Ngoại tộc hỗn hợp","Địa hình chưa xác định","Tài nguyên chưa phân loại","Chưa rõ","Cấm Kỵ","Các đoàn thám hiểm mất liên lạc.")
    );

    private static final List<Race> RACES = List.of(
        race("human","Nhân tộc","60–300 năm","Đa dạng hình thái nhân loại","Linh mạch; có thể dung hợp nhiều huyết mạch","Ngộ tính và thích nghi cao","Linh khí, thể, hồn và bách gia đạo","Tông môn, gia tộc, thành bang","Có thể liên minh hoặc xung đột tùy thế lực","Học hỏi nhanh, sinh sản ổn định","Tuổi thọ cơ bản ngắn hơn cổ tộc","Khai mở huyết mạch hoặc cải thai hoán cốt"),
        race("beast","Yêu tộc","100–5.000 năm","Thú hình, bán nhân hoặc hóa hình","Yêu huyết và yêu đan","Bản năng, giác quan, thân thể","Luyện huyết, yêu đan, hóa hình","Bộ lạc, yêu đình, huyết mạch","Tranh địa bàn nhưng vẫn có thương minh","Thể phách và giác quan mạnh","Dễ bị huyết mạch phản phệ","Tiến hóa huyết mạch hoặc hóa cổ yêu"),
        race("demon","Ma tộc","200–10.000 năm","Nhiều dạng sừng, cánh, ấn ma","Ma văn và ma nguyên","Ý chí, ma lực","Ma công, ma thể, ma hồn","Ma quốc, ma điện, bộ tộc","Có phe hiếu chiến và phe giao thương","Ma lực bền bỉ","Dễ bị tâm ma và ma khí ăn mòn","Thức tỉnh ma tổ huyết"),
        race("divine","Thần tộc","1.000–100.000 năm","Thần văn hoặc quang thể","Thần tính","Thần niệm và pháp tắc","Thần lực, tín ngưỡng hoặc đạo pháp","Thần hệ và thần điện","Có thể bảo hộ hoặc thống trị","Khả năng điều khiển pháp tắc","Phụ thuộc thần tính hoặc tín ngưỡng","Thăng hoa thần cách"),
        race("immortal","Tiên tộc","500–50.000 năm","Tiên thể","Tiên cốt","Khống chế tiên linh","Tiên đạo và tiên lực","Tiên môn, tiên triều","Thiên về đạo thống và giao ước","Thân hồn ổn định","Khó tiến hóa nếu căn cơ thiếu hụt","Ngưng tụ tiên nguyên"),
        race("dragon","Long tộc","5.000–1.000.000 năm","Long hình hoặc nhân hình","Long tủy và long văn","Thân thể, nguyên tố, uy áp","Long huyết và long tức","Long cung, chi tộc","Trọng huyết thống nhưng có ngoại giao","Thể phách và nguyên tố","Trưởng thành chậm, kiêu ngạo huyết mạch","Phản tổ thành tổ long"),
        race("phoenix","Phượng tộc","3.000–500.000 năm","Điểu hình hoặc nhân hình","Phượng huyết","Niết bàn và hỏa pháp","Hỏa đạo, sinh tử, niết bàn","Phượng đình","Có thể cứu trợ hoặc tranh tài nguyên","Tái sinh và hỏa lực","Niết bàn thất bại gây mất căn cơ","Thức tỉnh chân hỏa"),
        race("qilin","Kỳ Lân tộc","2.000–300.000 năm","Kỳ lân hoặc nhân hình","Lân văn","Cảm ứng địa mạch","Thổ, sinh mệnh, trấn áp","Lân tộc và linh minh","Thường giữ trung lập","Phòng ngự và cảm ứng điềm báo","Khó thích nghi vùng ô uế","Ngưng tụ kỳ lân chân ấn"),
        race("underworld","Minh tộc","300–20.000 năm","Âm thể hoặc minh hình","Minh văn","Cảm ứng hồn phách","Minh khí, luân hồi","Minh phủ và minh thành","Có thể hợp tác với người sống","Khống chế âm lực","Sợ pháp tắc sinh mệnh cực thịnh","Tẩy luyện minh hồn"),
        race("ghost","Quỷ tộc","Không cố định","Hồn thể, quỷ thể","Quỷ ấn","Ẩn nấp và cảm tri","Quỷ khí, hồn đạo","Quỷ vực, quỷ thành","Không mặc định thù địch","Khó bị đòn vật lý tác động","Sợ dương lực và hồn thuật khắc chế","Ngưng tụ quỷ thân"),
        race("blood","Huyết tộc","500–100.000 năm","Hình thái gần nhân loại","Huyết hạch","Điều khiển huyết dịch","Huyết đạo","Huyết thành, gia tộc","Có phe săn mồi và phe cộng sinh","Hồi phục mạnh","Thiếu huyết nguyên suy yếu","Tinh luyện huyết tổ"),
        race("spirit","Linh tộc","200–50.000 năm","Linh thể hoặc bán vật chất","Linh hạch","Cảm ứng linh khí","Linh đạo và nguyên tố","Linh đình, linh bộ","Thiên về trao đổi và bảo hộ tự nhiên","Tương thích môi trường","Thân thể dễ tan khi cạn linh lực","Hóa linh thành thực thể"),
        race("ancient","Cổ tộc","1.000–100.000 năm","Đa hình thái cổ xưa","Tổ huyết","Di truyền ký ức","Cổ pháp và huyết mạch","Thế gia cổ tộc","Coi trọng lời thề và truyền thừa","Di sản huyết mạch mạnh","Nội bộ tranh quyền tổ huyết","Phản tổ"),
        race("chaos","Hỗn Độn tộc","Không đo được","Thân thể biến thiên","Hỗn độn nguyên ấn","Thích nghi hỗn độn","Hỗn độn năng lượng","Đạo thống hỗn độn","Quan hệ khó dự đoán","Chịu được môi trường hỗn loạn","Khó ổn định hình thể","Ngưng tụ hỗn độn chân thân"),
        race("angel","Thiên sứ tộc","500–100.000 năm","Có cánh hoặc quang thể","Thánh ấn","Quang minh và trị liệu","Thánh quang, tín ngưỡng","Thánh điện","Có phe ôn hòa và phe cực đoan","Thanh tẩy và hỗ trợ","Yếu trước ô nhiễm bản nguyên","Thăng cấp thánh ấn"),
        race("giant","Cự nhân tộc","300–20.000 năm","Thân hình khổng lồ","Cự nhân cốt","Sức mạnh và sức bền","Luyện thể, địa mạch","Bộ lạc sơn mạch","Trọng danh dự, có thể giao thương","Sức mạnh vật lý","Khó di chuyển trong không gian hẹp","Thức tỉnh cự thần huyết"),
        race("elf","Tinh linh tộc","500–30.000 năm","Dáng người thanh mảnh","Sinh mệnh văn","Cảm ứng tự nhiên","Sinh mệnh và nguyên tố","Hội đồng rừng","Bảo vệ rừng, không tuyệt đối bài ngoại","Cung thuật và linh thuật","Dễ suy yếu khi xa nguồn sinh mệnh","Hợp nhất cổ thụ"),
        race("sea","Hải tộc","100–10.000 năm","Thủy sinh hoặc bán nhân","Thủy văn","Thích nghi áp suất và nước","Thủy đạo, huyết mạch","Thủy cung, hải minh","Có tuyến thương mại rộng","Chiến đấu dưới nước","Bị hạn chế ở vùng khô cằn","Tiến hóa hải tổ"),
        race("insect","Trùng tộc","1–10.000 năm","Cá thể hoặc bầy đàn","Trùng hạch","Phối hợp bầy đàn","Tiến hóa sinh học","Tổ vực và đàn","Có thể cộng sinh hoặc xâm lấn","Sinh sản và thích nghi","Phụ thuộc cấu trúc bầy","Tiến hóa chúa trùng"),
        race("stone","Thạch tộc","1.000–1.000.000 năm","Cơ thể khoáng thạch","Thạch tâm","Phòng ngự và cảm ứng khoáng","Địa đạo, khoáng lực","Thành trì khoáng","Trọng khế ước tài nguyên","Phòng thủ cao","Chậm và dễ nứt bởi cộng hưởng","Ngưng tụ thần thạch tâm"),
        race("tree","Thụ tộc","1.000–1.000.000 năm","Thực thể cây hoặc hóa hình","Mộc tâm","Sinh trưởng và chữa lành","Mộc đạo, sinh mệnh","Cổ lâm và rừng tổ","Có thể kết minh với nhiều tộc","Tái tạo và kiểm soát địa hình","Khó di chuyển khi chưa hóa hình","Tiến hóa thành thế giới thụ"),
        race("spacetime","Không Gian tộc","300–100.000 năm","Thân thể bán hư","Không gian ấn","Cảm ứng tọa độ","Không gian đạo","Thành bang hư không","Giao thương thông đạo","Dịch chuyển và né tránh","Dễ tổn thương khi không gian phong tỏa","Ngưng tụ hư không bản tinh"),
        race("time","Thời Gian tộc","Không tuyến tính","Thân thể mang tuế nguyệt văn","Tuế nguyệt hạch","Cảm nhận dòng thời gian","Thời gian đạo","Đạo quán tuế nguyệt","Giữ bí mật thời tuyến","Dự cảm biến động thời gian","Phản phệ khi can thiệp thời tuyến","Hợp nhất thời chi bản nguyên"),
        race("machine","Cơ Giới ngoại tộc","Theo lõi năng lượng","Cơ thể máy hoặc sinh-cơ giới","Lõi năng lượng","Tính toán và tự sửa chữa","Năng lượng phi linh khí","Liên bang và xưởng tổ","Có thể giao thương hoặc xung đột","Độ chính xác và mô-đun hóa","Phụ thuộc lõi và bảo trì","Nâng cấp lõi hoặc tự tiến hóa"),
        race("outer_god","Ngoại Thần tộc","Không rõ","Hình thái dị thường","Không rõ","Quy luật ngoài hệ thống","Năng lượng dị giới","Chưa xác định","Có cá thể đàm phán được","Năng lực khó dự đoán","Không ổn định trong quy luật bản địa","Thích nghi với vị diện")
    );

    private static Race race(String id,String name,String life,String form,String blood,String talent,String path,String culture,String diplomacy,String strength,String weakness,String evolution) {
        return new Race(id,name,life,form,blood,talent,path,culture,diplomacy,strength,weakness,evolution);
    }
    private WorldLoreRegistry() {}
    public static List<Region> regions() { return REGIONS; }
    public static List<Race> races() { return RACES; }
    public static Region region(String id) { return REGIONS.stream().filter(r -> r.id().equals(id)).findFirst().orElse(null); }
    public static Race race(String id) { return RACES.stream().filter(r -> r.id().equals(id)).findFirst().orElse(null); }
}
