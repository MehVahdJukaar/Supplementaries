package net.mehvahdjukaar.supplementaries.common.block.tiles;

import net.mehvahdjukaar.moonlight.api.block.IOneUserInteractable;
import net.mehvahdjukaar.moonlight.api.block.IWaxable;
import net.mehvahdjukaar.moonlight.api.client.IScreenProvider;
import net.mehvahdjukaar.moonlight.api.client.model.ExtraModelData;
import net.mehvahdjukaar.moonlight.api.client.model.IExtraModelDataProvider;
import net.mehvahdjukaar.moonlight.api.client.model.ModelDataKey;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.client.screens.BlackBoardScreen;
import net.mehvahdjukaar.supplementaries.common.block.IGlowable;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.blocks.NoticeBoardBlock;
import net.mehvahdjukaar.supplementaries.common.items.components.BlackboardData;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModComponents;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

import static net.mehvahdjukaar.supplementaries.common.block.blocks.BlackboardBlock.colorToByte;
import net.minecraft.core.component.DataComponentGetter;
import com.mojang.serialization.Codec;
import java.util.stream.LongStream;

public class BlackboardBlockTile extends BlockEntity implements
        IOneUserInteractable, IScreenProvider, IWaxable, IGlowable, IExtraModelDataProvider {

    public static final ModelDataKey<BlackboardData> BLACKBOARD_KEY = ModBlockProperties.BLACKBOARD;

    @Nullable
    private UUID playerWhoMayEdit = null;

    private BlackboardData data = BlackboardData.EMPTY;

    public BlackboardBlockTile(BlockPos pos, BlockState state) {
        super(ModRegistry.BLACKBOARD_TILE.get(), pos, state);
        this.clearPixels();
    }

    @Override
    public void addExtraModelData(ExtraModelData.Builder builder) {
        builder.with(BLACKBOARD_KEY, data);
    }

    //I need this for when it's changed manually
    @Override
    public void setChanged() {
        if (this.level == null || this.level.isClientSide()) return;
        this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        super.setChanged();
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        boolean hasData = input.read("values", Codec.PASSTHROUGH).isPresent();
        if (hasData) {
            input.read(BlackboardData.MAP_CODEC).ifPresent(d -> this.data = d);
        } else {
            long[] packed = input.read("Pixels", Codec.LONG_STREAM).map(LongStream::toArray).orElse(null); //old logic
            boolean waxed = input.getBooleanOr("Waxed", false);
            if (packed != null || waxed) {
                byte[][] pixels = packed == null ? new byte[16][16] : BlackboardData.unpackPixels(packed);
                this.data = new BlackboardData(pixels, false, waxed);
            }
        }
        this.requestModelReload();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (!this.data.equals(BlackboardData.EMPTY)) {
            output.store(BlackboardData.MAP_CODEC, this.data);
        }
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (!this.isEmpty()) {
            components.set(ModComponents.BLACKBOARD.get(), data);
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter componentInput) {
        super.applyImplicitComponents(componentInput);
        var data = componentInput.get(ModComponents.BLACKBOARD.get());
        if (data != null) {
            this.data = data;
        } else {
            this.clearPixels();
        }
        requestModelReload();
    }

    @Override
    public void removeComponentsFromTag(ValueOutput output) {
        super.removeComponentsFromTag(output);
        //same as in the components itself
        output.discard("values");
        output.discard("glow");
        output.discard("waxed");
    }

    public void clearPixels() {
        this.data = this.data.makeCleared();
    }

    public boolean isEmpty() {
        return data.isEmpty();
    }

    public void setPixel(int x, int y, byte b) {
        this.data = this.data.withPixel(x, y, b);
    }

    public byte getPixel(int xx, int yy) {
        return this.data.getPixel(xx, yy);
    }

    public void setPixels(byte[][] pixels) {
        this.data = this.data.withPixels(pixels);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var c = this.saveWithoutMetadata(registries);
        if (c.isEmpty()) {
            //Dumb otherwise forge won't even load the packet...
            c.putBoolean("Empty", true);
        }
        return c;
    }

    public Direction getDirection() {
        return this.getBlockState().getValue(NoticeBoardBlock.FACING);
    }

    @Override
    public void openScreen(Level level, Player player, Direction direction, Vec3 pos) {
        BlackBoardScreen.open(this);
    }

    @Override
    public boolean isWaxed() {
        return this.data.isWaxed();
    }

    @Override
    public void setWaxed(boolean b) {
        this.data = this.data.withWaxed(b);
    }

    @Override
    public boolean isGlowing() {
        return this.data.isGlow();
    }

    @Override
    public void setGlowing(boolean b) {
        this.data = this.data.withGlow(b);
    }

    @Override
    public UUID getCurrentUser() {
        return playerWhoMayEdit;
    }

    @Override
    public void setCurrentUser(UUID playerWhoMayEdit) {
        this.playerWhoMayEdit = playerWhoMayEdit;
    }

    public boolean tryAcceptingClientPixels(ServerPlayer player, byte[][] pixels) {
        if (!this.canBeUsedBy(worldPosition, player) || this.isWaxed() || !this.isCloseEnoughToUse(player, worldPosition)) {
            Supplementaries.LOGGER.warn("Player {} just tried to change non-editable blackboard block",
                    player.getName().getString());
            return false;
        }
        //validate pixels first
        if (pixels.length != 16) return false;
        for (byte[] row : pixels) {
            if (row.length != 16) return false;
            for (byte b : row) {
                if (b < 0 || b > 15) return false;
            }
        }
        //check if all pixels are non colored
        if (!CommonConfigs.Building.BLACKBOARD_COLOR.get()) {
            byte black = colorToByte(DyeColor.BLACK);
            byte white = colorToByte(DyeColor.WHITE);
            for (byte[] pixel : pixels) {
                for (byte b : pixel) {
                    if (b != black && b != white) {
                        Supplementaries.LOGGER.warn("Player {} just tried to change blackboard block with colored pixels",
                                player.getName().getString());
                        return false;
                    }
                }
            }
        }
        if (!data.hasSamePixels(pixels)) {
            level.playSound(null, this.worldPosition, ModSounds.BLACKBOARD_DRAW_COMPLETE.get(),
                    SoundSource.BLOCKS, 1, 1);

            this.setCurrentUser(null);
            this.setPixels(pixels);
            return true;
        }
        return false;

    }

}
