package net.mehvahdjukaar.supplementaries.client.renderers.items;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SlingshotRendererHelper {

    private static BlockPos lookPos = null;

    public static void grabNewLookPos(Player player) {

        float blockRange = 40;

        Level level = player.level();

        Vec3 start = player.position().add(0, player.getEyeHeight(), 0);
        Vec3 range = player.getLookAngle().scale(blockRange);
        BlockHitResult raytrace = level
                .clip(new ClipContext(start, start.add(range), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        if (raytrace.getType() == HitResult.Type.BLOCK && start.distanceToSqr(raytrace.getLocation()) > Mth.square(player
                .getAttributeBaseValue(Attributes.BLOCK_INTERACTION_RANGE))) {
            lookPos = raytrace.getBlockPos().relative(raytrace.getDirection(), 0);
        }
    }

    public static void renderBlockOutline(PoseStack matrixStack, Camera camera, Minecraft mc) {
        if (lookPos != null) {

            Player player = mc.player;
            Level level = player.level();
            Profiler.get().popPush("outline");
            BlockPos pos = lookPos;
            BlockState blockstate = level.getBlockState(pos);
            if (!blockstate.isAir() && level.getWorldBorder().isWithinBounds(pos)) {
                VertexConsumer builder = Minecraft.getInstance().renderBuffers().bufferSource().getBuffer(RenderTypes.lines());

                Vec3 vector3d = camera.position();
                double pX = vector3d.x();
                double pY = vector3d.y();
                double pZ = vector3d.z();

                int color = ClientConfigs.Items.SLINGSHOT_OUTLINE_COLOR.get();
                //config is setup to use RGBA
                float r = ARGB.red(color) / 255f;
                float g = ARGB.green(color) / 255f;
                float b = ARGB.blue(color) / 255f;
                float a = ARGB.alpha(color) / 255f;

                renderVoxelShape(matrixStack, builder, blockstate.getShape(level, pos, CollisionContext.of(camera.entity())),
                        pos.getX() - pX, pos.getY() - pY, pos.getZ() - pZ, r, g, b, a);
            }
        }
        lookPos = null;
    }

    private static void renderVoxelShape(PoseStack pMatrixStack, VertexConsumer pBuffer, VoxelShape pShape,
                                         double pX, double pY, double pZ, float pRed, float pGreen, float pBlue, float pAlpha) {
        PoseStack.Pose last = pMatrixStack.last();
        pShape.forAllEdges((e1, e2, e3, e4, e5, e6) -> {
            float f = (float) (e4 - e1);
            float f1 = (float) (e5 - e2);
            float f2 = (float) (e6 - e3);
            float f3 = Mth.sqrt(f * f + f1 * f1 + f2 * f2);
            f = f / f3;
            f1 = f1 / f3;
            f2 = f2 / f3;
            pBuffer.addVertex(last.pose(), (float) (e1 + pX), (float) (e2 + pY), (float) (e3 + pZ))
                    .setColor(pRed, pGreen, pBlue, pAlpha).setNormal(last, f, f1, f2);
            pBuffer.addVertex(last.pose(), (float) (e4 + pX), (float) (e5 + pY), (float) (e6 + pZ))
                    .setColor(pRed, pGreen, pBlue, pAlpha).setNormal(last, f, f1, f2);
        });
    }

}
