package vn.tutienvn.perception;

import java.util.List;
import java.util.Set;

/**
 * Deterministic perception rules for concealment artefacts, appraisal artefacts,
 * and spiritual-sense scans. This layer returns only information the observer
 * can overcome the target's concealment to perceive.
 */
public final class PerceptionRegistry {
    public record ConcealmentArtifact(String id, String name, int grade, int concealmentPower,
            Set<String> hiddenFields, boolean hidesSpatialTrace, boolean hidesCausality,
            int energyCost, int backlash, String limitation) {}
    public record AppraisalArtifact(String id, String name, int grade, int detectionPower,
            int range, Set<String> detectableFields, String limitation) {}
    public record TargetProfile(String identity, String race, int realm, int minorRealm,
            String aura, String physique, String bloodline, int soulStrength,
            long fortune, List<String> greatDaos, List<String> injuries, List<String> artefacts,
            int concealmentPower, Set<String> concealedFields, boolean spatialTraceHidden,
            boolean causalityHidden) {}
    public record InspectionResult(boolean detected, List<String> visibleFields,
            List<String> hiddenFields, String message) {}
    public record ScanResult(int effectiveRange, List<String> detectedTargets,
            boolean blockedByForbiddenZone, int soulFatigue) {}

    private static final List<ConcealmentArtifact> CONCEALMENT = List.of(
        new ConcealmentArtifact("tutienvn:hidden_breath_jade","Ẩn Khí Ngọc",1,12,Set.of("aura"),false,false,2,0,"Chỉ che khí tức."),
        new ConcealmentArtifact("tutienvn:breath_suppression_pearl","Liễm Tức Châu",2,24,Set.of("aura","realm"),false,false,4,1,"Không che được bản nguyên."),
        new ConcealmentArtifact("tutienvn:heavenly_machinery_pendant","Thiên Cơ Nhiễu Loạn Bội",3,38,Set.of("identity","realm","aura","fortune"),false,true,8,2,"Dấu vết nhân quả vẫn có thể bị truy tìm."),
        new ConcealmentArtifact("tutienvn:silent_divine_robe","Vô Tức Thần Y",3,42,Set.of("aura","realm","physique","bloodline"),true,false,7,2,"Không che thần hồn."),
        new ConcealmentArtifact("tutienvn:void_mask","Hư Vô Mặt Nạ",4,58,Set.of("identity","race","aura","realm","physique","bloodline"),true,false,12,4,"Có thể bị nhìn thấu bởi thần thức bản nguyên."),
        new ConcealmentArtifact("tutienvn:forbidden_hidden_heaven_talisman","Cấm Kỵ Ẩn Thiên Phù",5,76,Set.of("identity","race","aura","realm","physique","bloodline","soul","fortune","great_daos"),true,true,24,10,"Tiêu hao lớn; phản phệ khi chênh lệch cảnh giới quá cao."),
        new ConcealmentArtifact("tutienvn:origin_hidden_domain","Bản Nguyên Ẩn Giới",6,96,Set.of("identity","race","aura","realm","physique","bloodline","soul","fortune","great_daos","injuries","artefacts"),true,true,40,16,"Cần bản nguyên năng lượng và không thể duy trì vô hạn.")
    );
    private static final List<AppraisalArtifact> APPRAISAL = List.of(
        new AppraisalArtifact("tutienvn:cultivation_eye","Tu Vi Chi Nhãn",1,15,12,Set.of("identity","realm","aura"),"Không xuyên qua che giấu cùng cấp."),
        new AppraisalArtifact("tutienvn:heavenly_mirror","Thiên Cơ Linh Kính",2,32,24,Set.of("identity","race","realm","aura","physique","bloodline","injuries"),"Thông tin vận mệnh bị che có thể sai lệch."),
        new AppraisalArtifact("tutienvn:myriad_spirits_eye","Vạn Linh Thần Đồng",3,48,40,Set.of("race","realm","aura","physique","bloodline","soul","injuries","artefacts"),"Không tự động nhận diện Đại Đạo ẩn."),
        new AppraisalArtifact("tutienvn:heavenly_daos_eye","Thiên Đạo Chi Đồng",5,72,64,Set.of("identity","race","realm","aura","physique","bloodline","soul","fortune","great_daos","injuries","artefacts"),"Bị Thiên Đạo vị diện áp chế."),
        new AppraisalArtifact("tutienvn:origin_eye","Bản Nguyên Chi Nhãn",6,100,96,Set.of("identity","race","realm","aura","physique","bloodline","soul","fortune","great_daos","injuries","artefacts"),"Không bảo đảm nhìn thấu cấm kỵ bản nguyên.")
    );

    private PerceptionRegistry() {}
    public static List<ConcealmentArtifact> concealmentArtifacts() { return CONCEALMENT; }
    public static List<AppraisalArtifact> appraisalArtifacts() { return APPRAISAL; }
    public static ConcealmentArtifact concealment(String id) { return CONCEALMENT.stream().filter(a -> a.id().equals(id)).findFirst().orElse(null); }
    public static AppraisalArtifact appraisal(String id) { return APPRAISAL.stream().filter(a -> a.id().equals(id)).findFirst().orElse(null); }

    public static TargetProfile apply(TargetProfile target, ConcealmentArtifact artefact) {
        var fields = new java.util.HashSet<>(target.concealedFields());
        fields.addAll(artefact.hiddenFields());
        return new TargetProfile(target.identity(),target.race(),target.realm(),target.minorRealm(),target.aura(),
            target.physique(),target.bloodline(),target.soulStrength(),target.fortune(),target.greatDaos(),
            target.injuries(),target.artefacts(),Math.max(target.concealmentPower(),artefact.concealmentPower()),
            Set.copyOf(fields),target.spatialTraceHidden() || artefact.hidesSpatialTrace(),
            target.causalityHidden() || artefact.hidesCausality());
    }

    public static InspectionResult inspect(TargetProfile target, AppraisalArtifact tool, int observerPower) {
        int power = Math.max(observerPower, tool.detectionPower());
        var visible = new java.util.ArrayList<String>();
        var hidden = new java.util.ArrayList<String>();
        for (String field : tool.detectableFields()) {
            if (target.concealedFields().contains(field) && power < target.concealmentPower()) hidden.add(field);
            else visible.add(field);
        }
        if (target.spatialTraceHidden() && power < target.concealmentPower()) hidden.add("spatial_trace");
        if (target.causalityHidden() && power < target.concealmentPower()) hidden.add("causality_trace");
        return new InspectionResult(!visible.isEmpty(),List.copyOf(visible),List.copyOf(hidden),
            hidden.isEmpty() ? "Dò xét hoàn tất." : "Chỉ thu được một phần thông tin; mục tiêu có che giấu.");
    }

    /** Caller supplies already-loaded candidates; this method never scans world entities itself. */
    public static ScanResult scan(int senseStage, int soulStrength, int requestedRange,
            boolean forbiddenZone, List<String> candidates) {
        int stageRange = Math.min(256, Math.max(4, 8 + senseStage * 12 + soulStrength / 4));
        int range = forbiddenZone ? 0 : Math.min(stageRange, Math.max(0, requestedRange));
        int fatigue = range == 0 ? 0 : Math.max(0, range / 32 + senseStage / 3);
        return new ScanResult(range, range == 0 ? List.of() : List.copyOf(candidates), forbiddenZone, fatigue);
    }
}
