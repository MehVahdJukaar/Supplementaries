package net.mehvahdjukaar.supplementaries.client.block_models;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Transformation;
import net.mehvahdjukaar.moonlight.api.client.model.CustomBlockModel;
import net.mehvahdjukaar.moonlight.api.client.model.ExtraModelData;
import net.mehvahdjukaar.moonlight.api.client.model.QuadEmitter;
import net.mehvahdjukaar.moonlight.api.client.util.RenderUtil;
import net.mehvahdjukaar.moonlight.api.client.util.RotHlpr;
import net.mehvahdjukaar.supplementaries.common.block.blocks.FlowerBoxBlock;
import net.mehvahdjukaar.supplementaries.common.block.tiles.FlowerBoxBlockTile;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

public class FlowerBoxBakedModel implements CustomBlockModel {

    private final BlockStateModel box;

    public FlowerBoxBakedModel(BlockStateModel box) {
        this.box = box;
    }

    @Override
    public void emitQuads(QuadEmitter emitter, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos, @Nullable BlockState state, RandomSource random, ExtraModelData data) {
        //box
        emitter.emitAll(box, level, pos, state, random);

        //mimic
        if (state != null && pos != null) {
            BlockState[] flowers = new BlockState[]{
                    data.get(FlowerBoxBlockTile.FLOWER_0),
                    data.get(FlowerBoxBlockTile.FLOWER_1),
                    data.get(FlowerBoxBlockTile.FLOWER_2)
            };


            PoseStack poseStack = new PoseStack();

            Direction facing = state.getValue(FlowerBoxBlock.FACING);
            poseStack.mulPose(RotHlpr.rot(facing));
            //no idea what these do anymore
            poseStack.translate(-0.3125, 0, 0);


            if (state.getValue(FlowerBoxBlock.ATTACHMENT) != AttachFace.WALL) {
                poseStack.translate(0, 0, -0.3125);
            }

            float scale = 0.625f;

            poseStack.scale(scale, scale, scale);

            poseStack.translate(0.5, 0.5, 1);

            float offset = ((pos.getX() + pos.getZ()) % 2 == 0) ? 0.001f : -0.001f;
            if (facing.getAxisDirection() == Direction.AxisDirection.POSITIVE) {
                offset = -offset;
            }
            poseStack.translate(offset, offset, offset);

            for (int i = 0; i < 3; i++) {
                BlockState flower = flowers[i];
                if (flower != null && !flower.isAir()) {
                    poseStack.pushPose();
                    poseStack.translate(0.5 * i, 0, 0);

                    if (flower.hasProperty(BlockStateProperties.FLOWER_AMOUNT)) {
                        poseStack.translate(scale / 4f, 0, scale / 4f);
                    }
                    this.addBlockToModel(emitter, i, flower, pos, poseStack, level, random);
                    if (flower.hasProperty(DoublePlantBlock.HALF)) {
                        poseStack.translate(0, scale, 0);
                        this.addBlockToModel(emitter, i, flower.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER), pos, poseStack, level, random);
                    }
                    poseStack.popPose();
                }

            }
        }
    }

    private void addBlockToModel(QuadEmitter emitter, int index, BlockState state, BlockPos pos,
                                 PoseStack poseStack, @Nullable BlockAndTintGetter level, RandomSource rand) {
        // TODO: cache
        BlockStateModel model = RenderUtil.getBlockModel(state);

        poseStack.pushPose();
        poseStack.translate(-0.5f, -0.5f, -0.5f);
        poseStack.scale(0.6249f, 0.6249f, 0.6249f);
        Matrix4f matrix = new Matrix4f(poseStack.last().pose());
        poseStack.popPose();

        emitter.transform(new Transformation(matrix));
        for (BakedQuad q : CustomBlockModel.collectQuads(model, level, pos, state, rand)) {
            emitter.fromQuad(q)
                    .shade(false)
                    .ambientOcclusion(true)
                    .tintIndex(index)
                    .emit();
        }
        emitter.transform((Matrix4f) null);
    }

    @Override
    public TextureAtlasSprite getParticle(ExtraModelData data) {
        return this.box.particleMaterial().sprite();
    }
}
