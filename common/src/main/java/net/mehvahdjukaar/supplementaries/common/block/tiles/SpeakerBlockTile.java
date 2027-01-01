package net.mehvahdjukaar.supplementaries.common.block.tiles;

import net.minecraft.network.chat.FontDescription;
import net.mehvahdjukaar.moonlight.api.block.IOneUserInteractable;
import net.mehvahdjukaar.moonlight.api.client.IScreenProvider;
import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.client.screens.SpeakerBlockScreen;
import net.mehvahdjukaar.supplementaries.common.block.blocks.SpeakerBlock;
import net.mehvahdjukaar.supplementaries.common.network.ClientBoundPlaySpeakerMessagePacket;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.FilteredText;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.chat.ComponentSerialization;

public class SpeakerBlockTile extends BlockEntity implements Nameable, IOneUserInteractable, IScreenProvider {
    public Object ccHack = null;
    private Component message = Component.empty();
    private Component filteredMessage = Component.empty();
    private Mode mode = Mode.CHAT;
    //distance in blocks
    private double volume = CommonConfigs.Redstone.SPEAKER_RANGE.get();
    private Component customName;
    @Nullable
    private UUID playerWhoMayEdit = null;

    public SpeakerBlockTile(BlockPos pos, BlockState state) {
        super(ModRegistry.SPEAKER_BLOCK_TILE.get(), pos, state);
    }

    @Override
    public Component getName() {
        return this.customName != null ? this.customName : this.getDefaultName();
    }

    @Override
    public Component getCustomName() {
        return this.customName;
    }

    public void setCustomName(Component name) {
        this.customName = name;
    }

    public Component getDefaultName() {
        return this.getBlockState().getBlock().getName();
    }

    public double getVolume() {
        return volume;
    }

    public void setVolume(double volume) {
        this.volume = Math.clamp(volume, 0, CommonConfigs.Redstone.SPEAKER_RANGE.get());
    }

    public Mode getMode() {
        return mode;
    }

    public void setMode(Mode mode) {
        if (mode == Mode.NARRATOR && !CommonConfigs.Redstone.SPEAKER_NARRATOR.get()) mode = Mode.CHAT;
        this.mode = mode;
    }

    public Component getMessage(boolean filtered) {
        return filtered ? filteredMessage : message;
    }

    public void setMessage(Component message) {
        this.setMessage(message, message);
    }

    public void setMessage(Component message, Component filteredMessage) {
        int maxLength = CommonConfigs.Redstone.SPEAKER_BLOCK_MAX_TEXT.get();
        this.message = MiscUtils.truncateComponent(message, maxLength);
        this.filteredMessage = MiscUtils.truncateComponent(filteredMessage, maxLength);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.customName = parseCustomNameSafe(input, "CustomName");
        this.message =  input.read("Message", ComponentSerialization.CODEC).orElse(Component.empty());
        this.filteredMessage = input.read("FilteredMessage", ComponentSerialization.CODEC).orElse(this.message);
        var m = Mode.values()[input.getIntOr("Mode", 0)];
        if (m == Mode.NARRATOR && !CommonConfigs.Redstone.SPEAKER_NARRATOR.get()) m = Mode.CHAT;
        this.mode = m;
        this.volume = input.getDoubleOr("Volume", 0);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.storeNullable("CustomName", ComponentSerialization.CODEC, this.customName);
        output.store("Message", ComponentSerialization.CODEC, this.message);
        if (this.message != this.filteredMessage) {
            output.store("FilteredMessage", ComponentSerialization.CODEC, this.filteredMessage);
        }
        output.putInt("Mode", this.mode.ordinal());
        output.putDouble("Volume", this.volume);
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter componentInput) {
        super.applyImplicitComponents(componentInput);
        var name = componentInput.get(DataComponents.CUSTOM_NAME);
        if (name != null) {
            this.customName = name;
        }
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
    }

    public void sendMessage() {
        BlockState state = this.getBlockState();

        if (level instanceof ServerLevel server && !this.message.getString().isEmpty()) {
            // particle
            BlockPos pos = this.getBlockPos();
            level.blockEvent(pos, this.getBlockState().getBlock(), SpeakerBlock.SPEAK_EVENT, 0);

            Style style = !state.getValue(SpeakerBlock.ANTIQUE) ? Style.EMPTY.applyFormats(ChatFormatting.ITALIC) :
                    Style.EMPTY.withFont(new FontDescription.Resource(ModTextures.ANTIQUABLE_FONT)).applyFormats(ChatFormatting.ITALIC);

            String name = this.getName().getString();
            String s = "";
            if (name.isEmpty()) {
                s = "Speaker Block: ";
            } else if (!name.equals("\"\"") && !name.equals("\"")) s += name + ": ";
            Component component = Component.literal(s + this.message.getString()).withStyle(style);
            Component filtered = Component.literal(s + this.filteredMessage.getString()).withStyle(style);

            NetworkHelper.sendToAllClientPlayersInRange(server, pos,
                    this.volume, new ClientBoundPlaySpeakerMessagePacket(component, filtered, this.mode));

        }
    }

    //needed since we access tile directly on client when opening gui
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }

    public boolean tryAcceptingClientText(ServerPlayer player, FilteredText filteredText, Mode mode, double volume) {
        boolean tooLong = filteredText.raw().length() > CommonConfigs.Redstone.SPEAKER_BLOCK_MAX_TEXT.get();
        if (!tooLong && this.canBeUsedBy(worldPosition, player) && this.isCloseEnoughToUse(player, worldPosition)) {
            this.setVolume(volume);
            this.setMode(mode);
            this.acceptClientMessages(player, filteredText);
            this.setCurrentUser(null);
            return true;
        } else {
            Supplementaries.LOGGER.warn("Player {} just tried to change non-editable speaker block",
                    player.getName().getString());
        }
        return false;
    }

    //takes text filtering into account
    private void acceptClientMessages(Player player, FilteredText filteredText) {
        Style style = this.getMessage(player.isTextFilteringEnabled()).getStyle();
        if (player.isTextFilteringEnabled()) {
            this.setMessage(Component.literal(filteredText.filteredOrEmpty()).setStyle(style));
        } else {
            this.setMessage(Component.literal(filteredText.raw()).setStyle(style), Component.literal(filteredText.filteredOrEmpty()).setStyle(style));
        }
    }

    @Override
    public UUID getCurrentUser() {
        return playerWhoMayEdit;
    }

    @Override
    public void setCurrentUser(UUID playerWhoMayEdit) {
        this.playerWhoMayEdit = playerWhoMayEdit;
    }

    @Override
    public void openScreen(Level level, Player player, Direction direction, Vec3 pos) {
        SpeakerBlockScreen.open(this);
    }

    public enum Mode {
        CHAT,
        STATUS_MESSAGE,
        TITLE,
        NARRATOR
    }

}