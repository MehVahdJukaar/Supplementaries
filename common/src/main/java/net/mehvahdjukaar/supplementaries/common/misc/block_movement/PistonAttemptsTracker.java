package net.mehvahdjukaar.supplementaries.common.misc.block_movement;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.piston.PistonStructureResolver;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Set;

public class PistonAttemptsTracker {

    private static final CooperationTable<Attempt> TABLE = new CooperationTable<>();

    private record Attempt(Direction direction, boolean extending, long tick) implements CooperationTable.Attempt {
    }

    public static void markAttempting(ServerLevel level, BlockPos pos, Direction direction, boolean extending) {
        TABLE.markAttempting(level, pos, new Attempt(direction, extending, level.getGameTime()));
    }

    public static Set<BlockPos> getCooperators(ServerLevel level, BlockPos pistonPos, Direction direction, boolean extending) {
        return TABLE.getCooperators(level, (candidate, attempt) -> attempt.direction() == direction
                && attempt.extending() == extending
                && canReachSameStructure(candidate, pistonPos, direction.getAxis())
                && isStillAboutToMove(level, candidate, direction, extending));
    }

    private static boolean isStillAboutToMove(ServerLevel level, BlockPos pos, Direction direction, boolean extending) {
        if (!level.isLoaded(pos)) return false;
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof PistonBaseBlock piston)) return false;
        if (state.getValue(PistonBaseBlock.FACING) != direction) return false;
        if (state.getValue(PistonBaseBlock.EXTENDED) == extending) return false;
        if (!extending && (!piston.isSticky || !level.getBlockState(pos.relative(direction)).is(Blocks.PISTON_HEAD)))
            return false;
        return piston.getNeighborSignal(level, pos, direction) == extending;
    }

    //MAX_PUSH_DEPTH and not the configured limit, this is how far a structure can reach. same push line is out
    private static boolean canReachSameStructure(BlockPos candidate, BlockPos pistonPos, Direction.Axis pushAxis) {
        Vec3i delta = candidate.subtract(pistonPos);
        int distanceAlongPush = Math.abs(pushAxis.choose(delta.getX(), delta.getY(), delta.getZ()));
        if (distanceAlongPush >= PistonStructureResolver.MAX_PUSH_DEPTH) return false;

        int acrossX = pushAxis == Direction.Axis.X ? 0 : Math.abs(delta.getX());
        int acrossY = pushAxis == Direction.Axis.Y ? 0 : Math.abs(delta.getY());
        int acrossZ = pushAxis == Direction.Axis.Z ? 0 : Math.abs(delta.getZ());
        int distanceAcrossPush = Math.max(acrossX, Math.max(acrossY, acrossZ));
        return distanceAcrossPush > 0 && distanceAcrossPush <= PistonStructureResolver.MAX_PUSH_DEPTH;
    }
}
