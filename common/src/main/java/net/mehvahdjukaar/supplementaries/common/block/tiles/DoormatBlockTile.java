package net.mehvahdjukaar.supplementaries.common.block.tiles;

import net.mehvahdjukaar.moonlight.api.block.ItemDisplayTile;
import net.mehvahdjukaar.moonlight.api.client.IScreenProvider;
import net.mehvahdjukaar.supplementaries.client.screens.DoormatScreen;
import net.mehvahdjukaar.supplementaries.common.block.ITextHolderProvider;
import net.mehvahdjukaar.supplementaries.common.block.TextHolder;
import net.mehvahdjukaar.supplementaries.common.block.blocks.DoormatBlock;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class DoormatBlockTile extends ItemDisplayTile implements ITextHolderProvider, IScreenProvider {
    public static final int MAX_LINES = 3;

    public final TextHolder textHolder;
    @Nullable
    private UUID playerWhoMayEdit;
    private boolean isWaxed = false;

    public DoormatBlockTile(BlockPos pos, BlockState state) {
        super(ModRegistry.DOORMAT_TILE.get(), pos, state);
        this.textHolder = new TextHolder(MAX_LINES, 75);
    }

    @Override
    public TextHolder getTextHolder(int i) {
        return this.textHolder;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.textHolder.load(input, this.level, this.getBlockPos());
        this.isWaxed = input.getBooleanOr("Waxed", false);
    }

    @Override
    public void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        this.textHolder.save(output);
        if (isWaxed) output.putBoolean("Waxed", isWaxed);
    }

    public Direction getDirection() {
        return this.getBlockState().getValue(DoormatBlock.FACING);
    }

    @Override
    public void openScreen(Level level, Player player, Direction direction, Vec3 pos) {
        DoormatScreen.open(this);
    }

    @Override
    public SoundEvent getAddItemSound() {
        return SoundEvents.BRUSH_GENERIC;
    }

    @Override
    public boolean isWaxed() {
        return isWaxed;
    }

    @Override
    public void setWaxed(boolean waxed) {
        isWaxed = waxed;
    }

    @Override
    public UUID getCurrentUser() {
        return playerWhoMayEdit;
    }

    @Override
    public void setCurrentUser(@Nullable UUID playerWhoMayEdit) {
        this.playerWhoMayEdit = playerWhoMayEdit;
    }

    @Override
    public boolean canTakeItem(Container container, int i, ItemStack itemStack) {
        return false;
    }

    @Override
    public boolean canPlaceItem(int index, ItemStack stack) {
        return false;
    }

}