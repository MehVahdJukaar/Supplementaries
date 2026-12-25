package net.mehvahdjukaar.supplementaries.common.misc.map_data;

import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import net.mehvahdjukaar.moonlight.api.map.CustomMapData;
import net.mehvahdjukaar.moonlight.api.map.MapDataRegistry;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;


public class MapTintColorsHandler {

    public static final CustomMapData.Type<Patch, ColorData> COLOR_DATA =
            MapDataRegistry.registerCustomMapSavedData(Supplementaries.res("color_data"), ColorData::new,
                    Patch.STREAM_CODEC);
    protected static final int DITHERING = 1;

    public static void init() {
    }

    public static ColorData getColorData(MapItemSavedData data) {
        return COLOR_DATA.get(data);
    }

    //null if no color to be sent
    @Nullable
    public static Block getSimilarColoredBlock(Block block) {
        Holder.Reference<Block> blockReference = block.builtInRegistryHolder();
        if (blockReference.is(ModTags.NOT_TINTED_ON_MAPS)) return null;
        //packs similar colored blocks so we stay in the 16 blocks limit
        if (blockReference.is(ModTags.TINTED_ON_MAPS_GC)) {
            if (block instanceof BushBlock) return Blocks.SHORT_GRASS;
            return Blocks.GRASS_BLOCK;
        }
        if (blockReference.is(ModTags.TINTED_ON_MAPS_FC) || block instanceof LeavesBlock) {
            return Blocks.OAK_LEAVES;
        }
        if (blockReference.is(ModTags.TINTED_ON_MAPS_WC)) {
            return Blocks.WATER;
        }
        if (blockReference.is(ModTags.TINTED_ON_MAPS_GENERIC)) {
            return block;
        }
        return null;
    }

    public static class Counter implements CustomMapData.DirtyCounter {
        private int minDirtyX = 0;
        private int maxDirtyX = 127;
        private int minDirtyZ = 0;
        private int maxDirtyZ = 127;
        private boolean posDirty = true;
        private boolean blockDirty = true;
        private boolean biomesDirty = true;

        public void markDirty(int x, int z, boolean changedBiome, boolean changedBlock) {
            if (changedBiome) this.biomesDirty = true;
            if (changedBlock) this.blockDirty = true;
            if (this.posDirty) {
                this.minDirtyX = Math.min(this.minDirtyX, x);
                this.minDirtyZ = Math.min(this.minDirtyZ, z);
                this.maxDirtyX = Math.max(this.maxDirtyX, x);
                this.maxDirtyZ = Math.max(this.maxDirtyZ, z);
            } else {
                //reset
                this.posDirty = true;
                this.minDirtyX = x;
                this.minDirtyZ = z;
                this.maxDirtyX = x;
                this.maxDirtyZ = z;
            }

        }

        @Override
        public boolean isDirty() {
            return posDirty || biomesDirty || blockDirty;
        }

        @Override
        public void clearDirty() {
            this.biomesDirty = false;
            this.blockDirty = false;
            this.posDirty = false;
            this.minDirtyX = 0;
            this.minDirtyZ = 0;
            this.maxDirtyX = 0;
            this.maxDirtyZ = 0;
        }
    }

    public record BlockAndBiome(Block block, Holder<Biome> biome) {
    }

    public static class ColorData implements CustomMapData<MapTintColorsHandler.Counter, Patch>, BlockAndTintGetter {

        private static final int BLOCK_BITS = 4;
        private static final int BLOCK_MASK = (1 << BLOCK_BITS) - 1;
        private static final int MAX_BLOCKS = 16;
        private static final int MAX_BIOMES = 15;
        private static final int SKIPPED_PIXELS_PER_CLEANUP = 1024;

        private final List<Holder<Biome>> biomesIndexesPalette = new ArrayList<>();
        private final List<Block> blockIndexesPalette = new ArrayList<>();
        private byte[][] data = null;
        private int skippedEntries = 0;

        //client local values. one per instnace.
        BlockAndBiome lastEntryHack;


        protected boolean isEmpty() {
            return data == null;
        }

        @Nullable
        protected BlockAndBiome getEntry(int x, int z) {
            if (x < 0 || x >= 128 || z < 0 || z >= 128) {
                return null; //error
            }
            return unpackPaletteIndex(paletteIndex(x, z));
        }

