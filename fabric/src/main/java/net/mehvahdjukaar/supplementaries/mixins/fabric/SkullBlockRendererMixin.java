package net.mehvahdjukaar.supplementaries.mixins.fabric;

import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.client.renderers.entities.models.EndermanSkullModel;
import net.mehvahdjukaar.supplementaries.client.renderers.entities.models.SkullWithEyesModel;
import net.mehvahdjukaar.supplementaries.common.block.blocks.EndermanSkullBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.SpiderSkullBlock;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.client.model.object.skull.SkullModelBase;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.SkullBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashMap;

@Mixin(SkullBlockRenderer.class)
public abstract class SkullBlockRendererMixin {

    @Inject(method = "createModel", at = @At("HEAD"), cancellable = true)
    private static void supp$addExtraSkulls(EntityModelSet modelSet, SkullBlock.Type type, CallbackInfoReturnable<SkullModelBase> cir) {
        if (type == EndermanSkullBlock.TYPE) {
            cir.setReturnValue(new EndermanSkullModel(modelSet.bakeLayer(ClientRegistry.ENDERMAN_HEAD_MODEL)));
        } else if (type == SpiderSkullBlock.TYPE) {
            cir.setReturnValue(new SkullWithEyesModel(modelSet.bakeLayer(ClientRegistry.SPIDER_HEAD_MODEL), ModTextures.SPIDER_HEAD_EYES));
        }
    }

    @Inject(method = "lambda$static$0(Ljava/util/HashMap;)V", at = @At("TAIL"))
    private static void supp$addExtraTextures(HashMap<SkullBlock.Type, Identifier> hashMap, CallbackInfo ci) {
        hashMap.put(EndermanSkullBlock.TYPE, Supplementaries.res("textures/entity/enderman_head.png"));
        hashMap.put(SpiderSkullBlock.TYPE, Supplementaries.res("textures/entity/spider_head.png"));
    }
}
