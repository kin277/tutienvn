package vn.tutienvn;

import net.minecraftforge.fml.common.Mod;
import vn.tutienvn.dao.GreatDaoRegistry;

import java.io.IOException;

/** Main entry point for the TuTienVN Forge mod. */
@Mod(TuTienVN.MOD_ID)
public class TuTienVN {
    public static final String MOD_ID = "tutienvn";
    private static final System.Logger LOGGER = System.getLogger(MOD_ID);
    private static GreatDaoRegistry greatDaos;

    public TuTienVN() {
        try {
            greatDaos = GreatDaoRegistry.load();
            LOGGER.log(System.Logger.Level.INFO, "Loaded {0} Great Dao definitions.", greatDaos.size());
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load the required Great Dao catalogue", exception);
        }
    }

    public static GreatDaoRegistry greatDaos() {
        if (greatDaos == null) throw new IllegalStateException("Great Dao registry has not been initialized");
        return greatDaos;
    }
}
