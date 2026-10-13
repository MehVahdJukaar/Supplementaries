package net.mehvahdjukaar.supplementaries.common.block.blocks;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.mehvahdjukaar.moonlight.api.events.IFireConsumeBlockEvent;
import net.mehvahdjukaar.moonlight.api.misc.EventCalled;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.supplementaries.common.block.ISimpleBrushable;
import net.mehvahdjukaar.supplementaries.common.entities.FallingAshEntity;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModParticles;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.ColorRGBA;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.ColoredFallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.entity.InsideBlockEffectApplier;

public class AshLayerBlock extends ColoredFallingBlock implements ISimpleBrushable {
    public static final IntegerProperty LAYERS = BlockStateProperties.LAYERS;
    public static final MapCodec<AshLayerBlock> CODEC = RecordCodecBuilder.mapCodec((instance) -> instance.group(
            ColorRGBA.CODEC.fieldOf("falling_dust_color").forGetter((coloredFallingBlock) -> coloredFallingBlock.dustColor),
            propertiesCodec()).apply(instance, AshLayerBlock::new));
    //thanks mojang
    public static final ThreadLocal<Boolean> RECURSION_HACK = ThreadLocal.withInitial(() -> false);
    //TODO: add this
    public static final int GRASS_SPREAD_WIDTH = 3;
    private static final int MAX_LAYERS = 8;
    protected static final VoxelShape[] SHAPE_BY_LAYER = new VoxelShape[MAX_LAYERS + 1];

    static {
        Arrays.setAll(SHAPE_BY_LAYER, l -> Block.box(0.0D, 0.0D, 0.0D, 16.0D,
                Math.max(0.5, l * 2d), 16.0D));
    }

    public AshLayerBlock(ColorRGBA color, Properties properties) {
        super(color, properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(LAYERS, 1));
    }

    @EventCalled
    public static void tryConvertToAsh(IFireConsumeBlockEvent event) {
        double chance = CommonConfigs.Building.ASH_BURN_CHANCE.get();
        BlockState state = event.getState();

        //no ash from non-solid blocks
        if (chance != 0 && state.isSolid()) {
            LevelAccessor level = event.getLevel();
            BlockPos pos = event.getPos();

            //IW stuff
            if (event.getFinalState() != null) return;

            Item i = state.getBlock().asItem();
            int count = PlatHelper.getBurnTime(i.getDefaultInstance()) / 100;
            if (i.builtInRegistryHolder().is(ItemTags.LOGS_THAT_BURN)) count += 2;

            if (count > 0) {
                int layers = Mth.clamp(level.getRandom().nextInt(count), 1, 8);
                if (layers != 0) {
                    if (level instanceof ServerLevel sl) {
                        sl.sendParticles(ModParticles.ASH_PARTICLE.get(), pos.getX() + 0.5D,
                                pos.getY() + 0.5D, pos.getZ() + 0.5D, 10 + layers,
                                0.5D, 0.5D, 0.5D, 0.0D);
                    }
                    event.setFinalState(ModRegistry.ASH_BLOCK.get().defaultBlockState()
                            .setValue(AshLayerBlock.LAYERS, layers));
                }
            }
        }
    }

    //TODO: bonemeal thing
    public static boolean applyBonemeal(ItemStack stack, Level level, BlockPos pos, Player player) {
        BlockState blockstate = level.getBlockState(pos);
        if (blockstate.getBlock() instanceof BonemealableBlock bonemealableblock) {
            if (bonemealableblock.isValidBonemealTarget(level, pos, blockstate)) {

                if (level instanceof ServerLevel serverLevel) {
                    if (bonemealableblock.isBonemealSuccess(level, level.getRandom(), pos, blockstate)) {
                        bonemealableblock.performBonemeal(serverLevel, level.getRandom(), pos, blockstate);
                    }

                    stack.shrink(1);
                }

                return true;
            }
        }

        return false;
    }

    public static boolean updateBasaltBelow(BlockPos selfPos, Level level) {
        if (level.getBlockState(selfPos.below()) == Blocks.BASALT.defaultBlockState()) {
            level.setBlock(selfPos.below(), ModRegistry.ASHEN_BASALT.get().defaultBlockState(), 2);
            return true;
        }
        return false;
    }

    @SuppressWarnings("all")
    @Override
    public MapCodec<ColoredFallingBlock> codec() {
        return (MapCodec) CODEC;
    }

    @Override
    public boolean brush(BlockState state, BlockPos pos, Level level, ItemStack stack, Player livingEntity,
                         HumanoidArm arm, BlockHitResult hit, Vec3 particlesDir) {
        int layers = state.getValue(LAYERS);
        if (layers > 1) {
            level.setBlockAndUpdate(pos, state.setValue(LAYERS, layers - 1));
        } else {
            level.removeBlock(pos, false);
        }

        //same as brush but dif sound and particles
        spawnBrushParticles(level, hit, ModParticles.ASH_PARTICLE.get(), particlesDir, arm);
        level.playSound(livingEntity, pos, SoundEvents.BRUSH_SAND, SoundSource.BLOCKS);

        return true;
    }

