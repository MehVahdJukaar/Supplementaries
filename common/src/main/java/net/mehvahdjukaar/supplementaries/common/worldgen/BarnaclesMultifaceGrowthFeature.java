package net.mehvahdjukaar.supplementaries.common.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.MultifaceSpreadeableBlock;
import net.minecraft.world.level.block.MultifaceSpreader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

import java.util.Collection;
import java.util.List;
import java.util.Locale;

public class BarnaclesMultifaceGrowthFeature extends Feature<BarnaclesMultifaceGrowthFeature.Config> {

    public BarnaclesMultifaceGrowthFeature() {
        super(Config.CODEC);
    }

    public static boolean placeGrowthIfPossible(WorldGenLevel level, BlockPos pos, BlockState state, Config config, RandomSource random, Collection<Direction> directions) {
        if (config.requiresWater && (state.getFluidState().isEmpty())) return false;
        BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();

        for (Direction direction : directions) {
            BlockState b = level.getBlockState(mutableBlockPos.setWithOffset(pos, direction));
            if (cantBePlacedOn(b, config)) continue;

            BlockState blockState2 = config.placeBlock.getStateForPlacement(state, level, pos, direction);
            if (blockState2 != null) {
                level.setBlock(pos, blockState2, 3);
                if (random.nextFloat() < config.chanceOfSpreading) {
                    spreadFromFace(level, pos, blockState2, direction, config, random);
                }
                return true;
            }
        }
        return false;
    }

    //so spreader handles the blacklist
    private static boolean spreadFromFace(WorldGenLevel level, BlockPos pos, BlockState state, Direction face, Config config, RandomSource random) {
        MultifaceSpreader spreader = config.placeBlock.getSpreader();
        for (Direction dir : Direction.allShuffled(random)) {
            var target = spreader.getSpreadFromFaceTowardDirection(state, level, pos, face, dir, (l, p, to) ->
                    spreader.config.canSpreadInto(l, p, to) && !cantBePlacedOn(l.getBlockState(to.pos().relative(to.face())), config));
            if (target.isPresent()) {
                return spreader.spreadToFace(level, target.get(), false).isPresent();
            }
        }
        return false;
    }

    private static boolean cantBePlacedOn(BlockState state, Config config) {
        return state.is(config.cantBePlacedOn) || isAirOrWater(state);
    }

    private static boolean isAirOrWater(BlockState state) {
        return state.isAir() || state.is(Blocks.WATER);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        WorldGenLevel worldGenLevel = context.level();
        BlockPos startPos = context.origin();
        RandomSource randomSource = context.random();
        Config config = context.config();
        BlockState startState = worldGenLevel.getBlockState(startPos);
        if (startState.is(config.placeBlock)) {
            for (Direction d : Direction.allShuffled(randomSource)) {
                if (MultifaceBlock.hasFace(startState, d) && spreadFromFace(worldGenLevel, startPos, startState, d, config, randomSource)) {
                    return true;
                }
            }
            return false;
        }
        if (!isAirOrWater(startState)) {
            return false;
        } else {
            Collection<Direction> allDirs = config.getShuffledDirections(randomSource);
            if (placeGrowthIfPossible(worldGenLevel, startPos, startState, config, randomSource, allDirs)) {
                return true;
            } else {
                //we are in air or water but cant attach HERE, we try to find a wall
                BlockPos.MutableBlockPos mutableBlockPos = startPos.mutable();
                for (Direction direction : allDirs) {
                    mutableBlockPos.set(startPos);
                    BlockState freeState = startState;

                    int range;
                    if (direction.getAxis().isHorizontal()) {
                        range = Math.min(config.searchRange, 10);
                    } else {
                        range = config.searchRange;
                    }

                    for (int i = 0; i < range; ++i) {
                        BlockState blockState = worldGenLevel.getBlockState(mutableBlockPos.move(direction));
                        if (isAirOrWater(blockState) || blockState.is(config.placeBlock)) {
                            freeState = blockState;
                            continue;
                        }

                        mutableBlockPos.move(direction.getOpposite());
                        if (placeGrowthIfPossible(worldGenLevel, mutableBlockPos, freeState, config, randomSource, List.of(direction))) {
                            return true;
                        }
                        break;
                    }
                }

                return false;
            }
        }
    }


    private enum PlacementEnvironment implements StringRepresentable {
        ANY,
        CLIFFS;

        public static final Codec<PlacementEnvironment> CODEC = StringRepresentable.fromEnum(PlacementEnvironment::values);

        @Override
        public String getSerializedName() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }

    public record Config(MultifaceSpreadeableBlock placeBlock,
                         int searchRange,
                         PlacementEnvironment environment,
                         boolean requiresWater,
                         float chanceOfSpreading,
                         HolderSet<Block> cantBePlacedOn) implements FeatureConfiguration {


        public static final Codec<Config> CODEC = RecordCodecBuilder.create((instance) -> instance.group(
                BuiltInRegistries.BLOCK.byNameCodec().fieldOf("block").flatXmap(Config::validate, DataResult::success).orElse((MultifaceSpreadeableBlock) Blocks.GLOW_LICHEN).forGetter((c) -> c.placeBlock),
                Codec.intRange(1, 64).optionalFieldOf("search_range", 10).forGetter((c) -> c.searchRange),
                PlacementEnvironment.CODEC.optionalFieldOf("placement_environment", PlacementEnvironment.ANY).forGetter((c) -> c.environment),
                Codec.BOOL.optionalFieldOf("requires_water", false).forGetter((c) -> c.requiresWater),
                Codec.floatRange(0.0F, 1.0F).optionalFieldOf("chance_of_spreading", 0.5f).forGetter((c) -> c.chanceOfSpreading),
                RegistryCodecs.homogeneousList(Registries.BLOCK).fieldOf("cant_be_placed_on").forGetter((c) -> c.cantBePlacedOn)
        ).apply(instance, Config::new));

        private static DataResult<MultifaceSpreadeableBlock> validate(Block block) {
            if (block instanceof MultifaceSpreadeableBlock multifaceBlock) {
                return DataResult.success(multifaceBlock);
            } else {
                return DataResult.error(() -> "Growth block should be a multiface block");
            }
        }

        public Collection<Direction> getShuffledDirections(RandomSource random) {
            if (environment == PlacementEnvironment.CLIFFS) {
                return Direction.Plane.HORIZONTAL.shuffledCopy(random);
            }
            return Direction.allShuffled(random);
        }
    }
}
