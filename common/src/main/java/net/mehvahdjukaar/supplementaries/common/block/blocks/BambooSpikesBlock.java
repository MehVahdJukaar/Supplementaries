package net.mehvahdjukaar.supplementaries.common.block.blocks;

import com.google.common.base.Suppliers;
import com.mojang.authlib.GameProfile;
import net.mehvahdjukaar.candlelight.api.VirtualOverride;
import net.mehvahdjukaar.moonlight.api.block.IBlockHolder;
import net.mehvahdjukaar.moonlight.api.block.IPistonMotionReact;
import net.mehvahdjukaar.moonlight.api.block.ISoftFluidConsumer;
import net.mehvahdjukaar.moonlight.api.block.IWashable;
import net.mehvahdjukaar.moonlight.api.block.WaterBlock;
import net.mehvahdjukaar.moonlight.api.fluids.MLBuiltinSoftFluids;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluidStack;
import net.mehvahdjukaar.moonlight.api.util.FakePlayerManager;
import net.mehvahdjukaar.moonlight.api.util.PotionBottleType;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.moonlight.api.util.math.MthUtils;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BambooSpikesBlockTile;
import net.mehvahdjukaar.supplementaries.common.misc.block_movement.ICarryingMovingPiston;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.QuarkCompat;
import net.mehvahdjukaar.supplementaries.reg.ModComponents;
import net.mehvahdjukaar.supplementaries.reg.ModDamageSources;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.LingeringPotionItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

import static net.mehvahdjukaar.supplementaries.common.items.BambooSpikesTippedItem.getPotion;

import net.minecraft.world.entity.InsideBlockEffectApplier;

public class BambooSpikesBlock extends WaterBlock implements ISoftFluidConsumer, EntityBlock, IWashable, IPistonMotionReact {
    public static final EnumProperty<Direction> FACING = DirectionalBlock.FACING;
    public static final BooleanProperty TIPPED = ModBlockProperties.TIPPED;
    protected static final EnumMap<Direction, VoxelShape> SHAPES = MthUtils.getAllRotatedVoxelShapes(
            Block.box(0.0D, 0.0D, 15.0D, 16.0D, 16.0D, 16.0D));
    private static final GameProfile SPIKE_PLAYER = new GameProfile(UUID.randomUUID(), "Spike Fake Player");
    private static final Supplier<Boolean> TIPPED_ENABLED = Suppliers.memoize(CommonConfigs.Functional.TIPPED_SPIKES_ENABLED::get);

