package net.mehvahdjukaar.supplementaries.integration.platform;

import com.teamabnormals.blueprint.common.world.storage.tracking.IDataManager;
import com.teamabnormals.environmental.common.entity.animal.MuddyPig;
import com.teamabnormals.environmental.core.other.EnvironmentalDataProcessors;
import net.minecraft.world.entity.animal.pig.Pig;

public class EnvironmentalCompatImpl {
    public static boolean maybeCleanMuddyPig(Pig pig) {
        IDataManager data = (IDataManager) pig;
        if (data.getValue(EnvironmentalDataProcessors.IS_MUDDY)) {
            data.setValue(EnvironmentalDataProcessors.IS_MUDDY, false);
            return true;
        }
        return false;
    }

    public static boolean getsMuddyFromMudBall(Pig pig) {
        return MuddyPig.enabled();
    }
}
