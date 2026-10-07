package net.mehvahdjukaar.supplementaries.integration;


import net.mehvahdjukaar.candlelight.api.PlatformImpl;

import static net.mehvahdjukaar.supplementaries.integration.CompatHandler.*;

public class CompatHandlerClient {

    @PlatformImpl
    public static void doSetup() {
        throw new AssertionError();
    }

    public static void setup() {
        doSetup();
        if (DECO_BLOCKS) DecoBlocksCompat.setupClient();
        if (CAVE_ENHANCEMENTS) CaveEnhancementsCompat.setupClient();
        if (QUARK) QuarkClientCompat.setupClient();
        if (FLYWHEEL) FlywheelCompat.setupClient();
        if (POLYTONE) PolytoneCompat.setupClient();

    }

    public static void init() {
        doInit();
        if (CompatHandler.QUARK) {
            QuarkClientCompat.initClient();
        }
    }

    @PlatformImpl
    public static void doInit() {
        throw new AssertionError();
    }
}
