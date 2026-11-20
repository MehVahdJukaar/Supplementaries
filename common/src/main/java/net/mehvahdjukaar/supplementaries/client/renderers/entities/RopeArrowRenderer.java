package net.mehvahdjukaar.supplementaries.client.renderers.entities;

import net.mehvahdjukaar.supplementaries.client.renderers.entities.funny.JarredRenderer;
import net.mehvahdjukaar.supplementaries.client.renderers.entities.funny.PickleRenderer;
import net.mehvahdjukaar.supplementaries.common.entities.RopeArrowEntity;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.resources.Identifier;

public class RopeArrowRenderer extends ArrowRenderer<RopeArrowEntity, ArrowRenderState> {

    public RopeArrowRenderer(EntityRendererProvider.Context context) {
        super(context);
        //hack
        PickleRenderer.INSTANCE = new PickleRenderer(context);
        JarredRenderer.INSTANCE = new JarredRenderer(context);
    }

    @Override
    protected Identifier getTextureLocation(ArrowRenderState state) {
        return ModTextures.ROPE_ARROW;
    }

    @Override
    public ArrowRenderState createRenderState() {
        return new ArrowRenderState();
    }

}
