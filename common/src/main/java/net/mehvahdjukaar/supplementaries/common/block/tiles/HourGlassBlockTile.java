package net.mehvahdjukaar.supplementaries.common.block.tiles;

import net.mehvahdjukaar.moonlight.api.block.ItemDisplayTile;
import net.mehvahdjukaar.supplementaries.common.block.blocks.HourGlassBlock;
import net.mehvahdjukaar.supplementaries.common.block.hourglass.HourglassTimeData;
import net.mehvahdjukaar.supplementaries.common.block.hourglass.HourglassTimesManager;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import org.jetbrains.annotations.Nullable;

import java.util.stream.IntStream;

public class HourGlassBlockTile extends ItemDisplayTile {
    private HourglassTimeData sandData = null;
    private float progress = 0; //0-1 percentage of progress
    private float prevProgress = 0;
    private int power = 0;
    //client
    private Identifier cachedTexture = null;

    public HourGlassBlockTile(BlockPos pos, BlockState state) {
        super(ModRegistry.HOURGLASS_TILE.get(), pos, state);
    }

    public static void tick(Level pLevel, BlockPos pPos, BlockState pState, HourGlassBlockTile tile) {
        Direction dir = pState.getValue(HourGlassBlock.FACING);
        HourglassTimeData data = tile.getSandData();
        if (!data.isEmpty()) {
            tile.prevProgress = tile.progress;
            if (dir == Direction.UP && tile.progress != 1) {
                tile.progress = Math.min(tile.progress + data.getIncrement(), 1f);
            } else if (dir == Direction.DOWN && tile.progress != 0) {
                tile.progress = Math.max(tile.progress - data.getIncrement(), 0f);
            }
        }

        if (!pLevel.isClientSide()) {
            //not setChanged, the update hook resets progress
            if (tile.progress != tile.prevProgress) pLevel.blockEntityChanged(pPos);

            int p;
            if (dir == Direction.DOWN) {
                p = 1 + (int) ((1 - tile.progress) * 14f);
            } else {
                p = 1 + (int) ((tile.progress) * 14f);
            }
            if (p != tile.power) {
                tile.power = p;
                pLevel.updateNeighbourForOutputSignal(pPos, pState.getBlock());
            }
        }
    }


    @Override
    public void serverSideUpdateWhenChanged(HolderLookup.Provider registries) {
        this.sandData = HourglassTimesManager.getInstance(registries)
                .getData(this.getDisplayedItem().getItem());
        int p = this.getDirection() == Direction.DOWN ? 1 : 0;
        int l = this.sandData.light();
        if (l != this.getBlockState().getValue(HourGlassBlock.LIGHT_LEVEL)) {
            if (this.level != null)
                level.setBlock(this.worldPosition, this.getBlockState()
                        .setValue(HourGlassBlock.LIGHT_LEVEL, l), 4 | 16);
        }
        this.prevProgress = p;
        this.progress = p;
    }

    @Override
    public void clientSideUpdateWhenChanged(HolderLookup.Provider registries) {
        this.sandData = HourglassTimesManager.getInstance(registries)
                .getData(this.getDisplayedItem().getItem());
        this.cachedTexture = null;
    }

    public HourglassTimeData getSandData() {
        //resolved late cause level is still null when loadAdditional runs on the server
        if (this.sandData == null) {
            this.sandData = HourglassTimesManager.getInstance(this.level.registryAccess())
                    .getData(this.getDisplayedItem().getItem());
        }
        return this.sandData;
    }

    public float getProgress(float partialTicks) {
        return Mth.lerp(partialTicks, this.prevProgress, this.progress);
    }

    public Identifier getTexture() {
        if (this.cachedTexture == null) {
            this.cachedTexture = this.getSandData().computeTexture(this.getDisplayedItem(), this.level);
        }
        return this.cachedTexture;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        this.cachedTexture = null;
        this.sandData = null;
        super.loadAdditional(input);
        //after super, it resets them
        this.progress = input.getFloatOr("Progress", 0);
        this.prevProgress = input.getFloatOr("PrevProgress", 0);
    }

    @Override
    public void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putFloat("Progress", this.progress);
        output.putFloat("PrevProgress", this.prevProgress);
    }

    @Override
    public boolean canPlaceItem(int index, ItemStack stack) {
        return this.isEmpty() && !HourglassTimesManager.getInstance(level)
                .getData(stack.getItem()).isEmpty();
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return IntStream.range(0, this.getContainerSize()).toArray();
    }

    @Override
    public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
        if (direction == Direction.UP) {
            return this.canPlaceItem(0, stack);
        }
        return false;
    }

    @Override
    public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
        Direction dir = this.getBlockState().getValue(HourGlassBlock.FACING);
        return (dir == Direction.UP && this.progress == 1) || (dir == Direction.DOWN && this.progress == 0);
    }

    public Direction getDirection() {
        return this.getBlockState().getValue(HourGlassBlock.FACING);
    }

    public int getPower() {
        return power;
    }

    //TODO: better sound event
    @Override
    public SoundEvent getAddItemSound() {
        return SoundEvents.SAND_PLACE;
    }
}