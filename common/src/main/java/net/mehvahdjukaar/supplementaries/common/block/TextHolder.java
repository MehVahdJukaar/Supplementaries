package net.mehvahdjukaar.supplementaries.common.block;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import net.mehvahdjukaar.candlelight.api.ClientOnly;
import net.mehvahdjukaar.moonlight.api.client.util.TextUtil;
import net.mehvahdjukaar.moonlight.api.platform.ForgeHelper;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.util.Util;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.*;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.FilteredText;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.Arrays;
import java.util.List;
import java.util.function.BooleanSupplier;

import static net.minecraft.world.level.block.entity.SignBlockEntity.createCommandSourceStack;

//TODO: move to ML
public class TextHolder implements IAntiquable {

    private static final Int2ObjectArrayMap<Codec<Component[]>> CODEC_CACHE = new Int2ObjectArrayMap<>();
    private final int lines;
    private final int maxWidth;
    private final Style baseStyle;
    //text
    private final Component[] messages;
    private final Component[] filteredMessages;
    //text that gets rendered
    private final FormattedCharSequence[] renderMessages;
    private boolean renderMessagedFiltered;
    private DyeColor color = DyeColor.BLACK;
    private boolean hasGlowingText = false;
    private boolean hasAntiqueInk = false;

    public TextHolder(int size, int maxWidth) {
        this(size, maxWidth, Style.EMPTY);
    }

    public TextHolder(int size, int maxWidth, Style baseStyle) {
        this.lines = size;
        this.maxWidth = maxWidth;
        this.baseStyle = baseStyle;
        this.renderMessages = new FormattedCharSequence[size];
        this.messages = new Component[size];
        this.filteredMessages = new Component[size];
        Arrays.fill(this.messages, CommonComponents.EMPTY);
        Arrays.fill(this.filteredMessages, CommonComponents.EMPTY);
    }

    private static Codec<Component[]> compCodec(int size) {
        return CODEC_CACHE.computeIfAbsent(size, s -> ComponentSerialization.CODEC.listOf()
                .comapFlatMap((list) -> Util.fixedSize(list, s)
                                .map(l -> l.toArray(Component[]::new)),
                        components -> Arrays.stream(components).toList()));
    }

    public int getMaxLineCharacters() {
        return (int) (getMaxLineVisualWidth() / 6f);
    }

    public int getMaxLineVisualWidth() {
        return maxWidth;
    }

    //removing command source crap
    public void load(ValueInput input, @Nullable Level level, BlockPos pos) {
        var child = input.child("TextHolder");
        if (child.isPresent()) {

            ValueInput com = child.get();
            this.color = DyeColor.byName(com.getStringOr("color", ""), DyeColor.BLACK);
            this.hasGlowingText = com.getBooleanOr("has_glowing_text", false);
            this.hasAntiqueInk = com.getBooleanOr("has_antique_ink", false);
            if (lines != 0) {
                try {
                    var message = com.read("message", compCodec(lines));
                    if (message.isPresent()) {
                        var v = updateForEntity(message.get(), level, pos);
                        System.arraycopy(v, 0, messages, 0, v.length);
                    }
                    var filtered = com.read("filtered_message", compCodec(lines));
                    if (filtered.isPresent()) {
                        var v = updateForEntity(filtered.get(), level, pos);
                        System.arraycopy(v, 0, filteredMessages, 0, v.length);
                    } else {
                        System.arraycopy(messages, 0, filteredMessages, 0, messages.length);
                    }
                    for (int j = 0; j < renderMessages.length; j++) {
                        this.renderMessages[j] = null;
                    }
                } catch (Exception e) {
                    Supplementaries.LOGGER.error("Failed to load textholder data for block at {}", pos, e);
                }
            }
        }
    }

    private Component[] updateForEntity(Component[] decoded, @Nullable Level level, BlockPos pos) {
        return Arrays.stream(decoded).map(c -> {
            if (level instanceof ServerLevel sl) {
                try {
                    return ComponentUtils.resolve(
                            ResolutionContext.create(createCommandSourceStack(null, sl, pos)), c);
                } catch (CommandSyntaxException ignored) {
                }
            }
            return c;
        }).toArray(Component[]::new);
    }


