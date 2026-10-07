package net.mehvahdjukaar.supplementaries.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.mehvahdjukaar.supplementaries.common.block.blocks.RopeBlock;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.object.leash.LeashKnotModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LeashKnotRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LeashKnotRenderer.class)
public abstract class LeashKnotRendererMixin {

    @Unique
    private LeashKnotModel supp$ropeKnot;
    @Unique
    private LeashKnotModel supp$smallRopeKnot;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void supp$bakeRopeKnots(EntityRendererProvider.Context context, CallbackInfo ci) {
        this.supp$ropeKnot = new LeashKnotModel(context.bakeLayer(ClientRegistry.ROPE_LEASH_KNOT_MODEL));
        this.supp$smallRopeKnot = new LeashKnotModel(context.bakeLayer(ClientRegistry.SMALL_ROPE_LEASH_KNOT_MODEL));
    }

    //render state has no block info, knot never moves so we just look it up
    @WrapOperation(method = "submit", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/resources/Identifier;IIILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V"))
    private void supp$renderOnRope(SubmitNodeCollector collector, Model<? super EntityRenderState> model, Object renderState,
                                   PoseStack poseStack, Identifier texture, int light, int overlay, int outline,
                                   ModelFeatureRenderer.CrumblingOverlay crumbling, Operation<Void> original) {
        Level level = Minecraft.getInstance().level;
        if (level != null && renderState instanceof EntityRenderState rs) {
            BlockState state = level.getBlockState(BlockPos.containing(rs.x, rs.y, rs.z));
            if (state.getBlock() == ModRegistry.ROPE.get()) {
                model = state.getValue(RopeBlock.KNOT) ? supp$ropeKnot : supp$smallRopeKnot;
            }
        }
        original.call(collector, model, renderState, poseStack, texture, light, overlay, outline, crumbling);
    }
}
