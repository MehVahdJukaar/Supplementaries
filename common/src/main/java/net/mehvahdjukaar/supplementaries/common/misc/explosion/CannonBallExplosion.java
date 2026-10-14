package net.mehvahdjukaar.supplementaries.common.misc.explosion;

import com.google.common.collect.LinkedHashMultiset;
import com.google.common.collect.Multiset;
import com.google.common.collect.Multisets;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.mehvahdjukaar.moonlight.api.platform.ForgeHelper;
import net.mehvahdjukaar.supplementaries.SuppPlatformStuff;
import net.mehvahdjukaar.supplementaries.common.items.components.CannonballWhitelist;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.EntityBasedExplosionDamageCalculator;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

public class CannonBallExplosion implements Explosion {

    private final ServerLevel level;
    private final @Nullable Entity source;
    private final Vec3 center;
    private final float radius;
    private final ExplosionDamageCalculator damageCalculator;

    private final BlockPos centerPos;
    private final float maxExplodedAmount;
    private final @Nullable CannonballWhitelist whitelist;
    private final ObjectArrayList<BlockPos> toBlow = new ObjectArrayList<>();

    private float explosionAmountLeft;

    public CannonBallExplosion(ServerLevel level, @Nullable Entity source, double x, double y, double z,
                               BlockPos centerPos, float maxExplodedAmount, float maxRadius,
                               @Nullable CannonballWhitelist whitelist) {
        this.level = level;
        this.source = source;
        this.center = new Vec3(x, y, z);
        this.radius = maxRadius;

        this.damageCalculator = source == null ? new ExplosionDamageCalculator() : new EntityBasedExplosionDamageCalculator(source);
        this.centerPos = centerPos;
        this.maxExplodedAmount = maxExplodedAmount;
        this.whitelist = maxRadius == 0 ? CannonballWhitelist.EMPTY : whitelist;
    }

    public List<BlockPos> getToBlow() {
        return toBlow;
    }

    public float getExploded() {
        return maxExplodedAmount - explosionAmountLeft;
    }

    public void explode() {
        Set<BlockPos> visited = new HashSet<>();
        Queue<BlockPos> toVisit = new ArrayDeque<>();
        AtomicReference<Float> explosionBudget = new AtomicReference<>(maxExplodedAmount); // Global budget

        toVisit.add(centerPos);

        while (!toVisit.isEmpty() && explosionBudget.get() > 0.25) {
            BlockPos currentPos = toVisit.poll();
            visit(currentPos, explosionBudget, visited, toVisit);
        }
        this.explosionAmountLeft = explosionBudget.get();

        //is this needed? idk if it's even correct or heck even misused
        ForgeHelper.fireOnExplosionDetonate(this.level, this, new ArrayList<>(), this.radius * 2f);

        breakBlocks();
    }

    private void visit(BlockPos pos,
                       AtomicReference<Float> explosionBudget,
                       Set<BlockPos> visited,
                       Queue<BlockPos> toVisit) {

        float r = this.radius + level.getRandom().nextFloat();
        if (!pos.equals(centerPos) && center.distanceToSqr(pos.getCenter()) > (r * r))
            return;
        if (!level.isInWorldBounds(pos) || visited.contains(pos))
            return;

        visited.add(pos);
        BlockState blockState = level.getBlockState(pos);
        FluidState fluidState = level.getFluidState(pos);

        boolean canPropagateExplosion = false;
        if (!blockState.isAir()) {
            if (whitelist != null && !whitelist.contains(blockState.getBlock())) return;
            Optional<Float> expRes = damageCalculator.getBlockExplosionResistance(this, level, pos, blockState, fluidState);
            if (expRes.isPresent()) {
                //arbitrary scale for resistance
                float resistance = (expRes.get() + 0.3F) * 0.3F;

                float newB = explosionBudget.get() - resistance;
                if (newB > 0.0F && damageCalculator.shouldBlockExplode(this, level, pos, blockState, 1)) {
                    toBlow.add(pos);
                    explosionBudget.set(newB);
                    canPropagateExplosion = true;
                }
            }
        }
        if (!canPropagateExplosion) return;

        List<BlockPos> neighborPos = new ArrayList<>();
        for (Direction d : Direction.values()) {
            neighborPos.add(pos.relative(d));
        }
        neighborPos.sort(Comparator.comparingDouble(p -> center.distanceToSqr(p.getCenter())));
        toVisit.addAll(neighborPos);
    }

    private void breakBlocks() {
        LivingEntity indirectSource = this.getIndirectSourceEntity();

        Util.shuffle(this.toBlow, this.level.getRandom());

        for (BlockPos blockPos : this.toBlow) {
            BlockState blockState = level.getBlockState(blockPos);
            if (!blockState.isAir()) {
                //this.level.destroyBlock(blockPos, hasDrop);
                destroyBlockNoEffects(blockPos, level, indirectSource, 512);
            }
        }
    }

    public boolean destroyBlockNoEffects(BlockPos pos, ServerLevel level, @Nullable Entity entity, int recursionLeft) {
        BlockState blockState = level.getBlockState(pos);
        if (blockState.isAir()) {
            return false;
        } else {
            FluidState fluidState = level.getFluidState(pos);
            //client does effects from the packet

            BlockEntity blockEntity = blockState.hasBlockEntity() ? level.getBlockEntity(pos) : null;
            Block.dropResources(blockState, level, pos, blockEntity, entity, ItemStack.EMPTY);

            boolean bl = level.setBlock(pos, fluidState.createLegacyBlock(), BaseFireBlock.UPDATE_ALL, recursionLeft);
            if (bl) {
                level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(entity, blockState));
            }

            return bl;
        }
    }

    // client. just visuals
    public static void playBreakEffects(Level level, Vec3 center, List<BlockPos> toBlow) {
        level.addParticle(ParticleTypes.EXPLOSION, center.x, center.y, center.z, 1.0, 0.0, 0.0);
        Multiset<SoundEvent> sounds = LinkedHashMultiset.create();
        for (BlockPos pos : toBlow) {
            BlockState state = level.getBlockState(pos);
            if (state.isAir() || state.getBlock() instanceof BaseFireBlock) continue;
            sounds.add(SuppPlatformStuff.getSoundType(state, pos, level, null).getBreakSound());
            level.addDestroyBlockEffect(pos, state);
            //level.levelEvent(2001, pos, Block.getId(state));
        }

        // var iter = sounds.elementSet().iterator();
        var iter = Multisets.copyHighestCountFirst(sounds).iterator();
        for (int i = 0; (i < 3) && iter.hasNext(); i++) {
            //TODO: make this depend on blocks broken
            level.playLocalSound(center.x, center.y, center.z, iter.next(), SoundSource.BLOCKS,
                    2.5f, 0.6F + level.getRandom().nextFloat() * 0.2f, false);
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
        return Explosion.getIndirectSourceEntity(source);
    }

    @Override
    public @Nullable Entity getDirectSourceEntity() {
        return source;
    }

    @Override
    public float radius() {
        return radius;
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
