package net.mehvahdjukaar.supplementaries.common.block.hourglass;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.mehvahdjukaar.candlelight.api.ClientOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Optional;
import java.util.stream.Stream;


public record HourglassTimeData(HolderSet<Item> dusts, int duration, int light, Optional<Identifier> texture,
                                int ordering) {

    public static final HourglassTimeData EMPTY = new HourglassTimeData(HolderSet.direct(), 0, 0, Optional.empty(), 99);

    public static final Codec<HourglassTimeData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            RegistryCodecs.homogeneousList(Registries.ITEM).fieldOf("items").forGetter(HourglassTimeData::dusts),
            ExtraCodecs.POSITIVE_INT.fieldOf("duration").forGetter(HourglassTimeData::duration),
            Codec.intRange(0, 15).optionalFieldOf("light_level", 0).forGetter(HourglassTimeData::light),
            Identifier.CODEC.optionalFieldOf("texture").forGetter(HourglassTimeData::texture),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("ordering", 0).forGetter(HourglassTimeData::ordering)
    ).apply(instance, HourglassTimeData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, HourglassTimeData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.holderSet(Registries.ITEM), h -> h.dusts,
            ByteBufCodecs.INT, HourglassTimeData::duration,
            ByteBufCodecs.INT, HourglassTimeData::light,
            ByteBufCodecs.optional(Identifier.STREAM_CODEC), HourglassTimeData::texture,
            ByteBufCodecs.INT, HourglassTimeData::ordering,
            HourglassTimeData::new
    );


    @ClientOnly
    public Identifier computeTexture(ItemStack i, Level world) {
        if (this.texture.isEmpty()) {
            ItemStackRenderState state = new ItemStackRenderState();
            Minecraft.getInstance().getItemModelResolver().updateForTopItem(state, i, ItemDisplayContext.NONE, world, null, 0);
            Material.Baked p = state.pickParticleMaterial(world.getRandom());
            if (p != null) return p.sprite().contents().name();
            return MissingTextureAtlasSprite.getLocation();
        }
        return this.texture.get();
    }

    public Stream<Holder<Item>> getItems() {
        return dusts.stream();
    }

    public boolean isEmpty() {
        return this == EMPTY;
    }

    public float getIncrement() {
        return 1f / duration;
    }
}
