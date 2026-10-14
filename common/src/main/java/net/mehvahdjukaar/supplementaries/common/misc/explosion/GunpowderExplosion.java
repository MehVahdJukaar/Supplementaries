package net.mehvahdjukaar.supplementaries.common.misc.explosion;

import net.mehvahdjukaar.moonlight.api.block.ILightable;
import net.mehvahdjukaar.moonlight.api.platform.ForgeHelper;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.supplementaries.common.block.fire_behaviors.TntBehavior;
import net.mehvahdjukaar.supplementaries.reg.ModFluids;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.block.AbstractCandleBlock;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Creates a tiny explosion that only destroys surrounding blocks if they have 0
 * hardness (like TNT). Also damages entities standing near it a bit.
 *
 * @author Tmtravlr (Rebeca Rey), updated by MehVahdJukaar
 * @Date 2015, 2021
 */
public class GunpowderExplosion implements Explosion {

    private static final float RADIUS = 0.5f;

    private final ServerLevel level;
    private final Vec3 center;
    private final List<BlockPos> toBlow = new ArrayList<>();

    public GunpowderExplosion(ServerLevel level, Vec3 center) {
        this.level = level;

        this.center = center;
    }

    //same as Level.explode but with custom subclass. client one just gets the normal one
    public static void explode(ServerLevel world, BlockPos pos) {
        //TODO: maybe this could be done just with a custom block interaction
        GunpowderExplosion explosion = new GunpowderExplosion(world, Vec3.atCenterOf(pos));
        if (ForgeHelper.fireOnExplosionStart(world, explosion)) return;
        explosion.explode();
    }

    private static boolean canLight(BlockState state) {
        Block b = state.getBlock();
        if (b instanceof AbstractCandleBlock) {
            return !AbstractCandleBlock.isLit(state);
        }
        if (state.hasProperty(BlockStateProperties.LIT) && state.is(ModTags.LIGHTABLE_BY_GUNPOWDER)) {
            return !state.getValue(BlockStateProperties.LIT) &&
                    (!state.hasProperty(BlockStateProperties.WATERLOGGED) || !state.getValue(BlockStateProperties.WATERLOGGED));
        }
        return false;
    }

    /**
     * Create a modified explosion that is meant specifically to set off tnt
     * next to it.
     */
    public void explode() {
        int px = Mth.floor(this.center.x);
        int py = Mth.floor(this.center.y);
        int pz = Mth.floor(this.center.z);

        //is this needed?
        ForgeHelper.fireOnExplosionDetonate(this.level, this, new ArrayList<>(), RADIUS * 2F);

        explodeSingleBlock(px + 1, py, pz);
        explodeSingleBlock(px - 1, py, pz);
        explodeSingleBlock(px, py + 1, pz);
        explodeSingleBlock(px, py - 1, pz);
        explodeSingleBlock(px, py, pz + 1);
        explodeSingleBlock(px, py, pz - 1);
        //explode ones above for gunpowder climb
        explodeSingleBlock(px, py + 1, pz + 1);
        explodeSingleBlock(px, py + 1, pz - 1);
        explodeSingleBlock(px + 1, py + 1, pz);
        explodeSingleBlock(px - 1, py + 1, pz);

        for (BlockPos p : toBlow) {
            level.getBlockState(p).onExplosionHit(level, p, this,
                    (stack, dropPos) -> Block.popResource(level, dropPos, stack));
        }

        BlockPos myPos = new BlockPos(px, py, pz);
        BlockState newFire = BaseFireBlock.getState(this.level, myPos);
        BlockState s = level.getBlockState(myPos);
        if (s.canBeReplaced() && level.canSpreadFireAround(myPos)) { //kills my own gunpowder block
            if (this.hasFlammableNeighbours(myPos)
                    || newFire.getBlock() != Blocks.FIRE) {
                this.level.setBlockAndUpdate(myPos, newFire);
                //s.onCaughtFire(arg, arg2, Direction.UP, null);
            }
        }

        level.sendParticles(ParticleTypes.ASH, center.x, center.y, center.z, 1, 0, 0, 0, 0);
    }

    private boolean hasFlammableNeighbours(BlockPos pos) {
        for (Direction direction : Direction.values()) {
            BlockState state = this.level.getBlockState(pos.relative(direction));
            if ((PlatHelper.isFireSource(state, level, pos, direction.getOpposite()) ||
                    PlatHelper.isFlammable(state, level, pos, direction.getOpposite()))) {
                return true;
            }
        }
        return false;
    }

    private void explodeSingleBlock(int i, int j, int k) {
        BlockPos pos = new BlockPos(i, j, k);
        FluidState fluidstate = this.level.getFluidState(pos);
        if (fluidstate.getType() == Fluids.EMPTY || fluidstate.getType() == ModFluids.LUMISENE_FLUID.get()) {
            BlockState state = this.level.getBlockState(pos);
            Block block = state.getBlock();


            if (ForgeHelper.getExplosionResistance(state, this.level, pos, this) == 0) {
                if (TntBehavior.explodesWhenExploded(state)) {
                    toBlow.add(pos);
                } else if (TntBehavior.explodesWhenHitByFlamingArrow(state)) {
                    TntBehavior.igniteTntHack(state, this.level, pos);
                }
            }
            //lights up burnable blocks
            if (block instanceof ILightable iLightable) {
                iLightable.tryLightUp(null, state, pos, this.level, ILightable.FireSoundType.FLAMING_ARROW);
            } else if (canLight(state)) {
                level.setBlock(pos, state.setValue(BlockStateProperties.LIT, Boolean.TRUE), 11);
                ILightable.FireSoundType.FLAMING_ARROW.play(level, pos);
            }
        }
    }

    @Override
    public ServerLevel level() {
        return level;
    }

    @Override
    public BlockInteraction getBlockInteraction() {
        return BlockInteraction.DESTROY;
    }

    @Override
    public @Nullable LivingEntity getIndirectSourceEntity() {
        return null;
    }

    @Override
    public @Nullable Entity getDirectSourceEntity() {
        return null;
    }

    @Override
    public float radius() {
        return RADIUS;
    }

    @Override
    public Vec3 center() {
        return center;
    }

    @Override
    public boolean canTriggerBlocks() {
        return false;
    }


    @Override
    public boolean shouldAffectBlocklikeEntities() {
        return true;
    }
}
