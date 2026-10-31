package net.mehvahdjukaar.supplementaries.client.renderers;

import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import net.mehvahdjukaar.supplementaries.client.ModRenderTypes;
import net.mehvahdjukaar.supplementaries.common.entities.data.SlimedData;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.TextureTransform;
import org.joml.Matrix4f;

public class SlimedRenderTypes {

    //will have few entries
    private static final Int2ObjectArrayMap<RenderType> TYPES = new Int2ObjectArrayMap<>();

    public static void clearRenderTypeCache() {
        TYPES.clear();
    }

    public static RenderType get(int width, int height, SlimedData.Type type) {
        return TYPES.computeIfAbsent((type.ordinal() << 28) | (width << 14) | (height & 0x3FFF), k -> RenderType.create("slimed",
                RenderSetup.builder(ModRenderTypes.SLIMED)
                        .withTexture("Sampler0", switch (type) {
                            case SLIME -> ModTextures.SLIME_ENTITY_OVERLAY;
                            case MUD -> ModTextures.MUD_ENTITY_OVERLAY;
                        })
                        .useOverlay()
                        .useLightmap()
                        .setTextureTransform(new OffsetTexturing(width, height))
                        .sortOnUpload()
                        .createRenderSetup()
        ));
    }

    private static class OffsetTexturing extends TextureTransform {

        public OffsetTexturing(int width, int height) {
            super("slime_offset_texturing",
                    () -> {
                        float u = (float) (System.currentTimeMillis() % 400000L) / 400000.0F;
                        Matrix4f translation = new Matrix4f().translation(0, -u, 0.0F);
                        float x = (float) width / 64;
                        float y = (float) height / 64;
                        translation.scale(x, y, 1);
                        return translation;
                    });
        }
    }

}
