package net.mehvahdjukaar.supplementaries.mixins;

import com.mojang.blaze3d.vertex.PoseStack;
import net.mehvahdjukaar.supplementaries.client.renderers.items.SlingshotRendererHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {

    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "renderBlockOutline", at = @At("HEAD"))
    private void supplementaries$renderSlingshotOutline(MultiBufferSource.BufferSource bufferSource, PoseStack poseStack,
                                                        boolean onlyTranslucentBlocks, LevelRenderState levelRenderState,
                                                        CallbackInfo ci) {
        if (!onlyTranslucentBlocks) {
            SlingshotRendererHelper.renderBlockOutline(poseStack, bufferSource, levelRenderState.cameraRenderState.pos, this.minecraft);
        }
    }
}
