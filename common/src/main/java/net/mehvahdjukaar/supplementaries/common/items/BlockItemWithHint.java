package net.mehvahdjukaar.supplementaries.common.items;

import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class BlockItemWithHint extends BlockItem {

    private final Supplier<Component> hint;


    public BlockItemWithHint(Block block, Properties properties, String hintKey) {
        this(block, properties, () -> Component.translatable(hintKey)
                .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
    }

    public BlockItemWithHint(Block block, Properties properties, Component hint) {
        this(block, properties, () -> hint);
    }

    public BlockItemWithHint(Block block, Properties properties, Supplier<@Nullable Component> hint) {
        super(block, properties);

        this.hint = hint;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        if (!MiscUtils.showsHints(tooltipFlag)) return;
        Component c = this.hint.get();
        if (c != null) tooltipComponents.accept(c);
    }
}
