package net.mehvahdjukaar.supplementaries.common.block.tiles;

import net.mehvahdjukaar.moonlight.api.block.IOwnerProtected;
import net.mehvahdjukaar.moonlight.api.block.OpenableContainerBlockTile;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.supplementaries.common.block.IKeyLockable;
import net.mehvahdjukaar.supplementaries.common.block.blocks.SafeBlock;
import net.mehvahdjukaar.supplementaries.common.inventories.SafeContainerMenu;
import net.mehvahdjukaar.supplementaries.common.items.components.SafeOwner;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModComponents;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.UUIDUtil;

public class SafeBlockTile extends OpenableContainerBlockTile implements IOwnerProtected, IKeyLockable {

    //max length a item name can have
    @Nullable
    private String password = null;
    private String ownerName = null;
    private UUID owner = null;

    public SafeBlockTile(BlockPos pos, BlockState state) {
        super(ModRegistry.SAFE_TILE.get(), pos, state, 27);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        //prevent container spill
    }


    public boolean handleAction(Player player, ItemStack stack) {
        Item item = stack.getItem();
        //clear ownership with tripwire
        boolean cleared = false;
        if (CommonConfigs.Functional.SAFE_SIMPLE.get()) {
            if ((item == Items.TRIPWIRE_HOOK || stack.is(ModTags.KEYS)) &&
                    (this.isOwnedBy(player) || (this.isNotOwnedBy(player) && player.isCreative()))) {
                cleared = true;
            }
        } else {
            if (player.isShiftKeyDown() && (player.isCreative() || this.getKeyStatus(stack).isCorrect())) {
                cleared = true;
            }
        }

        if (cleared) {
            this.clearPassword();
            this.onPasswordCleared(player, worldPosition);
            return true;
        }

        BlockPos frontPos = worldPosition.relative(getBlockState().getValue(SafeBlock.FACING));
        if (!level.getBlockState(frontPos).isRedstoneConductor(level, frontPos)) {
            if (CommonConfigs.Functional.SAFE_SIMPLE.get()) {
                UUID owner = this.getOwner();
                if (owner == null) {
                    owner = player.getUUID();
                    this.setOwner(owner);
                }
                if (!owner.equals(player.getUUID())) {
                    MiscUtils.displayClientMessage(player, Component.translatable("message.supplementaries.safe.owner", this.ownerName), true);
                    if (!player.isCreative()) {
                        return true;
                    }
                }
            } else {
                String key = this.getPassword();
                if (key == null) {
                    String newKey = IKeyLockable.getKeyPassword(stack);
                    if (newKey != null) {
                        this.setPassword(newKey);
                        this.onKeyAssigned(level, worldPosition, player, newKey);
                        return true;
                    }
                } else if (!this.canPlayerOpen(player, true) && !player.isCreative()) {
                    return true;
                }
            }
            if (player instanceof ServerPlayer sp) {
                PlatHelper.openCustomMenu(sp, this);
                PiglinAi.angerNearbyPiglins(sp.level(), player, true);
            }
        }

        return true;
    }

    @Override
    public KeyStatus getKeyInInventoryStatus(Player player) {
        if (player.isCreative()) return KeyStatus.CORRECT_KEY;
        return IKeyLockable.super.getKeyInInventoryStatus(player);
    }

    //call this instead of above one..
    public boolean canPlayerOpen(Player player, boolean feedbackMessage) {
        if (player == null || player.isCreative()) return true;
        if (CommonConfigs.Functional.SAFE_SIMPLE.get()) {
            if (this.isNotOwnedBy(player)) {
                if (feedbackMessage) {
                    MiscUtils.displayClientMessage(player, Component.translatable("message.supplementaries.safe.owner", this.ownerName), true);
                }
                return false;
            }
        } else {
            KeyStatus status = getKeyInInventoryStatus(player);
            if (feedbackMessage) {
                status.sendMessage(player, feedbackMessage ? "safe" : null);
            }
            return status.isCorrect();
        }
        return true;
    }


    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public void setPassword(String password) {
        this.password = password;
        this.setChanged();
    }