    public BambooSpikesBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH).setValue(WATERLOGGED, false).setValue(TIPPED, false));
    }

    public static DamageSource getDamageSource(Level level) {
        if (CommonConfigs.Functional.BAMBOO_SPIKES_DROP_LOOT.get()) {
            var fakePlayer = FakePlayerManager.get(SPIKE_PLAYER, level);
            if (fakePlayer instanceof ServerPlayer sp) {
                sp.getAdvancements().stopListening();
                sp.setGameMode(GameType.SPECTATOR);
            }
            return ModDamageSources.spikePlayer(fakePlayer);
        }
        return ModDamageSources.spike(level);
    }

    public static boolean tryAddingPotion(BlockState state, LevelAccessor world, BlockPos pos, PotionContents potion, @Nullable Entity adder) {
        world.setBlock(pos, state.setValue(TIPPED, true), 0);
        BlockEntity te = world.getBlockEntity(pos);
        if (te instanceof BambooSpikesBlockTile tile && tile.tryApplyPotion(potion)) {
            world.playSound(null, pos, SoundEvents.HONEY_BLOCK_FALL, SoundSource.BLOCKS, 0.5F, 1.5F);
            world.setBlock(pos, state.setValue(TIPPED, true), 3);
            world.gameEvent(adder, GameEvent.BLOCK_CHANGE, pos);
            return true;
        }
        if (te != null) te.setRemoved();
        world.setBlock(pos, state.setValue(TIPPED, false), 0);
        return false;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rot) {
        return state.setValue(FACING, rot.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirrorIn) {
        return state.rotate(mirrorIn.getRotation(state.getValue(FACING)));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        ItemStack stack = context.getItemInHand();
        var charges = stack.getOrDefault(ModComponents.CHARGES.get(), 0);
        boolean hasPotion = stack.has(DataComponents.POTION_CONTENTS);
        return super.getStateForPlacement(context).setValue(FACING, context.getClickedFace())
                .setValue(TIPPED, charges != 0 && hasPotion);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        List<ItemStack> list = new ArrayList<>();
        list.add(this.getSpikeItem(builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY)));
        return list;
    }

    //TODO: fix pathfinding

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    public VoxelShape getInteractionShape(BlockState state, BlockGetter worldIn, BlockPos pos) {
        return Shapes.block();
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entityIn, InsideBlockEffectApplier effectApplier, boolean isPrecise) {
        if (entityIn instanceof Player player && player.isCreative()) return;
        if (entityIn instanceof LivingEntity le && entityIn.isAlive()) {
            boolean up = state.getValue(FACING) == Direction.UP;
            double vy = up ? 0.45 : 0.95;
            //does not reset fall distance
            double fall = entityIn.fallDistance;
            entityIn.makeStuckInBlock(state, new Vec3(0.95D, vy, 0.95D));
            entityIn.fallDistance = fall;

            if (!level.isClientSide()) {
                if (up && entityIn instanceof Player && entityIn.isShiftKeyDown()) return;
                float damage = entityIn.getY() > (pos.getY() + 0.0625) ? 3 : 1.5f;
                entityIn.hurt(getDamageSource(level), damage);
                if (state.getValue(TIPPED)) {
                    if (level.getBlockEntity(pos) instanceof BambooSpikesBlockTile te) {
                        if (te.interactWithEntity(le, level)) {
                            level.setBlock(pos, state.setValue(BambooSpikesBlock.TIPPED, false), 3);
                            level.gameEvent(entityIn, GameEvent.BLOCK_CHANGE, pos);
                        }
                    }
                }
            }
        }
    }

    @VirtualOverride("neoforge")
    public @Nullable PathType getBlockPathType(BlockState state, BlockGetter level, BlockPos pos, @Nullable Mob mob) {
        return PathType.DAMAGING;
    }

    @VirtualOverride("neoforge")
    public @Nullable PathType getAdjacentBlockPathType(BlockState state, BlockGetter level, BlockPos pos, @Nullable Mob mob, PathType originalType) {
        return PathType.DAMAGING;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (!TIPPED_ENABLED.get() || state.getValue(TIPPED))
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (stack.getItem() instanceof LingeringPotionItem) {
            PotionContents potion = getPotion(stack);
            if (tryAddingPotion(state, level, pos, potion, player)) {
                if (!player.isCreative())
                    player.setItemInHand(hand, ItemUtils.createFilledResult(stack.copy(), player, new ItemStack(Items.GLASS_BOTTLE), false));
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WATERLOGGED, TIPPED);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return this.getSpikeItem(level.getBlockEntity(pos));
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        return pState.getValue(TIPPED) ? new BambooSpikesBlockTile(pPos, pState) : null;
    }

    @Override
    public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
        if (0.01 > random.nextFloat() && state.getValue(TIPPED)) {
            if (world.getBlockEntity(pos) instanceof BambooSpikesBlockTile tile) {
                tile.makeParticle(world);
            }
        }
    }

    @Override
    public boolean tryAcceptingFluid(Level world, BlockState state, BlockPos pos, SoftFluidStack fluid) {
        if (!TIPPED_ENABLED.get() || state.getValue(TIPPED)) return false;
        if (fluid.is(MLBuiltinSoftFluids.POTION) && PotionBottleType.getOrDefault(fluid) == PotionBottleType.LINGERING) {
            var content = getPotion(fluid);
            return tryAddingPotion(state, world, pos, content, null);
        }
        return false;
    }

    @Override
    public boolean tryWash(Level level, BlockPos pos, BlockState state, Vec3 hitVec) {
        if (state.getValue(TIPPED)) {
            if (!level.isClientSide()) {
                var te = level.getBlockEntity(pos);
                if (te != null) te.setRemoved();
                level.setBlock(pos, state.setValue(TIPPED, false), 3);
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean ticksWhileMoved() {
        return true;
    }

    @Override
    public void moveTick(Level level, BlockPos pos, BlockState movedState, AABB aabb, PistonMovingBlockEntity tile) {
        boolean sameDir = (movedState.getValue(BambooSpikesBlock.FACING).equals(tile.getDirection()));
        for (LivingEntity le : level.getEntitiesOfClass(LivingEntity.class, aabb)) {
            if (le instanceof Player player && player.isCreative()) continue;
            if (movedState.getValue(TIPPED)) applyCarriedPotion(level, pos, movedState, le, tile);
            le.hurt(getDamageSource(level), sameDir ? 3 : 1);
        }
    }

    private static void applyCarriedPotion(Level level, BlockPos pos, BlockState movedState, LivingEntity le, PistonMovingBlockEntity tile) {
        ICarryingMovingPiston carrying = (ICarryingMovingPiston) tile;
        boolean carriedByUs = carrying.supp$getCarriedBlockEntityNbt() != null;

        BlockEntity be;
        if (carriedByUs) be = carrying.supp$getOrCreateCachedCarriedBlockEntity();
        else if (CompatHandler.QUARK) be = QuarkCompat.getMovingBlockEntity(pos, movedState, level);
        else return;
        if (!(be instanceof BambooSpikesBlockTile spikes)) return;
        if (spikes.interactWithEntity(le, level) && tile instanceof IBlockHolder holder) {
            holder.setHeldBlock(movedState.setValue(TIPPED, false));
        }
        CompoundTag tag = spikes.saveWithFullMetadata(level.registryAccess());
        if (carriedByUs) carrying.supp$setCarriedBlockEntityNbt(tag);
        else QuarkCompat.setMovingBlockEntityData(level, pos, tag);
    }

    public ItemStack getSpikeItem(@Nullable BlockEntity te) {
        if (te instanceof BambooSpikesBlockTile tile) {
            return Utils.saveTileToItem(tile);
        }
        return ModRegistry.BAMBOO_SPIKES_ITEM.get().getDefaultInstance();
    }
}