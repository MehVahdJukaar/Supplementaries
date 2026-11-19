package net.mehvahdjukaar.supplementaries.client.renderers.tiles;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.mehvahdjukaar.moonlight.api.client.util.RotHlpr;
import net.mehvahdjukaar.moonlight.api.platform.ClientHelper;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.client.ModMaterials;
import net.mehvahdjukaar.supplementaries.client.SpriteCoordinateUnExpander;
import net.mehvahdjukaar.supplementaries.common.block.blocks.BookPileBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.BookPileHorizontalBlock;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BookPileBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BookPileBlockTile.BookVisualData;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BookPileBlockTile.BooksList;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

public class BookPileBlockTileRenderer implements BlockEntityRenderer<BookPileBlockTile, BookPileBlockTileRenderer.State> {

    private final RandomSource random = RandomSource.create();

    public BookPileBlockTileRenderer(BlockEntityRendererProvider.Context context) {

    }

    public static class State extends BlockEntityRenderState {
        public boolean horizontal;
        @Nullable
        public BooksList books;
        @Nullable
        public BlockState pile;
    }

    public static void forEachBook(boolean horizontal, BooksList books, PoseStack matrixStack, BlockState state,
                                   BiConsumer<PoseStack, BookVisualData> bookConsumer) {

        if (horizontal) {
            renderHorizontal(books, state, matrixStack, bookConsumer);
        } else {
            renderVertical(books, state, matrixStack, bookConsumer);
        }
    }

    private static void renderHorizontal(BooksList visualBooks, BlockState state, PoseStack poseStack, BiConsumer<PoseStack, BookVisualData> buffer) {
        int books = Math.min(state.getValue(BookPileBlock.BOOKS), visualBooks.size());

        Direction dir = state.getValue(BookPileHorizontalBlock.FACING);
        poseStack.translate(0.5, 0.5, 0.5);
        poseStack.mulPose(RotHlpr.rot(dir));
        poseStack.translate(-0.5, -0.5 - 3 / 16f, -0.5);

        float angle = (11.25f) * Mth.DEG_TO_RAD;
        switch (books) {
            case 4 -> {
                poseStack.translate(-6 / 16f, 0, 0);
                renderBook(poseStack, buffer, visualBooks.get(0));
                poseStack.translate(4 / 16f, 0, -1 / 16f);
                renderBook(poseStack, buffer, visualBooks.get(1));
                poseStack.translate(4 / 16f, 0, 1 / 16f);
                renderBook(poseStack, buffer, visualBooks.get(2));
                poseStack.translate(4 / 16f, 0, -1 / 16f);
                renderBook(poseStack, buffer, visualBooks.get(3));
            }
            case 3 -> {
                poseStack.translate(-5 / 16f, 0, 0);
                renderBook(poseStack, buffer, visualBooks.get(0));
                poseStack.translate(4 / 16f, 0, -1 / 16f);
                renderBook(poseStack, buffer, visualBooks.get(1));
                poseStack.translate(5 / 16f, 0, 1 / 16f);
                renderBook(poseStack, buffer, visualBooks.get(2), 0, angle);
            }
            case 2 -> {
                poseStack.translate(-3 / 16f, 0, 0);
                renderBook(poseStack, buffer, visualBooks.get(0));
                poseStack.translate(5 / 16f, 0, 1 / 16f);
                renderBook(poseStack, buffer, visualBooks.get(1), 0, angle);
            }
            case 1 -> renderBook(poseStack, buffer, visualBooks.get(0));
            default -> {
            }
        }
    }

    private static void renderVertical(BooksList booksList, BlockState state, PoseStack matrixStack, BiConsumer<PoseStack, BookVisualData> builder) {

        int maxBooks = Math.min(state.getValue(BookPileBlock.BOOKS), booksList.size());
        matrixStack.translate(0, -6 / 16f, 0);

        float zRot = -(float) (Math.PI / 2f);

        for (int i = 0; i < maxBooks; i++) {
            BookVisualData b = booksList.get(i);

            //  renderBook(matrixStack, builder, b, 0, zRot);
            renderBook(matrixStack, builder, b, b.getAngle(), zRot);

            matrixStack.translate(0, 4 / 16f, 0);
        }
    }

    private static void renderBook(PoseStack poseStack, BiConsumer<PoseStack, BookVisualData> bookConsumer,
                                   BookPileBlockTile.BookVisualData b) {
        renderBook(poseStack, bookConsumer, b, 0, 0);
    }

    private static void renderBook(PoseStack poseStack, BiConsumer<PoseStack, BookVisualData> bookConsumer,
                                   BookPileBlockTile.BookVisualData b, float xRot, float zRot) {
        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);
        if (zRot != 0) poseStack.mulPose(Axis.ZP.rotation(zRot));
        if (xRot != 0) poseStack.mulPose(Axis.XP.rotation(xRot));
        poseStack.translate(-0.5, -0.5 + 3 / 16f, -0.5);

        //TODO: swap with java model for correct shading. same for wall lanterns and block animation a good place
        bookConsumer.accept(poseStack, b);
        poseStack.popPose();
    }

    private void submitGlint(PoseStack poseStack, SubmitNodeCollector collector, BookVisualData b, int light) {
        if (!b.hasGlint()) {
            return;
        }
        BlockStateModel model = ClientHelper.getStandaloneModel(b.getModel());
        if (model == null) {
            Supplementaries.error("Book model not found");
            return;
        }
        List<BlockStateModelPart> parts = new ArrayList<>();
        //model.collectParts(random, parts);
        ClientHelper.collectModelParts(model, null, null, null, random, parts);
        TextureAtlasSprite glint = Minecraft.getInstance().getAtlasManager().get(ModMaterials.BOOK_GLINT_MATERIAL);
        QuadInstance instance = new QuadInstance();

        instance.setColor(-1);
        instance.setLightCoords(light);
        instance.setOverlayCoords(OverlayTexture.NO_OVERLAY);


        collector.submitCustomGeometry(poseStack, RenderTypes.entityGlint(), (pose, buffer) -> {
            VertexConsumer vc = new SpriteCoordinateUnExpander(buffer, glint);
            for (var part : parts) {
                for (Direction d : Direction.values()) {
                    for (BakedQuad q : part.getQuads(d)) vc.putBakedQuad(pose, q, instance);
                }
                for (BakedQuad q : part.getQuads(null)) vc.putBakedQuad(pose, q, instance);
            }
        });
    }

    @Override
    public boolean shouldRender(BookPileBlockTile blockEntity, Vec3 cameraPos) {
        return ClientConfigs.Tweaks.BOOK_GLINT.get();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(BookPileBlockTile tile, State state, float partialTicks, Vec3 cameraPos,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTicks, cameraPos, breakProgress);
        state.horizontal = tile.horizontal;
        state.books = tile.booksVisuals;
        state.pile = tile.getBlockState();
    }

    @Override
    public void submit(State state, PoseStack matrixStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.books == null || state.pile == null) return;
        int light = state.lightCoords;
        forEachBook(state.horizontal, state.books, matrixStack, state.pile,
                (poseStack, b) -> submitGlint(poseStack, collector, b, light));
    }

}
