package net.mehvahdjukaar.supplementaries.common.block.tiles;

import net.mehvahdjukaar.moonlight.api.block.ItemDisplayTile;
import net.mehvahdjukaar.moonlight.api.client.model.ExtraModelData;
import net.mehvahdjukaar.moonlight.api.client.model.IExtraModelDataProvider;
import net.mehvahdjukaar.moonlight.api.client.model.ModelDataKey;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.blocks.BookPileBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.BookPileHorizontalBlock;
import net.mehvahdjukaar.supplementaries.common.block.placeable_book.BookModelVisuals;
import net.mehvahdjukaar.supplementaries.common.block.placeable_book.BookType;
import net.mehvahdjukaar.supplementaries.common.block.placeable_book.PlaceableBookManager;
import net.mehvahdjukaar.supplementaries.common.block.placeable_book.PlaceableBookManagerClient;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.core.component.DataComponentGetter;

public class BookPileBlockTile extends ItemDisplayTile implements IExtraModelDataProvider {

    public static final ModelDataKey<BooksList> BOOKS_KEY = ModBlockProperties.BOOKS_KEY;
    public final boolean horizontal;
    //client only
    public final BooksList booksVisuals = new BooksList();

    public BookPileBlockTile(BlockPos pos, BlockState state) {
        this(pos, state, state.getBlock() instanceof BookPileHorizontalBlock);
    }

    public BookPileBlockTile(BlockPos pos, BlockState state, boolean horizontal) {
        super(ModRegistry.BOOK_PILE_TILE.get(), pos, state, 4);
        this.horizontal = horizontal;
    }

    @Override
    public void addExtraModelData(ExtraModelData.Builder builder) {
        builder.with(BOOKS_KEY, booksVisuals);
    }

    private ItemStack getBookOrDefault(int index) {
        ItemStack stack = this.getItem(index);
        return stack.isEmpty() ? Items.BOOK.getDefaultInstance() : stack;
    }

    private int countBooks() {
        return (int) this.getItems().stream().filter(i -> !i.isEmpty()).count();
    }

    private void ensureInventoryMatchesBlockState() {
        int expected = this.getBlockState().getValue(BookPileBlock.BOOKS);
        if (this.countBooks() >= expected) {
            return;
        }
        this.consolidateBookPile();
        for (int i = this.countBooks(); i < expected; i++) {
            this.setItem(i, Items.BOOK.getDefaultInstance());
        }
        this.setChanged();
    }

    @Override
    public void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        if (this.level != null) {
            if (this.level.isClientSide()) this.requestModelReload();
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter componentInput) {
        //dumb because the component thing always overrides the tile content even when not set
        NonNullList<ItemStack> itemsCopy = null;
        if (componentInput.get(DataComponents.CONTAINER) == null) {
            itemsCopy = this.getItems();
            this.setItems(NonNullList.withSize(4, ItemStack.EMPTY));
        }
        super.applyImplicitComponents(componentInput);
        if (itemsCopy != null) this.setItems(itemsCopy);
    }

    @Override
    public void onItemRemoved(Player player, ItemStack stack, int slot) {
        super.onItemRemoved(player, stack, slot);
        int books = this.countBooks();
        if (books == 0) {
            this.level.removeBlock(this.worldPosition, false);
            return;
        }
        this.consolidateBookPile();
        this.level.setBlock(this.worldPosition,
                this.getBlockState().setValue(BookPileBlock.BOOKS, books), Block.UPDATE_CLIENTS);
    }

    //called on change... too soon

    @Override
    public void serverSideUpdateWhenChanged(HolderLookup.Provider registries) {
        super.serverSideUpdateWhenChanged(registries);
        int expected = this.getBlockState().getValue(BookPileBlock.BOOKS);
        int actual = this.countBooks();
        if (actual < expected) {
            this.ensureInventoryMatchesBlockState();
        } else if (actual > expected) {
            this.consolidateBookPile();
            this.level.setBlock(this.worldPosition,
                    this.getBlockState().setValue(BookPileBlock.BOOKS, actual), Block.UPDATE_CLIENTS);
        }
    }

