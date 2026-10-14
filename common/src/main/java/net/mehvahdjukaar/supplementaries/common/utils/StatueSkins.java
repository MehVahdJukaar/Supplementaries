package net.mehvahdjukaar.supplementaries.common.utils;

import com.mojang.datafixers.util.Pair;
import net.minecraft.world.item.component.ResolvableProfile;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class StatueSkins {

    private static final Map<String, ResolvableProfile> CACHE = new HashMap<>();
    private static int creditsGeneration = -1;

    @Nullable
    public static ResolvableProfile get(String statueName) {
        // credits are fetched in the background and land whenever they land
        if (creditsGeneration != Credits.generation()) {
            creditsGeneration = Credits.generation();
            CACHE.clear();
        }
        String name = statueName.toLowerCase(Locale.ROOT);
        if (CACHE.containsKey(name)) return CACHE.get(name);

        Pair<UUID, String> contributor = Credits.INSTANCE.statues().get(name);
        if (contributor == null) {
            CACHE.put(name, null);
            return null;
        }
        UUID id = contributor.getFirst();
        ResolvableProfile profile = id != null ?
                ResolvableProfile.createUnresolved(id) :
                ResolvableProfile.createUnresolved(contributor.getSecond());

        CACHE.put(name, profile);
        return profile;
    }
}
