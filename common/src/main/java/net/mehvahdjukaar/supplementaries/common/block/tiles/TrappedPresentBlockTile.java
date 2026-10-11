package net.mehvahdjukaar.supplementaries.common.block.tiles;


import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.supplementaries.common.block.blocks.PresentBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.TrappedPresentBlock;
import net.mehvahdjukaar.supplementaries.common.block.fire_behaviors.FireBehaviorsManager;
import net.mehvahdjukaar.supplementaries.common.block.fire_behaviors.IFireItemBehavior;
import net.mehvahdjukaar.supplementaries.common.inventories.TrappedPresentContainerMenu;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class TrappedPresentBlockTile extends AbstractPresentBlockTile {

    public TrappedPresentBlockTile(BlockPos pos, BlockState state) {
        super(ModRegistry.TRAPPED_PRESENT_TILE.get(), pos, state);
    }

    public static boolean isPrimed(ItemStack stack) {
        var beData = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        if (beData != null) {
            CompoundTag tag = beData.getUnsafe().getCompoundOrEmpty("BlockEntityTag");
            return tag.contains("Items");
        }
        return false;
    }

    @Override
    protected void loadAdditional(ValueInput input){
        super.loadAdditional(input);
        if (this.level != null && !this.level.isClientSide()) {
            boolean empty = this.getItem(0).isEmpty();
            this.level.setBlock(this.getBlockPos(),
                    this.getBlockState().setValue(PresentBlock.PACKED, !empty), 3);
        }
    }

    @Override
    public boolean canHoldItems() {
        return this.isPrimed();
    }

    public boolean isPrimed() {
        return this.getBlockState().getValue(TrappedPresentBlock.PACKED);
    }

    public void updateState(boolean primed) {
        if (!this.level.isClientSide() && this.isPrimed() != primed) {
            if (primed) {
                this.level.playSound(null, this.worldPosition,
                        ModSounds.PRESENT_PACK.get(), SoundSource.BLOCKS, 1,
                        level.getRandom().nextFloat() * 0.1F + 0.95F);
            } else {
                this.level.playSound(null, this.worldPosition,
                        ModSounds.PRESENT_BREAK.get(), SoundSource.BLOCKS, 0.75F,
                        level.getRandom().nextFloat() * 0.1F + 1.2F);

            }
            this.level.setBlock(this.getBlockPos(), this.getBlockState().setValue(TrappedPresentBlock.PACKED, primed), 3);
        }
    }

    @Override
    public boolean canOpen(Player player) {
        if (!super.canOpen(player)) return false;
        if (!this.isUnused()) return false;
        return !this.isPrimed();
    }

    @Override
    public InteractionResult interact(Level level, BlockPos pos, BlockState state, Player player) {
        if (state.getValue(TrappedPresentBlock.ON_COOLDOWN)) {
            return InteractionResult.FAIL;
        }
        if (this.isUnused()) {
            if (this.canOpen(player)) {
                if (player instanceof ServerPlayer serverPlayer) {
                    PlatHelper.openCustomMenu(serverPlayer, this);
                    PiglinAi.angerNearbyPiglins(serverPlayer.level(), player, true);
                }
            } else {
                //boom!
                detonate(level, pos, state, player);
            }
            return InteractionResult.SUCCESS;

        }
        return InteractionResult.PASS;
    }

    public void detonate(LevelAccessor level, BlockPos pos, BlockState state, @Nullable Player opener) {

        level.setBlock(pos, state.setValue(TrappedPresentBlock.ON_COOLDOWN, true), 3);
        level.scheduleTick(pos, state.getBlock(), 10);

        if (level instanceof ServerLevel sl) {
            ItemStack stack = this.getItem(0);
            IFireItemBehavior behavior = FireBehaviorsManager.getPresentBehavior(stack.getItem());
            this.updateState(false);
            if (behavior.fire(stack.copyWithCount(1), sl, pos, 0.4f, new Vec3(0, 1, 0),
                    0.35f, 11, opener)) {
                stack.shrink(1);
            }

            sl.blockEvent(pos, this.getBlockState().getBlock(), TrappedPresentBlock.DETONATE_EVENT, 0);
        }

    }

    @Override
    public Component getDefaultName() {
        return Component.translatable("gui.supplementaries.trapped_present");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv) {
        if (inv.player.isSpectator()) return null;
        return new TrappedPresentContainerMenu(id, inv, this);
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }
}