        private @Nullable BlockAndBiome unpackPaletteIndex(int packed) {
            if (packed == 0) return null;
            packed -= 1; //discard 0 index
            int blockIndex = packed & BLOCK_MASK;
            int biomeIndex = packed >> BLOCK_BITS;
            if (blockIndex >= blockIndexesPalette.size() || biomeIndex >= biomesIndexesPalette.size()) {
                return null;
            }
            return new BlockAndBiome(blockIndexesPalette.get(blockIndex), biomesIndexesPalette.get(biomeIndex));
        }

        protected byte packPaletteIndex(BlockAndBiome entry) {
            int blockIndex = blockIndexesPalette.indexOf(entry.block);
            int biomeIndex = biomesIndexesPalette.indexOf(entry.biome);
            return (byte) ((blockIndex | (biomeIndex << BLOCK_BITS)) + 1);
        }

        protected int paletteIndex(int x, int z) {
            if (data == null || data[x] == null) return 0;
            return Byte.toUnsignedInt(data[x][z]);
        }

        private byte[] getOrCreateRow(int x) {
            if (data == null) {
                data = new byte[128][];
            }
            if (data[x] == null) {
                data[x] = new byte[128];
            }
            return data[x];
        }

        private boolean hasPaletteSpaceFor(BlockAndBiome entry) {
            return (blockIndexesPalette.size() < MAX_BLOCKS || blockIndexesPalette.contains(entry.block)) &&
                    (biomesIndexesPalette.size() < MAX_BIOMES || biomesIndexesPalette.contains(entry.biome));
        }

        private void addEntry(MapItemSavedData md, int x, int z, BlockAndBiome entry) {
            if (!hasPaletteSpaceFor(entry)) {
                //onnly rescan every 1024 failed
                if (skippedEntries++ % SKIPPED_PIXELS_PER_CLEANUP != 0) {
                    return;
                }
                this.clearUnusedPalette(md);
                if (!hasPaletteSpaceFor(entry)) {
                    return;
                }
            }

            boolean changedBlock = !blockIndexesPalette.contains(entry.block);
            if (changedBlock) {
                blockIndexesPalette.add(entry.block);
            }
            boolean changedBiome = !biomesIndexesPalette.contains(entry.biome);
            if (changedBiome) {
                biomesIndexesPalette.add(entry.biome);
            }

            byte[] row = getOrCreateRow(x);
            row[z] = packPaletteIndex(entry);
            this.setDirty(md, counter -> counter.markDirty(x, z, changedBiome, changedBlock));
        }

        private void removeEntry(MapItemSavedData md, int x, int z) {
            if(paletteIndex(x, z) == 0) return;
            data[x][z] = 0;
            this.setDirty(md, counter -> counter.markDirty(x, z, false, false));
            for (byte b : data[x]) {
                if (b != 0) return;
            }
            data[x] = null;
        }


