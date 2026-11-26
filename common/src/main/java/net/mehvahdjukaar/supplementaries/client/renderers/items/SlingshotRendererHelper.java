package net.mehvahdjukaar.supplementaries.client.renderers.items;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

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

    public static void renderBlockOutline(PoseStack poseStack, MultiBufferSource buffer, Vec3 cameraPos, Minecraft mc) {
        if (lookPos != null) {
            Level level = mc.player.level();
            BlockPos pos = lookPos;
            BlockState blockstate = level.getBlockState(pos);
            if (!blockstate.isAir() && level.getWorldBorder().isWithinBounds(pos)) {
                VertexConsumer builder = buffer.getBuffer(RenderTypes.lines());
                int color = ClientConfigs.Items.SLINGSHOT_OUTLINE_COLOR.get();
                float width = mc.gameRenderer.getGameRenderState().windowRenderState.appropriateLineWidth;

                ShapeRenderer.renderShape(poseStack, builder, blockstate.getShape(level, pos, CollisionContext.of(mc.getCameraEntity())),
                        pos.getX() - cameraPos.x, pos.getY() - cameraPos.y, pos.getZ() - cameraPos.z, color, width);
            }
        }
        lookPos = null;
    }

}
