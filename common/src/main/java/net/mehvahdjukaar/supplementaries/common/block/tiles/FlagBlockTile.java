package net.mehvahdjukaar.supplementaries.common.block.tiles;

import net.mehvahdjukaar.moonlight.api.block.IColored;
import net.mehvahdjukaar.moonlight.api.util.WindHelper;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.block.blocks.FlagBlock;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.Nameable;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.chat.ComponentSerialization;

public class FlagBlockTile extends BlockEntity implements Nameable, IColored {

    //client side param
    public final float offset;
    private final DyeColor baseColor;
    @Nullable
    private Component name;
    private BannerPatternLayers patterns;

    private float windYaw = Float.NaN;
    private float prevWindYaw = Float.NaN;
    private float windStrength;
    private double waveTime;
    private double prevWaveTime;

    public FlagBlockTile(BlockPos pos, BlockState state) {
        this(pos, state, ((IColored) state.getBlock()).getColor());
    }

    public FlagBlockTile(BlockPos pos, BlockState state, DyeColor color) {
        super(ModRegistry.FLAG_TILE.get(), pos, state);
        this.baseColor = color;
        this.offset = 3f * (Mth.sin(this.worldPosition.getX()) + Mth.sin(this.worldPosition.getZ()));
        this.patterns = BannerPatternLayers.EMPTY;
    }

    public BannerPatternLayers getPatterns() {
        return this.patterns;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (!this.patterns.equals(BannerPatternLayers.EMPTY)) {
            output.store("patterns", BannerPatternLayers.CODEC, this.patterns);
        }
        output.storeNullable("CustomName", ComponentSerialization.CODEC, name);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);

        this.name = parseCustomNameSafe(input, "CustomName");
        // this.patterns = input.read("patterns", BannerPatternLayers.CODEC).orElse(BannerPatternLayers.EMPTY);
        input.read("patterns", BannerPatternLayers.CODEC).ifPresent(p -> this.patterns = p);
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter componentInput) {
        super.applyImplicitComponents(componentInput);
        this.patterns = componentInput.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY);
        this.name = componentInput.get(DataComponents.CUSTOM_NAME);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(DataComponents.BANNER_PATTERNS, this.patterns);
        components.set(DataComponents.CUSTOM_NAME, this.name);
    }

    @Override
    public void removeComponentsFromTag(ValueOutput output) {
        output.discard("patterns");
        output.discard("CustomName");
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, FlagBlockTile tile) {
        Vec3 wind = WindHelper.getWind(level, pos.getCenter());
        tile.windStrength = (float) wind.horizontalDistance();
        tile.prevWindYaw = tile.windYaw;
        tile.prevWaveTime = tile.waveTime;
        tile.waveTime += 0.7 + tile.windStrength * 3;
        float target = (float) (Mth.atan2(wind.x, wind.z) * Mth.RAD_TO_DEG);
        if (Float.isNaN(tile.windYaw)) {
            //keeps placed facing until theres some wind. indoors there never is
            if (tile.windStrength > 0.01f) {
                tile.windYaw = target;
                tile.prevWindYaw = target;
            }
        } else {
            // weak wind turns slow so it doesnt jitter around when direction is noisy
            tile.windYaw = Mth.rotLerp(Mth.clamp(tile.windStrength * 0.3f, 0, 0.1f), tile.windYaw, target);
        }
    }

    public float getWindYaw(float partialTicks) {
        return Mth.rotLerp(partialTicks, this.prevWindYaw, this.windYaw);
    }

    public double getWaveTime(float partialTicks) {
        return Mth.lerp(partialTicks, this.prevWaveTime, this.waveTime);
    }

    public float getWindStrength() {
        return windStrength;
    }

    public Direction getDirection() {
        return this.getBlockState().getValue(FlagBlock.FACING);
    }

    @Override
    public Component getName() {
        return this.name != null ? this.name : Component.translatable("block.supplementaries.flag_" + this.baseColor.getName());
    }

    @Override
    @Nullable
    public Component getCustomName() {
        return this.name;
    }

    public void setCustomName(Component component) {
        this.name = component;
    }

    @Nullable
    @Override
    public DyeColor getColor() {
        return this.baseColor;
    }

}