        @Override
        public void load(CompoundTag tag, HolderLookup.Provider provider) {
            if (tag.contains("palette")) {
                CompoundTag t = tag.getCompound("palette");

                for (int x = 0; x < 128; x++) {
                    String key = "pos_" + x;
                    if (t.contains(key)) {
                        byte[] rowData = t.getByteArray(key);
                        byte[] row = getOrCreateRow(x);
                        System.arraycopy(rowData, 0, row, 0, rowData.length);
                    }
                }
            }
            if (tag.contains("biomes")) {
                biomesIndexesPalette.clear();
                var biomes = tag.getList("biomes", Tag.TAG_COMPOUND);
                for (int j = 0; j < biomes.size(); j++) {
                    CompoundTag c = biomes.getCompound(j);
                    int i = c.getByte("index");
                    String id = c.getString("id");
                    try {
                        ResourceKey<Biome> resourceKey = ResourceKey.create(Registries.BIOME, ResourceLocation.parse(id));
                        var biomeReg = provider.lookupOrThrow(Registries.BIOME);
                        biomesIndexesPalette.add(i, biomeReg.get(resourceKey)
                                .orElseGet(() -> biomeReg.getOrThrow(Biomes.PLAINS)));
                    } catch (Exception error) {
                        Supplementaries.LOGGER.error("Error loading biome palette index {} with id {}", i, id, error);
                        Supplementaries.error();
                    }
                }
            }
            if (tag.contains("blocks")) {
                blockIndexesPalette.clear();
                var blocks = tag.getList("blocks", Tag.TAG_COMPOUND);
                for (int j = 0; j < blocks.size(); j++) {
                    CompoundTag c = blocks.getCompound(j);
                    int i = c.getByte("index");
                    String id = c.getString("id");
                    blockIndexesPalette.add(i, BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id)));
                }
            }
        }

        @Override
        public void save(CompoundTag tag, HolderLookup.Provider registries) {
            // save all
            if (data != null) {
                CompoundTag t = new CompoundTag();
                for (int x = 0; x < 128; x++) {
                    if (data[x] != null) {
                        t.putByteArray("pos_" + x, data[x].clone());
                    }
                }
                tag.put("palette", t);

                if (!biomesIndexesPalette.isEmpty()) {
                    ListTag biomesList = new ListTag();
                    for (int i = 0; i < biomesIndexesPalette.size(); i++) {
                        CompoundTag biomeTag = new CompoundTag();
                        biomeTag.putByte("index", (byte) i);
                        biomeTag.putString("id", biomesIndexesPalette.get(i).getRegisteredName());
                        biomesList.add(biomeTag);
                    }
                    tag.put("biomes", biomesList);
                }
                if (!blockIndexesPalette.isEmpty()) {
                    ListTag blocksList = new ListTag();
                    // we could use a NBTlist here instead. keeping this for backward compat
                    for (int i = 0; i < blockIndexesPalette.size(); i++) {
                        CompoundTag blockTag = new CompoundTag();
                        blockTag.putByte("index", (byte) i);
                        blockTag.putString("id", Utils.getID(blockIndexesPalette.get(i)).toString());
                        blocksList.add(blockTag);
                    }
                    tag.put("blocks", blocksList);
                }
            }

        }

        private void clearUnusedPalette(MapItemSavedData md) {
            BlockAndBiome[][] entries = new BlockAndBiome[128][128];
            Set<Block> usedBlocks = new HashSet<>();
            Set<Holder<Biome>> usedBiomes = new HashSet<>();
            for (int x = 0; x < 128; x++) {
                for (int z = 0; z < 128; z++) {
                    BlockAndBiome e = this.getEntry(x, z);
                    if (e == null) continue;
                    entries[x][z] = e;
                    usedBlocks.add(e.block);
                    usedBiomes.add(e.biome);
                }
            }
            boolean changed = blockIndexesPalette.retainAll(usedBlocks);
            changed |= biomesIndexesPalette.retainAll(usedBiomes);
            if (!changed) return;

            for (int x = 0; x < 128; x++) {
                for (int z = 0; z < 128; z++) {
                    if (entries[x][z] != null) {
                        data[x][z] = packPaletteIndex(entries[x][z]);
                    }
                }
            }
            this.setDirty(md, counter -> {
                counter.markDirty(0, 0, true, true);
                counter.markDirty(127, 127, true, true);
            });
        }

        @Override
        public Patch createUpdatePatch(Counter dc) {
            int minZ = dc.minDirtyZ;
            Int2ObjectArrayMap<byte[]> positions = null;

            if (dc.posDirty && data != null) {
                positions = new Int2ObjectArrayMap<>();
                for (int x = dc.minDirtyX; x <= dc.maxDirtyX; x++) {
                    byte[] rowData = new byte[dc.maxDirtyZ - minZ + 1];
                    //we need to send a contiguous array
                    if (data[x] != null) {
                        System.arraycopy(data[x], minZ, rowData, 0, rowData.length);
                    }
                    positions.put(x, rowData);
                }
            }
            return new Patch(minZ, Optional.ofNullable(positions),
                    dc.biomesDirty ? Optional.of(List.copyOf(biomesIndexesPalette)) : Optional.empty(),
                    dc.blockDirty ? Optional.of(List.copyOf(blockIndexesPalette)) : Optional.empty());
        }

        @Override
        public void applyUpdatePatch(Patch patch) {
            if (patch.positions.isPresent()) {
                for (var e : patch.positions.get().int2ObjectEntrySet()) {
                    byte[] rowData = e.getValue();
                    byte[] row = getOrCreateRow(e.getIntKey());
                    System.arraycopy(rowData, 0, row, patch.minZ, rowData.length) ;
                }
            }
            if (patch.biomes.isPresent()) {
                biomesIndexesPalette.clear();
                biomesIndexesPalette.addAll(patch.biomes.get());
            }
            if (patch.blocks.isPresent()) {
                blockIndexesPalette.clear();
                blockIndexesPalette.addAll(patch.blocks.get());
            }
        }

        @Override
        public boolean persistOnCopyOrLock() {
            return true;
        }

        @Override
        public boolean persistOnRescale() {
            return false;
        }

        @Override
        public Type<Patch, ?> getType() {
            return COLOR_DATA;
        }

        @Override
        public Counter createDirtyCounter() {
            return new Counter();
        }

        public void markColored(int x, int z, Block block, Level level, BlockPos pos, MapItemSavedData md) {
            Block simplifiedBlock = getSimilarColoredBlock(block);
            if (simplifiedBlock == null) {
                this.removeEntry(md, x, z);
                return;
            }
            //dither biomes
            Holder<Biome> biome = level.getBiome(ditherPos(pos, x, z));
            BlockAndBiome entry = new BlockAndBiome(simplifiedBlock, biome);
            if (!entry.equals(this.getEntry(x, z))) {
                this.addEntry(md, x, z, entry);
            }
        }

        private static BlockPos ditherPos(BlockPos pos, int x, int z) {
            int offset = (x + z) % 2 == 0 ? DITHERING : -DITHERING;
            return pos.offset(offset, 0, offset);
        }

        @Nullable
        @Override
        public BlockEntity getBlockEntity(BlockPos pos) {
            return null;
        }

        @Override
        public BlockState getBlockState(BlockPos pos) {
            BlockAndBiome entry = this.getEntry(pos.getX(), pos.getZ());
            return entry == null ? Blocks.AIR.defaultBlockState() : entry.block.defaultBlockState();
        }

        @Override
        public FluidState getFluidState(BlockPos pos) {
            return getBlockState(pos).getFluidState();
        }

        @Override
        public int getHeight() {
            return 0;
        }

        @Override
        public int getMinBuildHeight() {
            return 0;
        }


        @Override
        public float getShade(Direction direction, boolean shade) {
            return 0;
        }

        @Override
        public LevelLightEngine getLightEngine() {
            return ClientRegistry.getLightEngine();
        }

        @Override
        public int getBlockTint(BlockPos pos, ColorResolver colorResolver) {
            if (lastEntryHack != null) {
                if (pos == null || colorResolver == null) {
                    throw new IllegalStateException("Block position of Color resolvers were null. How? " + pos + colorResolver);
                }
                Biome b = lastEntryHack.biome.value();
                //used for position blend. not color blend. used for stuff like swamp
                pos = ditherPos(pos, pos.getX(), pos.getZ());
                return colorResolver.getColor(b, pos.getX() + 0.5, pos.getZ() + 0.5);
            }
            return 0;
        }

        public void clear() {
            data = null;
            biomesIndexesPalette.clear();
            blockIndexesPalette.clear();
        }

    }


    public record Patch(int minZ, Optional<Int2ObjectArrayMap<byte[]>> positions,
                        Optional<List<Holder<Biome>>> biomes, Optional<List<Block>> blocks) {

        private static final StreamCodec<ByteBuf, Int2ObjectArrayMap<byte[]>> POSITIONS_CODEC = ByteBufCodecs.map(
                Int2ObjectArrayMap::new, ByteBufCodecs.VAR_INT, ByteBufCodecs.BYTE_ARRAY);

        public static final StreamCodec<RegistryFriendlyByteBuf, Patch> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Patch::minZ,
                ByteBufCodecs.optional(POSITIONS_CODEC), Patch::positions,
                ByteBufCodecs.optional(ByteBufCodecs.holderRegistry(Registries.BIOME).apply(ByteBufCodecs.list())), Patch::biomes,
                ByteBufCodecs.optional(ByteBufCodecs.registry(Registries.BLOCK).apply(ByteBufCodecs.list())), Patch::blocks,
                Patch::new
        );
    }

}