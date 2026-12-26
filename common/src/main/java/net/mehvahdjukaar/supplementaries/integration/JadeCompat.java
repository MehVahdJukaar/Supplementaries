package net.mehvahdjukaar.supplementaries.integration;

import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.block.blocks.TrappedPresentBlock;
import net.mehvahdjukaar.supplementaries.common.block.tiles.AbstractPresentBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.SafeBlockTile;
import net.mehvahdjukaar.supplementaries.common.entities.HatStandEntity;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import snownee.jade.addon.universal.ItemStorageProvider;
import snownee.jade.api.*;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.IDisplayHelper;
import snownee.jade.api.ui.JadeUI;
import snownee.jade.api.view.*;

import java.util.List;

@WailaPlugin
public class JadeCompat implements IWailaPlugin {

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerItemStorage(new HideItemsProvider<>(Supplementaries.res("present")), AbstractPresentBlockTile.class);
        registration.registerItemStorage(new HideItemsProvider<>(Supplementaries.res("safe")), SafeBlockTile.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerItemStorageClient(new HideItemsProvider<>(Supplementaries.res("present")));
        registration.registerItemStorageClient(new HideItemsProvider<>(Supplementaries.res("safe")));
        registration.registerEntityComponent(new HatStandProvider(Supplementaries.res("hat_stand")), HatStandEntity.class);
        registration.addRayTraceCallback((hit, accessor, original) -> {
            if (accessor instanceof BlockAccessor ba && ba.getBlock() instanceof TrappedPresentBlock b) {
                BlockState disguise = b.getDisguisedState(ba.getBlockState());
                if (disguise != ba.getBlockState()) {
                    //icon is picked from the tile so state alone isnt enough
                    return registration.blockAccessor().from(ba).blockState(disguise)
                            .serversideRep(disguise.getBlock().asItem().getDefaultInstance()).build();
                }
            }
            return accessor;
        });
    }

    public record HideItemsProvider<T extends BaseContainerBlockEntity>(Identifier id) implements
            IServerExtensionProvider<ItemStack>, IClientExtensionProvider<ItemStack, ItemView> {

        @Override
        public Identifier getUid() {
            return id;
        }

        @Override
        public @Nullable List<ViewGroup<ItemStack>> getGroups(Accessor<?> accessor) {
            var te = accessor.getTarget();
            Player player = accessor.getPlayer();
            if ((te instanceof SafeBlockTile safe && safe.canOpen(player)) ||
                    (te instanceof AbstractPresentBlockTile present && present.canSeeContents(player))) {
                return ItemStorageProvider.Extension.INSTANCE.getGroups(accessor);
            }
            return List.of();
        }

        @Override
        public List<ClientViewGroup<ItemView>> getClientGroups(Accessor<?> accessor, List<ViewGroup<ItemStack>> groups) {
            return ClientViewGroup.map(groups, ItemView::new, null);
        }


    }

    public record HatStandProvider(Identifier id) implements IEntityComponentProvider {

        @Override
        public Identifier getUid() {
            return id;
        }

        @Override
        public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
            HatStandEntity entity = (HatStandEntity) accessor.getEntity();

            ItemStack stack = entity.getItemBySlot(EquipmentSlot.HEAD);
            if (!stack.isEmpty()) {
                tooltip.add(JadeUI.smallItem(stack));
                tooltip.append(IDisplayHelper.get().stripColor(stack.getHoverName()));
            }

        }

    }

}