    private void consolidateBookPile() {
        NonNullList<ItemStack> items = this.getItems();
        int target = 0;
        for (int i = 0; i < items.size(); i++) {
            ItemStack stack = items.get(i);
            if (stack.isEmpty()) continue;
            if (i != target) {
                items.set(target, stack);
                items.set(i, ItemStack.EMPTY);
            }
            target++;
        }
    }

    @Override
    public void clientSideUpdateWhenChanged(HolderLookup.Provider registries) {
        super.clientSideUpdateWhenChanged(registries);
        this.booksVisuals.clear();

        int expected = this.getBlockState().getValue(BookPileBlock.BOOKS);
        for (int index = 0; index < expected; index++) {
            ItemStack stack = this.getBookOrDefault(index);
            var last = index == 0 ? null : this.booksVisuals.get(index - 1).type;
            this.booksVisuals.add(index, new BookVisualData(stack, this.worldPosition, index,
                    this.horizontal, level.registryAccess(), last));
        }
    }

    public float getEnchantPower() {
        //not cached: level is still null when the tile loads
        float power = 0;
        for (ItemStack stack : this.getItems()) {
            if (stack.isEmpty()) continue;
            BookType type = PlaceableBookManager.get(stack.getItem(), this.horizontal, level.registryAccess());
            if (type != null) power += type.enchantPower();
        }
        return power;
    }

    @Override
    public boolean canTakeItem(Container container, int i, ItemStack itemStack) {
        return false;
    }

    @Override
    public boolean canPlaceItem(int index, ItemStack stack) {
        return false;
    }

    @Override
    public boolean canOpen(Player player) {
        return false;
    }

    //only client
    public static class BookVisualData {
        private final float yAngle;
        private final BookModelVisuals type;
        private final ItemStack stack;

        public BookVisualData(ItemStack bookStack, BlockPos pos, int index,
                              boolean isHorizontal,
                              HolderLookup.Provider provider,
                              @Nullable BookModelVisuals lastColor) {
            this.stack = bookStack;
            Random rand = new Random(pos.below(2).asLong());
            for (int j = 0; j < index; j++) rand.nextInt();
            this.yAngle = (float) (rand.nextInt(32) * Math.PI / 16);

            var possibleTypes = PlaceableBookManagerClient
                    .getValidModelsForBookItem(provider, stack, isHorizontal);
            List<BookModelVisuals> looksGood = new ArrayList<>();
            for (var type : possibleTypes) {
                if ((lastColor == null || type.looksGoodNextTo(lastColor)) && type != lastColor) {
                    looksGood.add(type);
                }
            }
            if (looksGood.isEmpty()) {
                looksGood = possibleTypes;
            }
            this.type = looksGood.get(rand.nextInt(looksGood.size())).forStack(stack);
        }

        //TODO: enchanted book redesign colored foil
        public boolean hasGlint() {
            return type.hasGlint() && ClientConfigs.Tweaks.BOOK_GLINT.get();
        }

        public float getAngle() {
            return yAngle;
        }

        public Identifier getModel() {
            return this.type.model();
        }

        public int getTintColor() {
            return this.type.tintColor();
        }

    }

    public record BooksList(List<BookVisualData> books) {
        public BooksList() {
            this(new ArrayList<>());
        }

        private void add(BookVisualData visualBook) {
            books.add(visualBook);
        }

        private void add(int i, BookVisualData visualBook) {
            books.add(i, visualBook);
        }

        private void clear() {
            books.clear();
        }

        public boolean isEmpty() {
            return books.isEmpty();
        }

        public BookVisualData get(int i) {
            return books.get(i);
        }

        public int size() {
            return books.size();
        }
    }

}
