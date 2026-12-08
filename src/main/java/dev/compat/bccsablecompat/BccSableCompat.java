package dev.compat.bccsablecompat;

import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(BccSableCompat.MOD_ID)
public final class BccSableCompat {
    public static final String MOD_ID = "bccsablecompat";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public BccSableCompat() {
        LOGGER.info("Better Cubic Chunks - Sable Compatibility loaded. Experimental item-drop bridge is active.");
    }
}