    public void save(ValueOutput output) {
        ValueOutput com = output.child("TextHolder");
        com.putString("color", this.color.getName());
        com.putBoolean("has_glowing_text", this.hasGlowingText);
        com.putBoolean("has_antique_ink", this.hasAntiqueInk);
        if (lines != 0) {
            com.store("message", compCodec(lines), messages);
            if (hasFilteredMessage()) {
                com.store("filtered_message", compCodec(lines), filteredMessages);
            }
        }
    }

    private boolean hasFilteredMessage() {
        for (int i = 0; i < filteredMessages.length; ++i) {
            Component component = this.filteredMessages[i];
            if (!component.equals(this.messages[i])) {
                return true;
            }
        }
        return false;
    }

    public int size() {
        return lines;
    }

    public Component getMessage(int line, boolean filtered) {
        if (line >= lines) {
            throw new IndexOutOfBoundsException("Tried to access lie " + line + " of Text Holder of size " + lines);
        }
        return this.getMessages(filtered)[line];
    }

    public Component[] getMessages(boolean filtered) {
        return filtered ? this.filteredMessages : this.messages;
    }

    public void setMessage(int i, Component component) {
        this.setMessage(i, component, component);
    }

    public void setMessage(int i, Component message, Component filtered) {
        if (this.hasAntiqueInk) {
            MutableComponent t = message.copy();
            message = t.setStyle(message.getStyle().withFont(new FontDescription.Resource(ModTextures.ANTIQUABLE_FONT)));
            t = filtered.copy();
            filtered = t.setStyle(filtered.getStyle().withFont(new FontDescription.Resource(ModTextures.ANTIQUABLE_FONT)));
        }
        messages[i] = message;
        filteredMessages[i] = filtered;
        this.renderMessages[i] = null;
    }

    public DyeColor getColor() {
        return color;
    }

    public boolean setColor(DyeColor newColor) {
        if (newColor != this.color) {
            this.color = newColor;
            return true;
        }
        return false;
    }

    public boolean hasGlowingText() {
        return hasGlowingText;
    }

    public void setHasGlowingText(boolean glowing) {
        this.hasGlowingText = glowing;
    }