    private void spawnBrushParticles(Level level, BlockHitResult hitResult, ParticleOptions particles,
                                     Vec3 del, HumanoidArm arm) {
        int i = arm == HumanoidArm.RIGHT ? 1 : -1;
        int j = level.getRandom().nextInt(12, 16);
        Direction direction = hitResult.getDirection();
        Vec3 pos = hitResult.getLocation();

        del = del.scale(0.1f);
        for (int k = 0; k < j; ++k) {
            level.addParticle(particles, pos.x - (double) (direction == Direction.WEST ? 1.0E-6F : 0.0F),
                    pos.y, pos.z - (double) (direction == Direction.NORTH ? 1.0E-6F : 0.0F),
                    del.x() * (double) i * 3.0 * level.getRandom().nextDouble(),
                    0.0, del.z() * (double) i * 3.0 * level.getRandom().nextDouble());
        }

    }

    @Override
    public void onProjectileHit(Level level, BlockState state, BlockHitResult pHit, Projectile projectile) {
        BlockPos pos = pHit.getBlockPos();
        if (projectile instanceof AbstractThrownPotion potion && potion.getItem()
                .getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(Potions.WATER)) {
            Entity entity = projectile.getOwner();
            boolean flag = entity == null || entity instanceof Player || PlatHelper.isMobGriefingOn(level, entity);
            if (flag) {
                this.removeOneLayer(state, pos, level);
            }
        }
    }

    @Override
    public void onPlace(BlockState state, Level worldIn, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (state.getBlock() != oldState.getBlock()) {
            worldIn.scheduleTick(pos, this, this.getDelayAfterPlace());
        }
    }

