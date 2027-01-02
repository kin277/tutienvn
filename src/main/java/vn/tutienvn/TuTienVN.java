package vn.tutienvn;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.common.Mod;
import vn.tutienvn.client.CultivationClient;
import vn.tutienvn.cultivation.CultivationCapabilityRegistration;
import vn.tutienvn.cultivation.CultivationEvents;
import vn.tutienvn.cultivation.CultivationNetwork;
import vn.tutienvn.dao.GreatDaoRegistry;
import vn.tutienvn.perception.PerceptionRegistry;
import vn.tutienvn.progression.ProgressionCatalog;
import vn.tutienvn.world.WorldLoreRegistry;

import java.io.IOException;

@Mod(TuTienVN.MOD_ID)
public class TuTienVN {
    public static final String MOD_ID = "tutienvn";
    private static final System.Logger LOGGER = System.getLogger(MOD_ID);
    private static GreatDaoRegistry greatDaos;

    public TuTienVN() {
        CultivationCapabilityRegistration.register();
        CultivationNetwork.register();
        CultivationEvents.register();
        if (FMLEnvironment.dist == Dist.CLIENT) CultivationClient.register();
        try {
            greatDaos = GreatDaoRegistry.load();
            LOGGER.log(System.Logger.Level.INFO, "Loaded {0} Great Dao definitions.", greatDaos.size());
            LOGGER.log(System.Logger.Level.INFO,
                    "Loaded progression catalogue: {0} planes, {1} item grades, {2} weapon types, {3} equipment slots.",
                    ProgressionCatalog.planes().size(), ProgressionCatalog.itemGrades().size(),
                    ProgressionCatalog.weaponTypes().size(), ProgressionCatalog.equipmentSlots().size());
            LOGGER.log(System.Logger.Level.INFO,
                    "Loaded {0} perception artefacts, {1} regions and {2} races.",
                    PerceptionRegistry.concealmentArtifacts().size() + PerceptionRegistry.appraisalArtifacts().size(),
                    WorldLoreRegistry.regions().size(), WorldLoreRegistry.races().size());
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load the required Great Dao catalogue", exception);
        }
    }

    public static GreatDaoRegistry greatDaos() {
        if (greatDaos == null) throw new IllegalStateException("Great Dao registry has not been initialized");
        return greatDaos;
    }
}
