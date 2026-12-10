package net.mehvahdjukaar.supplementaries.common.misc.block_movement;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;

import java.util.Set;

public class PulleyAttemptsTracker {

    //same as piston limit really
    private static final int COOPERATION_RADIUS_PER_AXIS = 12;
    private static final CooperationTable<Attempt> TABLE = new CooperationTable<>();

    private record Attempt(int animationTicks, Direction pushDir, long tick) implements CooperationTable.Attempt {
    }

    public static void markAttempting(ServerLevel level, BlockPos pos, int animationTicks, Direction pushDir) {
        TABLE.markAttempting(level, pos, new Attempt(animationTicks, pushDir, level.getGameTime()));
    }

    public static boolean isStillAttempting(ServerLevel level, BlockPos pos) {
        return TABLE.isAttempting(level, pos);
    }

    public static void markMoved(ServerLevel level, BlockPos primary, Set<BlockPos> cooperators) {
        TABLE.clearAttempt(level, primary);

        for (BlockPos pos : cooperators) TABLE.clearAttempt(level, pos);
    }

    public static Set<BlockPos> getCooperators(ServerLevel level, BlockPos primary, int animationTicks, Direction pushDir) {
        return TABLE.getCooperators(level, (candidate, attempt) -> !candidate.equals(primary)
                && attempt.pushDir() == pushDir && attempt.animationTicks() == animationTicks
                && isWithinReach(candidate, primary));
    }

    //unlike pistons, same column is fine. stacked pulleys on one rope are ok
    private static boolean isWithinReach(BlockPos candidate, BlockPos primary) {
        return Math.abs(candidate.getX() - primary.getX()) <= COOPERATION_RADIUS_PER_AXIS
                && Math.abs(candidate.getY() - primary.getY()) <= COOPERATION_RADIUS_PER_AXIS
                && Math.abs(candidate.getZ() - primary.getZ()) <= COOPERATION_RADIUS_PER_AXIS;
    }
}
