package net.mehvahdjukaar.supplementaries.client.screens;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import net.mehvahdjukaar.moonlight.api.client.util.RenderUtil;
import net.mehvahdjukaar.moonlight.api.client.util.RotHlpr;
import net.mehvahdjukaar.moonlight.api.client.util.TextUtil;
import net.mehvahdjukaar.moonlight.api.client.gui.QuickPictureInPicture;
import net.mehvahdjukaar.supplementaries.common.block.tiles.SignPostBlockTile;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.FramedBlocksCompat;
import net.minecraft.util.CommonColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.RandomSource;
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
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTicks);
        graphics.centeredText(this.font, this.title, this.width / 2, 40, CommonColors.WHITE);
        int cx = this.width / 2;
        int cy = 123;
        float scale = 93.75F;

        var signUp = tile.getSignUp();
        var signDown = tile.getSignDown();
        boolean leftUp = signUp.left();
        boolean leftDown = signDown.left();

        int[] o = new int[2];
        o[0] = leftUp ? 1 : -1;
        o[1] = leftDown ? 1 : -1;

        //render signs

        boolean blink = this.updateCounter / 6 % 2 == 0;

        QuickPictureInPicture.submit(graphics, cx - 120, cy - 94, cx + 120, cy + 94, scale, Lighting.Entry.ITEMS_FLAT,
                (poseStack, collector) -> {
                    poseStack.pushPose();
                    renderSign(poseStack, collector, signUp, leftUp);

                    poseStack.translate(0, -0.5, 0);
                    renderSign(poseStack, collector, signDown, leftDown);

                    poseStack.popPose();

                    //render fence
                    poseStack.translate(-0.5, -0.5, -0.5);
                    BlockState fence = this.tile.getHeldBlock();
                    if (CompatHandler.FRAMEDBLOCKS && tile.isFramed()) fence = FramedBlocksCompat.getFramedFence();
                    if (fence != null) {
                        RenderUtil.submitBlockModel(poseStack, collector, RenderUtil.getBlockModel(fence), null, null, fence,
                                RandomSource.create(), true, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
                    }
                });

        //renders text

        if (signUp.active() || signDown.active()) {
            var pose = graphics.pose();
            pose.pushMatrix();
            float textScale = scale * 0.010416667f;
            pose.translate(cx - 3 * textScale * o[0], cy - scale * 0.21875f);
            pose.scale(textScale);

            int cursorPos = this.textInputUtil.getCursorPos();
            int selectionPos = this.textInputUtil.getSelectionPos();

            if (signUp.active()) {
                var properties = tile.getTextHolder(0).getGUIRenderTextProperties();
                TextUtil.renderGuiLine(properties, this.messages[0][0], font, graphics,
                        cursorPos, selectionPos, this.textHolderIndex == 0, blink, -10, font.lineHeight);
            }
            if (signDown.active()) {
                pose.translate(-3 * o[1], 0);
                var properties = tile.getTextHolder(1).getGUIRenderTextProperties();
                TextUtil.renderGuiLine(properties, this.messages[1][0], font, graphics,
                        cursorPos, selectionPos, this.textHolderIndex == 1, blink, 48 - 10, font.lineHeight);
            }
            pose.popMatrix();
        }
    }

    private void renderSign(PoseStack poseStack, SubmitNodeCollector collector, SignPostBlockTile.Sign sign, boolean leftDown) {
        if (sign.active()) {

            poseStack.pushPose();

            if (!leftDown) {
                poseStack.mulPose(RotHlpr.YN180);
                poseStack.translate(0, 0, -0.55);
            } else {
                poseStack.translate(0, 0, -0.3);

            }
            poseStack.translate(-0.5, 0, 0);

            RenderUtil.submitBlockModel(poseStack, collector, MODELS.get(sign.woodType()), null, null, null,
                    RandomSource.create(), true, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);

            poseStack.popPose();
        }
    }
}
