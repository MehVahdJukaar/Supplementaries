package net.mehvahdjukaar.supplementaries.common.items;

import net.mehvahdjukaar.supplementaries.common.misc.map_data.DepthDataHandler;
import net.mehvahdjukaar.supplementaries.common.utils.VibeChecker;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.EmptyMapItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class EmptySliceMapItem extends EmptyMapItem {

    public EmptySliceMapItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand usedHand) {
        VibeChecker.assertSameLevel(level, player);

        ItemStack itemStack = player.getItemInHand(usedHand);
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        } else {
            if (!player.getAbilities().instabuild) {
                itemStack.shrink(1);
            }

            player.awardStat(Stats.ITEM_USED.get(this));
            player.level().playSound(null, player, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, player.getSoundSource(), 1.0F, 1.0F);

            int slice = (int) player.getY() + 1;
            ItemStack itemStack2 = DepthDataHandler.createSliceMap(level, player.getBlockX(), player.getBlockZ(), (byte) 0,
                    true, false, slice);
            if (itemStack.isEmpty()) {
                return InteractionResult.SUCCESS.heldItemTransformedTo(itemStack2);
            } else {
                if (!player.getInventory().add(itemStack2.copy())) {
                    player.drop(itemStack2, false);
                }

                return InteractionResult.CONSUME;
            }
        }
    }


}