    @Override
    public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        return SHAPE_BY_LAYER[pState.getValue(LAYERS)];
    }

    @Override
    public VoxelShape getCollisionShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        if (pContext instanceof EntityCollisionContext c) {
            var e = c.getEntity();
            if (e instanceof LivingEntity) {
                return SHAPE_BY_LAYER[pState.getValue(LAYERS) - 1];
            }
        }
        return this.getShape(pState, pLevel, pPos, pContext);
    }

    @Override
    public VoxelShape getBlockSupportShape(BlockState pState, BlockGetter pReader, BlockPos pPos) {
        return SHAPE_BY_LAYER[pState.getValue(LAYERS)];
    }

    @Override
    public VoxelShape getVisualShape(BlockState pState, BlockGetter pReader, BlockPos pPos, CollisionContext pContext) {
        return SHAPE_BY_LAYER[pState.getValue(LAYERS)];
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType pathType) {
        if (pathType == PathComputationType.LAND) {
            return state.getValue(LAYERS) <= MAX_LAYERS / 2;
        }
        return false;
    }

    @Override
    public boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    //ugly but works
    @Override
    public BlockState updateShape(BlockState state, LevelReader world, ScheduledTickAccess ticks, BlockPos currentPos, Direction direction, BlockPos otherPos, BlockState facingState, RandomSource random) {
        if (world instanceof ServerLevel serverLevel) {
            BlockPos pos = currentPos.above();
            BlockState state1 = world.getBlockState(pos);

            while (state1.is(this)) {
                serverLevel.scheduleTick(pos, this, this.getDelayAfterPlace());
                pos = pos.above();
                state1 = serverLevel.getBlockState(pos);
            }
            updateBasaltBelow(currentPos, serverLevel);
        }
        return super.updateShape(state, world, ticks, currentPos, direction, otherPos, facingState, random);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource pRand) {
        BlockState below = level.getBlockState(pos.below());
        if ((FallingAshEntity.isFree(below) || hasIncompleteAshPileBelow(below)) && pos.getY() >= level.getMinY()) {

            while (state.is(this)) {
                FallingBlockEntity fallingblockentity = FallingAshEntity.fall(level, pos, state);
                this.falling(fallingblockentity);

                pos = pos.above();
                state = level.getBlockState(pos);
            }
        }
    }

    private boolean hasIncompleteAshPileBelow(BlockState state) {
        return state.is(this) && state.getValue(LAYERS) != MAX_LAYERS;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState blockstate = context.getLevel().getBlockState(context.getClickedPos());
        if (blockstate.is(this)) {
            int i = blockstate.getValue(LAYERS);
            return blockstate.setValue(LAYERS, Math.min(MAX_LAYERS, i + 1));
        } else {
            return super.getStateForPlacement(context);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LAYERS);
    }

    @Override
    public void randomTick(BlockState pState, ServerLevel level, BlockPos pPos, RandomSource pRandom) {
        if (CommonConfigs.Building.ASH_RAIN.get()) {
            if (level.isRainingAt(pPos.above()) && level.getRandom().nextInt(4) == 0) {
                this.removeOneLayer(pState, pPos, level);
            }
        }
    }

    @Override
    public void handlePrecipitation(BlockState pState, Level level, BlockPos pPos, Biome.Precipitation pPrecipitation) {
        super.handlePrecipitation(pState, level, pPos, pPrecipitation);
        if (CommonConfigs.Building.ASH_RAIN.get()) {
            if (level.getRandom().nextInt(2) == 0) {
                this.removeOneLayer(pState, pPos, level);
            }
        }
    }

    private void removeOneLayer(BlockState state, BlockPos pos, Level level) {
        int levels = state.getValue(LAYERS);
        if (levels > 1) level.setBlockAndUpdate(pos, state.setValue(LAYERS, levels - 1));
        else level.removeBlock(pos, false);
    }

    @Override
    public boolean canBeReplaced(BlockState pState, BlockPlaceContext useContext) {
        int i = pState.getValue(LAYERS);
        if (useContext.getItemInHand().is(this.asItem()) && i < MAX_LAYERS) {
            boolean ret = true;
            if (RECURSION_HACK.get()) return true;
            RECURSION_HACK.set(true);
            //directional placing context, called from the block entity, will override replacing clicked caling this again
            if (useContext.replacingClickedOnBlock()) {
                ret = useContext.getClickedFace() == Direction.UP;
            }
            RECURSION_HACK.set(false);
            return ret;
        } else {
            return i <= 3;
        }
    }

    @Override
    public boolean canBeReplaced(BlockState state, Fluid fluid) {
        return true;
    }

    private void addParticle(Entity entity, BlockPos pos, Level level, int layers, float upSpeed) {
        level.addParticle(ModParticles.ASH_PARTICLE.get(), entity.getX(), pos.getY() + layers * (1 / 8f), entity.getZ(),
                Mth.randomBetween(level.getRandom(), -1.0F, 1.0F) * 0.083333336F,
                upSpeed,
                Mth.randomBetween(level.getRandom(), -1.0F, 1.0F) * 0.083333336F);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier, boolean isPrecise) {
        if (level.isClientSide()) {
            if (!(entity instanceof LivingEntity) || entity.getBlockStateOn().is(this)) {

                boolean bl = entity.xOld != entity.getX() || entity.zOld != entity.getZ();
                if (bl && level.getRandom().nextInt(2) == 0) {
                    addParticle(entity, pos, level, state.getValue(LAYERS), 0.05f);
                }
            }
        }
        super.entityInside(state, level, pos, entity, effectApplier, isPrecise);
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double height) {
        int layers = state.getValue(LAYERS);
        entity.causeFallDamage(height, layers > 2 ? 0.3f : 1, level.damageSources().fall());
        if (level.isClientSide()) {
            for (int i = 0; i < Math.min(12, height * 1.4); i++) {

                addParticle(entity, pos, level, layers, 0.12f);
            }
        }
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @org.jetbrains.annotations.Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        updateBasaltBelow(pos, level);
    }

    //TODO: ash pahtfinding

    @Override
    public void onLand(Level level, BlockPos pos, BlockState state, BlockState replaceableState, FallingBlockEntity fallingBlock) {
        super.onLand(level, pos, state, replaceableState, fallingBlock);
        updateBasaltBelow(pos, level);
    }
    /*
    public void performBonemeal(ServerLevel level, Random random, BlockPos pos, BlockState state) {
        BlockPos blockpos = pos.above();
        BlockState blockstate = Blocks.GRASS.defaultBlockState();

        label46:
        for(int i = 0; i < 128; ++i) {
            BlockPos pos1 = blockpos;

            for(int j = 0; j < i / 16; ++j) {
                pos1 = pos1.offset(random.nextInt(GRASS_SPREAD_WIDTH) - 1,
                        (random.nextInt(GRASS_SPREAD_WIDTH) - 1) * random.nextInt(3) / 2,
                        random.nextInt(GRASS_SPREAD_WIDTH) - 1);
                if (!level.getBlockState(pos1.below()).is(this) ||
                        level.getBlockState(pos1).isCollisionShapeFullBlock(level, pos1)) {
                    continue label46;
                }
            }

            BlockState state1 = level.getBlockState(pos1);
            //if (state1.is(blockstate.getBlock()) && random.nextInt(10) == 0) {
            //    ((BonemealableBlock)blockstate.getBlock()).performBonemeal(level, random, pos1, state1);
            //}

            if (state1.isAir()) {
                PlacedFeature placedfeature;
                if (random.nextInt(8) == 0) {
                    List<ConfiguredFeature<?, ?>> list = level.getBiome(pos1).getGenerationSettings().getFlowerFeatures();
                    if (list.isEmpty()) {
                        continue;
                    }

                    placedfeature = ((RandomPatchConfiguration)list.get(0).config()).feature().get();
                } else {
                    placedfeature = VegetationPlacements.GRASS_BONEMEAL;
                }

                placedfeature.place(level, level.getChunkSource().getGenerator(), random, pos1);
            }
        }

    }
    */

}
