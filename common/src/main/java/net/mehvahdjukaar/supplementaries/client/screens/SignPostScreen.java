package net.mehvahdjukaar.supplementaries.client.screens;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import net.mehvahdjukaar.moonlight.api.client.util.RotHlpr;
import net.mehvahdjukaar.moonlight.api.client.util.TextUtil;
import net.mehvahdjukaar.supplementaries.common.block.tiles.SignPostBlockTile;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.FramedBlocksCompat;
import net.minecraft.util.CommonColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;

import static net.mehvahdjukaar.supplementaries.client.renderers.tiles.SignPostBlockTileRenderer.MODELS;

public class SignPostScreen extends TextHolderEditScreen<SignPostBlockTile> {

    private SignPostScreen(SignPostBlockTile tile, int signIndex) {
        super(tile, Component.translatable("sign.edit"));
        this.textHolderIndex = signIndex;
        if (!this.tile.getSignUp().active()) {
            this.textHolderIndex = 1;
        } else if (!this.tile.getSignDown().active()) {
            this.textHolderIndex = 0;
        }
    }

    public static void open(SignPostBlockTile teSign, int index) {
        Minecraft.getInstance().setScreen(new SignPostScreen(teSign, index));
    }

    @Override
    protected boolean canScroll() {
        return this.tile.getSignUp().active() && this.tile.getSignDown().active();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        super.render(graphics, mouseX, mouseY, partialTicks);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 40, CommonColors.WHITE);

        Lighting.setupForFlatItems();

        PoseStack poseStack = graphics.pose();
        var bufferSource = graphics.bufferSource();
        poseStack.pushPose();
        poseStack.translate(this.width / 2d, 0.0D, 50.0D);
        poseStack.scale(93.75F, -93.75F, 93.75F);
        poseStack.translate(0.0D, -1.3125D, 0.0D);
        // renders sign
        poseStack.pushPose();

        BlockRenderDispatcher blockRenderer = Minecraft.getInstance().getBlockRenderer();
        var signUp = tile.getSignUp();
        var signDown = tile.getSignDown();
        boolean leftUp = signUp.left();
        boolean leftDown = signDown.left();

        int[] o = new int[2];
        o[0] = leftUp ? 1 : -1;
        o[1] = leftDown ? 1 : -1;

        //render signs

        boolean blink = this.updateCounter / 6 % 2 == 0;

        var modelRenderer = blockRenderer.getModelRenderer();
        poseStack.pushPose();
        renderSign(poseStack, modelRenderer, bufferSource, signUp, leftUp);

        poseStack.translate(0, -0.5, 0);
        renderSign(poseStack, modelRenderer, bufferSource, signDown, leftDown);

        poseStack.popPose();

        //render fence
        poseStack.translate(-0.5, -0.5, -0.5);
        BlockState fence = this.tile.getHeldBlock();
        if (CompatHandler.FRAMEDBLOCKS && tile.isFramed()) fence = FramedBlocksCompat.getFramedFence();
        if (fence != null) {
            blockRenderer.renderSingleBlock(fence, poseStack, bufferSource, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        }
        poseStack.popPose();

        //renders text

        if (signUp.active() || signDown.active()) {
            poseStack.translate(-3 * 0.010416667F * o[0], 0.21875, 0.1875 + 0.005);
            poseStack.scale(0.010416667F, -0.010416667F, 0.010416667F);

            int cursorPos = this.textInputUtil.getCursorPos();
            int selectionPos = this.textInputUtil.getSelectionPos();

            if (signUp.active()) {
                var properties = tile.getTextHolder(0).getGUIRenderTextProperties();
                TextUtil.renderGuiLine(properties, this.messages[0][0], font, graphics,
                        cursorPos, selectionPos, this.textHolderIndex == 0, blink, -10, font.lineHeight);
            }
            if (signDown.active()) {
                poseStack.translate(-3 * o[1], 0, 0);
                var properties = tile.getTextHolder(1).getGUIRenderTextProperties();
                TextUtil.renderGuiLine(properties, this.messages[1][0], font, graphics,
                        cursorPos, selectionPos, this.textHolderIndex == 1, blink, 48 - 10, font.lineHeight);
            }
        }

        poseStack.popPose();
        Lighting.setupFor3DItems();
    }

    private void renderSign(PoseStack poseStack, ModelBlockRenderer renderer, MultiBufferSource bufferSource, SignPostBlockTile.Sign sign, boolean leftDown) {
        if (sign.active()) {

            poseStack.pushPose();

            if (!leftDown) {
                poseStack.mulPose(RotHlpr.YN180);
                poseStack.translate(0, 0, -0.55);
            } else {
                poseStack.translate(0, 0, -0.3);

            }
            poseStack.translate(-0.5, 0, 0);

            renderer.renderModel(poseStack.last(),
                    bufferSource.getBuffer(RenderType.cutout()),
                    null,
                    MODELS.get(sign.woodType()),
                    1.0F, 1.0F, 1.0F,
                    LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);

            poseStack.popPose();
        }
    }
}