package net.mehvahdjukaar.supplementaries.mixins;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.mehvahdjukaar.supplementaries.client.renderers.entities.models.SkullWithEyesModel;
import net.mehvahdjukaar.supplementaries.common.block.blocks.EndermanSkullBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.SpiderSkullBlock;
import net.minecraft.client.model.object.skull.SkullModelBase;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.SkullBlock;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(SkullBlockRenderer.class)
public class SkullBlockRendererMixin {

    @Shadow
    @Final
    private static Map<SkullBlock.Type, Identifier> SKIN_BY_TYPE;

    @Inject(method = "submitSkull", at = @At("TAIL"))
    private static void supplementaries$submitSkullEyes(float animationValue, PoseStack poseStack, SubmitNodeCollector collector,
                                                        int lightCoords, SkullModelBase model, RenderType renderType,
                                                        int outlineColor, ModelFeatureRenderer.CrumblingOverlay breakProgress,
                                                        CallbackInfo ci) {
        if (model instanceof SkullWithEyesModel sk) {
            SkullModelBase.State state = new SkullModelBase.State();
            state.animationPos = animationValue;
            sk.submitEyes(poseStack, collector, state);
        }
    }

    @ModifyReturnValue(method = "getSkullRenderType", at = @At("RETURN"))
    private static RenderType supplementaries$modifyDragonHeadRenderType(RenderType original,
                                                                         @Local(argsOnly = true) @Nullable Identifier texture,
                                                                         @Local(argsOnly = true) SkullBlock.Type type) {
        if (type == SpiderSkullBlock.TYPE || type == EndermanSkullBlock.TYPE) {
            //return RenderTypes.entityCutout(texture);
            return RenderTypes.entityCutout((texture != null) ? texture : SKIN_BY_TYPE.get(type));
        }
        return original;
    }
}
