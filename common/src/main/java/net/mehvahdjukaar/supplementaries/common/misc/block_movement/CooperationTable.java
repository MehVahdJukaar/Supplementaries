package net.mehvahdjukaar.supplementaries.common.misc.block_movement;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.BiPredicate;

// keeps track of who tried to move on which tick
public class CooperationTable<A extends CooperationTable.Attempt> {

    //client map
    private static final Map<BlockPos, ClientCooperation> CLIENT_COOPERATORS_BY_MOVER = new HashMap<>();

    //both for pistons and pulleys
    private final Map<ServerLevel, Map<BlockPos, A>> attemptsByLevel = new WeakHashMap<>();

    //block events run at the end of the tick or the next one when the update came from a packet
    private boolean isFresh(long tick, long now) {
        return now - tick <= 1;
    }

    public void markAttempting(ServerLevel level, BlockPos pos, A attempt) {
        long now = level.getGameTime();
        Map<BlockPos, A> attempts = this.attemptsByLevel.computeIfAbsent(level, l -> new HashMap<>());
        attempts.values().removeIf(a -> !isFresh(a.tick(), now));

        attempts.put(pos.immutable(), attempt);
    }

    public boolean isAttempting(ServerLevel level, BlockPos pos) {
        Map<BlockPos, A> attempts = this.attemptsByLevel.get(level);
        if (attempts == null) {
            return false;
        }
        A attempt = attempts.get(pos);
        return attempt != null && isFresh(attempt.tick(), level.getGameTime());
    }

    public void clearAttempt(ServerLevel level, BlockPos pos) {
        Map<BlockPos, A> attempts = this.attemptsByLevel.get(level);
        if (attempts != null) attempts.remove(pos);
    }

    public Set<BlockPos> getCooperators(ServerLevel level, BiPredicate<BlockPos, A> canJoin) {
        Set<BlockPos> cooperators = new HashSet<>();
        Map<BlockPos, A> attempts = this.attemptsByLevel.get(level);
        if (attempts == null) return cooperators;
        long now = level.getGameTime();
        for (Map.Entry<BlockPos, A> entry : attempts.entrySet()) {
            A attempt = entry.getValue();
            if (isFresh(attempt.tick(), now) && canJoin.test(entry.getKey(), attempt)) {
                cooperators.add(entry.getKey());
            }
        }
        return cooperators;
    }

    public static void onClientCooperatorsReceived(Level level, BlockPos pos, Set<BlockPos> cooperators) {
        long now = level.getGameTime();
        CLIENT_COOPERATORS_BY_MOVER.values().removeIf(c -> now - c.receivedTick() > 1);
        CLIENT_COOPERATORS_BY_MOVER.put(pos, new ClientCooperation(cooperators, now));
    }

    @Nullable
    public static Set<BlockPos> takeClientCooperators(Level level, BlockPos pos) {
        ClientCooperation pending = CLIENT_COOPERATORS_BY_MOVER.remove(pos);
        if (pending == null || level.getGameTime() - pending.receivedTick() > 1) return null;
        return pending.cooperators();
    }

    public interface Attempt {
        long tick();
    }

    private record ClientCooperation(Set<BlockPos> cooperators, long receivedTick) {
    }

}
