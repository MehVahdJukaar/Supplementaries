package net.mehvahdjukaar.supplementaries.common.block.blocks;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.mehvahdjukaar.moonlight.api.block.IPistonMotionReact;
import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.mehvahdjukaar.supplementaries.common.network.ClientBoundParticlePacket;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.QuarkCompat;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

import java.util.Arrays;
import java.util.stream.Collectors;

import net.minecraft.world.level.redstone.Orientation;
import org.jetbrains.annotations.Nullable;

public class FlintBlock extends Block implements IPistonMotionReact {
    private static final Long2ObjectMap<Direction> BY_NORMAL = Arrays.stream(Direction.values())
            .collect(Collectors.toMap((direction) -> new BlockPos(direction.getUnitVec3i()).asLong(),
                    (direction) -> direction, (direction, direction2) -> {
                        throw new IllegalArgumentException("Duplicate keys");
                    }, Long2ObjectOpenHashMap::new));

    public FlintBlock(Properties properties) {
        super(properties);
    }

    public static boolean canBlockCreateSpark(BlockState state, Level level, BlockPos pos, Direction face) {
        return state.is(ModTags.FLINT_METALS) &&
                state.isFaceSturdy(level, pos, face);
    }

    @Override
    public void onMoved(Level level, BlockPos pos, BlockState movedState, Direction direction, boolean extending) {
        if (!extending && !level.isClientSide()) {
            BlockPos firePos = pos.relative(direction);
            if (level.getBlockState(firePos).isAir()) {
                for (Direction ironDir : Direction.values()) {
                    if (ironDir.getAxis() == direction.getAxis()) continue;
                    BlockPos ironPos = firePos.relative(ironDir);
                    BlockState facingState = level.getBlockState(ironPos);
                    if (canBlockCreateSpark(facingState, level, ironPos, ironDir.getOpposite())) {
                        ignitePosition(level, firePos, false);
                        return;
                    }
                }
            }
        }
    }

    public static void ignitePosition(Level level, BlockPos firePos, boolean isIronMoving) {
        //send particle packet

        NetworkHelper.sendToAllClientPlayersInParticleRange((ServerLevel) level, firePos,
                new ClientBoundParticlePacket(Vec3.atCenterOf(firePos),
                        ClientBoundParticlePacket.Kind.FLINT_BLOCK_IGNITE,
                        isIronMoving ? 1 : 0));
        for (Direction dir : Direction.values()) {

            if (BaseFireBlock.canBePlacedAt(level, firePos, dir)) {
                level.setBlockAndUpdate(firePos, BaseFireBlock.getState(level, firePos));
                level.gameEvent(null, GameEvent.BLOCK_PLACE, firePos);
                break;
            }
        }
        playSound(level, firePos);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (!level.isClientSide() && entity instanceof LivingEntity le &&
                !le.isSteppingCarefully() && le.isSprinting() && le.tickCount % 2 == 0 &&
                le.getItemBySlot(EquipmentSlot.FEET).is(ModTags.IGNITE_FLINT_BLOCKS)) {
            if (level.getBlockState(pos.above()).isAir()) {
                //check if entity is moving
                ignitePosition(level, pos.above(), true);
            }
        }

        super.stepOn(level, pos, state, entity);
    }

    private static void playSound(Level level, BlockPos pos) {
        RandomSource randomSource = level.getRandom();
        level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, (randomSource.nextFloat() - randomSource.nextFloat()) * 0.2F + 1.0F);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block oldBlock, @Nullable Orientation orientation, boolean isMoving) {
        super.neighborChanged(state, level, pos, oldBlock, orientation, isMoving);
        if (!oldBlock.builtInRegistryHolder().is(ModTags.FLINT_METALS)) {
            return;
        }
        //no source pos so we check all sides for spot metal just left
        for (Direction dir : Direction.values()) {
            //BlockPos targetPos = pos.relative(dir);
            BlockPos targetPos = pos.relative(dir.getOpposite());
            if (!level.getBlockState(targetPos).isAir()) continue;

            for (Direction pistonDir : Direction.values()) {
                if (dir.getAxis() == pistonDir.getAxis()) continue;

                BlockPos tilePos = targetPos.relative(pistonDir);
                BlockEntity be = level.getBlockEntity(tilePos);
                if (be instanceof PistonMovingBlockEntity piston) {
                    if (piston.getDirection() == pistonDir.getOpposite()
                            && piston.getMovedState().is(oldBlock)) {
                        //correct check
                        if (canBlockCreateSpark(piston.getMovedState(), level, tilePos, dir)) {
                            ignitePosition(level, targetPos, true);
                        }
                    }
                } else if (be != null && CompatHandler.QUARK) {
                    BlockState magnetState = QuarkCompat.getMagnetStateForFlintBlock(be, pistonDir);
                    if (magnetState != null && magnetState.is(oldBlock) &&
                            canBlockCreateSpark(magnetState, level, tilePos, dir)) {
                        ignitePosition(level, targetPos, true);
                    }
                }
            }
        }
    }

}