    public InteractionResult playerInteract(Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        Item item = stack.getItem();
        boolean success = false;
        boolean commandSuccess = this.executeClickCommandsIfPresent(player, level, pos);


        if (item == Items.INK_SAC) {
            if (this.hasGlowingText || this.hasAntiqueInk) {
                level.playSound(null, pos, SoundEvents.INK_SAC_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
                this.supplementaries$setAntique(false);
                this.hasGlowingText = false;
                success = true;
            }
        } else if (item == ModRegistry.ANTIQUE_INK.get()) {
            if (!this.hasAntiqueInk) {
                level.playSound(null, pos, SoundEvents.GLOW_INK_SAC_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
                this.supplementaries$setAntique(true);
                success = true;
            }
        } else if (item == Items.GLOW_INK_SAC) {
            if (!this.hasGlowingText) {
                level.playSound(null, pos, SoundEvents.GLOW_INK_SAC_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
                this.hasGlowingText = true;
                success = true;
            }
        } else {
            DyeColor dyeColor = ForgeHelper.getColor(stack);
            if (dyeColor != null) {
                if (this.setColor(dyeColor)) {
                    level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
                    success = true;
                }
            }
        }
        if (success) {
            stack.consume(1, player);
            if (player instanceof ServerPlayer serverPlayer) {
                CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, stack);
                player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
            }
            return InteractionResult.SUCCESS;
        }
        if (commandSuccess) return  InteractionResult.SUCCESS;

        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    //Todo chang and flatten when editing
    public boolean hasEditableText(boolean filtering) {
        return Arrays.stream(this.getMessages(filtering))
                .allMatch((component) -> component.equals(CommonComponents.EMPTY) || component.getContents() instanceof PlainTextContents);
    }

    public boolean executeClickCommandsIfPresent(Player player, Level level, BlockPos pos) {
        boolean success = false;
        Component[] messages = this.getMessages(player.isTextFilteringEnabled());
        for (Component component : messages) {
            Style style = component.getStyle();
            if(style.getClickEvent() instanceof ClickEvent.RunCommand command) {
                level.getServer().getCommands().performPrefixedCommand(
                        createCommandSourceStack(player, (ServerLevel) level, pos), command.command());
                success = true;
            }
        }
        return success;
    }

    @Override
    public boolean supplementaries$isAntique() {
        return this.hasAntiqueInk;
    }

    @Override
    public void supplementaries$setAntique(boolean hasInk) {
        this.hasAntiqueInk = hasInk;
        for (int i = 0; i < this.messages.length; i++) {
            this.setMessage(i, this.messages[i], this.filteredMessages[i]);
        }
    }

    public void clearEffects() {
        this.setColor(DyeColor.BLACK);
        this.supplementaries$setAntique(false);
        this.setHasGlowingText(false);
    }

    public boolean isEmpty(@Nullable Player player) {
        boolean b = player == null || player.isTextFilteringEnabled();
        return Arrays.stream(this.getMessages(b)).allMatch((component) ->
                component.getString().isEmpty());
    }

    public void clear() {
        Arrays.fill(this.filteredMessages, CommonComponents.EMPTY);
        Arrays.fill(this.messages, CommonComponents.EMPTY);
        this.clearEffects();
    }

    //client stuff

    @ClientOnly
    @Nullable
    public FormattedCharSequence getRenderMessages(int line, Font font) {
        if (line >= lines) {
            throw new IndexOutOfBoundsException("Tried to access lie " + line + " of Text Holder of size " + lines);
        }
        boolean filtered = Minecraft.getInstance().isTextFilteringEnabled();
        if ((this.renderMessages[line] == null) || this.renderMessagedFiltered != filtered) {
            Component message = this.getMessage(line, filtered);
            Style style = message.getStyle().applyTo(this.getRenderStyle());
            //wide lines get shrunk when drawn this only cuts absurd ones
            List<FormattedCharSequence> list = font.split(message.copy().setStyle(style), this.getMaxLineVisualWidth() * 2);
            this.renderMessages[line] = list.isEmpty() ? FormattedCharSequence.EMPTY : list.getFirst();
        }
        return this.renderMessages[line];
    }

    private Style getRenderStyle() {
        return this.hasAntiqueInk ? Style.EMPTY.withFont(new FontDescription.Resource(ModTextures.ANTIQUABLE_FONT)) : this.baseStyle;
    }

    @ClientOnly
    public boolean canFitInLine(String text, Font font) {
        return font.width(Component.literal(text).setStyle(this.getRenderStyle())) <= this.getMaxLineVisualWidth();
    }

    @ClientOnly
    public TextUtil.RenderProperties computeRenderProperties(int combinedLight, Vector3f normal, BooleanSupplier shouldShowGlow) {
        return TextUtil.renderProperties(this.getColor(), this.hasGlowingText(),
                ClientConfigs.getSignColorMult(),
                combinedLight,
                this.supplementaries$isAntique() ? Style.EMPTY.withFont(new FontDescription.Resource(ModTextures.ANTIQUABLE_FONT)) : Style.EMPTY,
                normal, shouldShowGlow);
    }

    @ClientOnly
    public TextUtil.RenderProperties getGUIRenderTextProperties() {
        return computeRenderProperties(LightCoordsUtil.FULL_BRIGHT, Direction.UP.step(), () -> true);
    }


    //takes text filtering into account
    public void acceptClientMessages(Player player, List<FilteredText> list) {
        for (int i = 0; i < list.size(); ++i) {
            FilteredText filteredText = list.get(i);
            Style style = this.getMessage(i, player.isTextFilteringEnabled()).getStyle();
            if (player.isTextFilteringEnabled()) {
                this.setMessage(i, Component.literal(filteredText.filteredOrEmpty()).setStyle(style));
            } else {
                this.setMessage(i, Component.literal(filteredText.raw()).setStyle(style), Component.literal(filteredText.filteredOrEmpty()).setStyle(style));
            }
        }
    }
}