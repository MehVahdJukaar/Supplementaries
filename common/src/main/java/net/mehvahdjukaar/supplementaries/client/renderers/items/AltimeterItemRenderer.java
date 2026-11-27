package net.mehvahdjukaar.supplementaries.client.renderers.items;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.MapCodec;
import net.mehvahdjukaar.moonlight.api.client.util.VertexUtil;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

// only the moving strip, case is in the item json
public class AltimeterItemRenderer implements SpecialModelRenderer<AltimeterItemRenderer.Strip> {

    private final Map<ResourceKey<Level>, SpriteId> stripSprites = new HashMap<>();
    private final SpriteGetter sprites;


    public AltimeterItemRenderer(SpriteGetter sprites) {
        this.sprites = sprites;
        List<Identifier> resourceLocations = new ArrayList<>(ClientConfigs.Items.DEPTH_METER_DIMENSIONS.get());
        resourceLocations.add(Level.OVERWORLD.identifier());

        for (var d : resourceLocations) {
            ResourceKey<Level> res = ResourceKey.create(Registries.DIMENSION, d);
            //atlas isnt stitched yet at bake time
            stripSprites.put(res, new SpriteId(TextureAtlas.LOCATION_ITEMS,
                    Supplementaries.res("item/altimeter/" + d.toString().replace(":", "_"))));
        }
    }

    public record Strip(TextureAtlasSprite sprite, float depth) {
    }

    private static double calculateDepthIndex(@Nullable ClientLevel level, int textureH) {
        int min = level == null ? -64 : level.getMinY();
        int max = level == null ? 312 : level.getMaxY();
        LocalPlayer player = Minecraft.getInstance().player;
        double depth = player == null ? 64 : player.position().y;
        //from 0 to 1
        double normDepth = Mth.clamp((depth - min) / (max - min), 0, 1);
        return (normDepth * (textureH - 6));
    }

    @Override
    public Strip extractArgument(ItemStack stack) {
        ClientLevel level = Minecraft.getInstance().level;
        ResourceKey<Level> dimension = level == null ? Level.OVERWORLD : level.dimension();
        TextureAtlasSprite sprite = sprites.get(stripSprites.getOrDefault(dimension, stripSprites.get(Level.OVERWORLD)));
        int textureH = sprite.contents().height();
        double stripDepth = calculateDepthIndex(level, textureH);
        int mult = ClientConfigs.Items.DEPTH_METER_STEP_MULT.get();
        int index = (int) Math.round(stripDepth * mult);
        return new Strip(sprite, index / (float) mult);
    }

    @Override
    public void submit(@Nullable Strip strip, PoseStack poseStack, SubmitNodeCollector collector,
                       int packedLight, int packedOverlay, boolean hasFoil, int outlineColor) {
        if (strip == null) return;
        TextureAtlasSprite sprite = strip.sprite;
        int textureH = sprite.contents().height();
        int h = 5;
        float invDepth = textureH - strip.depth - h;
        int lu = VertexUtil.lightU(packedLight);
        int lv = VertexUtil.lightV(packedLight);


        collector.submitCustomGeometry(poseStack, RenderTypes.itemCutout(sprite.atlasLocation()), (pose, buffer) -> {
            VertexConsumer builder = sprite.wrap(buffer);
            PoseStack ps = new PoseStack();
            ps.last().set(pose);
            float u0 = 0;
            float u1 = 0.25f;
            float u3 = 0.25f;
            float u4 = 0.5f;
            for (int j = 0; j < 2; j++) {
                ps.translate(0, 0, 15 / 32f);
                VertexUtil.addQuad(builder, ps,
                        0.375f, 0.375f, 0.625f, 0.6875f,
                        u0, invDepth / textureH, u1, (invDepth + h) / textureH, 255, 255, 255, 255, lu, lv);
                VertexUtil.addQuad(builder, ps,
                        0.375f, 0.6875f, 0.625f, 0.75f,
                        u3, (invDepth - 1) / textureH, u4, invDepth / textureH, 255, 255, 255, 255, lu, lv);


                ps.scale(-1, 1, -1);
                ps.translate(-1, 0, -17 / 32f);
                u0 = 0.25f;
                u1 = 0;
                u3 = 0.5f;
                u4 = 0.25f;
            }
        });
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        output.accept(new Vector3f(0.375f, 0.375f, 15 / 32f));
        output.accept(new Vector3f(0.625f, 0.75f, 17 / 32f));
    }

    public record Unbaked() implements SpecialModelRenderer.Unbaked<Strip> {
        public static final MapCodec<Unbaked> CODEC = MapCodec.unit(new Unbaked());

        @Override
        public SpecialModelRenderer<Strip> bake(BakingContext context) {
            return new AltimeterItemRenderer(context.sprites());
        }

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }
    }
}
