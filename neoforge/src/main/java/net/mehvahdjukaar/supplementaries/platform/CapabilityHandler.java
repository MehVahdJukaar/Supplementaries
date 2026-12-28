package net.mehvahdjukaar.supplementaries.platform;

import com.mojang.serialization.Codec;
import net.mehvahdjukaar.moonlight.api.block.IWashable;
import net.mehvahdjukaar.moonlight.api.platform.platform.ForgeHelperImpl;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.api.ICatchableMob;
import net.mehvahdjukaar.supplementaries.common.block.IAntiquable;
import net.mehvahdjukaar.supplementaries.common.block.tiles.SackBlockTile;
import net.mehvahdjukaar.supplementaries.common.items.SackItem;
import net.mehvahdjukaar.supplementaries.common.items.SelectableContainerItem;
import net.mehvahdjukaar.supplementaries.common.items.components.SelectableContainerContent;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.mehvahdjukaar.supplementaries.reg.ModEntities;
import net.mehvahdjukaar.supplementaries.reg.ModFluids;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.platform.FluidHandlerItemCap;
import net.minecraft.network.codec.ByteBufCodecs;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.capabilities.*;
import net.neoforged.neoforge.transfer.ItemAccessResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.BucketResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemAccessItemHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public class CapabilityHandler {


    public static final BlockCapability<IAntiquable, Void> ANTIQUE_TEXT_CAP = BlockCapability
            .createVoid(Supplementaries.res("antique_ink"), IAntiquable.class);
    public static final BlockCapability<IWashable, @Nullable Direction> WASHABLE_CAP = BlockCapability
            .create(Supplementaries.res("washable"), IWashable.class, Direction.class);
    public static final EntityCapability<ICatchableMob, Void> CATCHABLE_MOB = EntityCapability
            .createVoid(Supplementaries.res("antique_ink"), ICatchableMob.class);
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister
            .create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, Supplementaries.MOD_ID);
    /*
    public static final Capability<ICatchableMob> CATCHABLE_MOB_CAP = CapabilityManager.get(new CapabilityToken<>() {
    });
    public static final Capability<IAntiquable> ANTIQUE_TEXT_CAP = CapabilityManager.get(new CapabilityToken<>() {
    });
    public static final Capability<IWashable> SOAP_WASHABLE_CAPABILITY = CapabilityManager.get(new CapabilityToken<>() {
    });
    public static final Capability<QuiverItemImpl.Cap> QUIVER_ITEM_HANDLER = CapabilityManager.get(new CapabilityToken<>() {
    });
    public static final Capability<LunchBoxItemImpl.Cap> LUNCH_BOX_ITEM_HANDLER = CapabilityManager.get(new CapabilityToken<>() {
    });
    public static final Capability<IQuiverEntity> QUIVER_PLAYER = CapabilityManager.get(new CapabilityToken<>() {
    });*/
    private static final Supplier<AttachmentType<AntiquableAttachment>> ANTIQUABLE_ATTACHMENT = ATTACHMENT_TYPES.register(
            "antique_ink", () -> AttachmentType.builder(() -> new AntiquableAttachment(false))
                    .serialize(AntiquableAttachment.CODEC.fieldOf("antique_ink"))
                    .sync(AntiquableAttachment.STREAM_CODEC)
                    .build());
    private static final Map<Class<?>, BaseCapability<?, ?>> TOKENS = Map.of(
            IAntiquable.class, ANTIQUE_TEXT_CAP,
            ICatchableMob.class, CATCHABLE_MOB,
            IWashable.class, WASHABLE_CAP
    );

    public static void init(IEventBus bus) {
        ATTACHMENT_TYPES.register(bus);
            bus.addListener(CapabilityHandler::register);
    }

    public static <T> BaseCapability<?, ?> getToken(Class<T> capClass) {
        return TOKENS.get(capClass);
    }

    public static void register(RegisterCapabilitiesEvent event) {

        Block[] signBlocks = BuiltInRegistries.BLOCK.stream()
                .filter(SignBlock.class::isInstance)
                .toArray(Block[]::new);
        if (signBlocks.length > 0) {
            event.registerBlock(ANTIQUE_TEXT_CAP, (level, pos, state, be, ctx) -> {
                if (be instanceof SignBlockEntity sign) {
                    return AntiquableAttachment.get(sign, ctx);
                }
                return null;
            }, signBlocks);
        }

        event.registerEntity(Capabilities.Item.ENTITY, ModEntities.DISPENSER_MINECART.get(),
                (entity, ctx) -> VanillaContainerWrapper.of(entity));
        event.registerEntity(Capabilities.Item.ENTITY_AUTOMATION, ModEntities.DISPENSER_MINECART.get(),
                (entity, ctx) -> VanillaContainerWrapper.of(entity));

        var nonSided = List.of(
                ModRegistry.PRESENT_TILE.get(),
                ModRegistry.TRAPPED_PRESENT_TILE.get(),
                ModRegistry.SAFE_TILE.get(),
                ModRegistry.SACK_TILE.get(),
                ModRegistry.CANNON_TILE.get(),
                ModRegistry.LUNCH_BASKET_TILE.get()
        );
        for (var type : nonSided) {
            event.registerBlockEntity(Capabilities.Item.BLOCK, type,
                    (container, side) ->
                            ForgeHelperImpl.makeDefaultInvHandler((Container) container, side));
            //use this its more correct. otherwise can take item through face won't be called
        }

        event.registerItem(Capabilities.Fluid.ITEM, (stack, access) ->
                new BucketResourceHandler(access), ModFluids.LUMISENE_BUCKET.get());

        event.registerItem(Capabilities.Fluid.ITEM, (stack, access) ->
                        new FluidHandlerItemCap(access, 250, Items.GLASS_BOTTLE, ModFluids.LUMISENE_BOTTLE.get(),
                                ModFluids.LUMISENE_FLUID.get()),
                ModFluids.LUMISENE_BOTTLE.get());

        //if compat handler computer craft add cap to speaker block

        event.registerItem(Capabilities.Item.ITEM, (stack, access) -> {
            if (stack.getItem() instanceof SelectableContainerItem<?, ?> se) {
                return new SelectableContainerItemHandler<>(access, se);
            }
            return null;
        }, ModRegistry.LUNCH_BASKET_ITEM.get(), ModRegistry.QUIVER_ITEM.get());

        Item[] sacks = BuiltInRegistries.ITEM.stream()
                .filter(SackItem.class::isInstance)
                .toArray(Item[]::new);
        event.registerItem(Capabilities.Item.ITEM, (stack, access) ->
                new ItemAccessItemHandler(access, DataComponents.CONTAINER, SackBlockTile.getUnlockedSlots()) {
                    @Override
                    public boolean isValid(int index, ItemResource resource) {
                        return super.isValid(index, resource) && MiscUtils.isAllowedInShulker(resource.toStack(), null);
                    }
                }, sacks);
    }

    private static final class SelectableContainerItemHandler<C extends SelectableContainerContent<M>, M extends SelectableContainerContent.Mut<C>>
            extends ItemAccessResourceHandler<ItemResource> {
        private final Item validItem;
        private final DataComponentType<C> componentType;

        private SelectableContainerItemHandler(ItemAccess access, SelectableContainerItem<C, M> item) {
            super(access, sizeOf(access, item.getComponentType()));

            this.validItem = item;
            this.componentType = item.getComponentType();
        }

        private static int sizeOf(ItemAccess access, DataComponentType<?> type) {
            return access.getResource().get(type) instanceof SelectableContainerContent<?> c ? c.getSize() : 0;
        }

        private ItemStack getStack(ItemResource accessResource, int index) {
            if (!accessResource.is(validItem)) {
                return ItemStack.EMPTY;
            }
            C c = accessResource.get(componentType);
            if (c != null && index < c.getSize()) {
                return c.getStackInSlot(index);
            }
            return ItemStack.EMPTY;
        }

        @Override
        protected ItemResource getResourceFrom(ItemResource accessResource, int index) {
            return ItemResource.of(getStack(accessResource, index));
        }

        @Override
        protected int getAmountFrom(ItemResource accessResource, int index) {
            //    return accessResource.get(componentType) instanceof SelectableContainerContent<?> c ? c.getStackInSlot(index).getCount() : 0;
            return getStack(accessResource, index).getCount();
        }

        @Override
        protected @Nullable ItemResource update(ItemResource accessResource, int index, ItemResource newResource, int newAmount) {
            C c = accessResource.get(componentType);
            if (c == null) return ItemResource.EMPTY;
            M mutable = c.toMutable();
            mutable.setStackInSlot(index, newAmount == 0 ? ItemStack.EMPTY : newResource.toStack(newAmount));
            return accessResource.with(componentType, mutable.toImmutable());
        }

        @Override
        public boolean isValid(int index, ItemResource resource) {
            C c = itemAccess.getResource().get(componentType);
            return c != null && itemAccess.getResource().is(validItem) && c.toMutable().isItemValid(index, resource.toStack());
        }

        @Override
        protected int getCapacity(int index, ItemResource resource) {
            C c = itemAccess.getResource().get(componentType);
            if (c == null) return 0;
            int limit = c.toMutable().getSlotLimit(index);
            return resource.isEmpty() ? limit : Math.min(limit, resource.getMaxStackSize());
        }
    }

    public static final class AntiquableAttachment implements IAntiquable {
        public static final Codec<AntiquableAttachment> CODEC = Codec.BOOL.xmap(AntiquableAttachment::new, a -> a.on);
        //public static final StreamCodec<ByteBuf, AntiquableAttachment> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, a -> a.on, AntiquableAttachment::new);
        public static final StreamCodec<ByteBuf, AntiquableAttachment> STREAM_CODEC = ByteBufCodecs.BOOL.map(AntiquableAttachment::new, a -> a.on);
        private boolean on;

        public AntiquableAttachment(boolean on) {
            this.on = on;
        }

        private static AntiquableAttachment get(BlockEntity signBlockEntity, Void direction) {
            return signBlockEntity.getData(ANTIQUABLE_ATTACHMENT);
        }

        @Override
        public boolean supplementaries$isAntique() {
            return on;
        }

        @Override
        public void supplementaries$setAntique(boolean hasInk) {
            this.on = hasInk;
        }
    }
}