    @Override
    public void clearPassword() {
        this.ownerName = null;
        this.owner = null;
        this.password = null;
        this.setChanged();
        if (this.level != null)
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Nullable
    @Override
    public UUID getOwner() {
        return owner;
    }

    @Override
    public void setOwner(UUID owner) {
        if (this.level != null) {
            if (owner != null) {
                var p = level.getPlayerByUUID(owner);
                if (p != null) this.ownerName = p.getName().getString();
                this.owner = owner;
            }
            this.setChanged();
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    //TODO: use vanilla system??
    //default lockable tile method. just used for compat
    @Override
    public boolean canOpen(Player player) {
        if (!super.canOpen(player)) return false;
        return canPlayerOpen(player, false);
    }

    @Override
    public Component getDisplayName() {
        if (CommonConfigs.Functional.SAFE_SIMPLE.get()) {
            if (this.ownerName != null) {
                if (this.shouldShowPassword()) {
                    return (Component.translatable("gui.supplementaries.safe.name", this.ownerName, super.getDisplayName()));
                }
            }
        } else if (this.password != null) {
            if (this.shouldShowPassword()) {
                return (Component.translatable("gui.supplementaries.safe.password", this.password, super.getDisplayName()));
            }
        }
        return super.getDisplayName();
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("gui.supplementaries.safe");
    }

    @Override
    protected void playOpenSound(BlockState state) {
        Vec3i vec3i = state.getValue(SafeBlock.FACING).getUnitVec3i();
        double d0 = (double) this.worldPosition.getX() + 0.5D + vec3i.getX() / 2.0D;
        double d1 = (double) this.worldPosition.getY() + 0.5D + vec3i.getY() / 2.0D;
        double d2 = (double) this.worldPosition.getZ() + 0.5D + vec3i.getZ() / 2.0D;
        this.level.playSound(null, d0, d1, d2, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 0.5F, this.level.getRandom().nextFloat() * 0.1F + 0.65F);
    }

    @Override
    protected void playCloseSound(BlockState state) {
        Vec3i vec3i = state.getValue(SafeBlock.FACING).getUnitVec3i();
        double d0 = (double) this.worldPosition.getX() + 0.5D + vec3i.getX() / 2.0D;
        double d1 = (double) this.worldPosition.getY() + 0.5D + vec3i.getY() / 2.0D;
        double d2 = (double) this.worldPosition.getZ() + 0.5D + vec3i.getZ() / 2.0D;
        this.level.playSound(null, d0, d1, d2, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.5F, this.level.getRandom().nextFloat() * 0.1F + 0.65F);
    }

    @Override
    protected void updateBlockState(BlockState state, boolean open) {
        this.level.setBlock(this.getBlockPos(), state.setValue(SafeBlock.OPEN, open), 3);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.owner = input.read("Owner", UUIDUtil.CODEC).orElse(null);
        ownerName = input.getString("OwnerName").orElse(null);
        this.password = input.getString("Password").orElse(null);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.storeNullable("Owner", UUIDUtil.CODEC, this.getOwner());
        if (this.ownerName != null)
            output.putString("OwnerName", this.ownerName);
        if (this.password != null)
            output.putString("Password", this.password);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        SafeOwner safeOwner = SafeOwner.of(this.owner, this.ownerName, this.password);
        if (safeOwner != null) {
            components.set(ModComponents.SAFE_OWNER.get(), safeOwner);
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter componentInput) {
        super.applyImplicitComponents(componentInput);
        SafeOwner safeOwner = componentInput.get(ModComponents.SAFE_OWNER.get());
        if (safeOwner != null) {
            this.owner = safeOwner.owner();
            this.ownerName = safeOwner.ownerName();
            this.password = safeOwner.password();
        }
    }

    @Override
    public void removeComponentsFromTag(ValueOutput output) {
        super.removeComponentsFromTag(output);
        output.discard("Owner");
        output.discard("OwnerName");
        output.discard("Password");
    }

    @Override
    public boolean canPlaceItem(int index, ItemStack stack) {
        return MiscUtils.isAllowedInShulker(stack, this.getLevel()) && !getKeyStatus(stack).isCorrect();
    }

    @Override
    public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
        return false;
    }

    @Override
    public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
        return false;
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv) {
        if (inv.player.isSpectator()) return null;
        return new SafeContainerMenu(id, inv, this);
    }


}
