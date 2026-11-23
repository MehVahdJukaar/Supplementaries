package net.mehvahdjukaar.supplementaries.client.screens;


import com.mojang.blaze3d.platform.Lighting;
import net.mehvahdjukaar.moonlight.api.client.util.RenderUtil;
import net.mehvahdjukaar.moonlight.api.client.util.RotHlpr;
import net.mehvahdjukaar.moonlight.api.client.util.TextUtil;
import net.mehvahdjukaar.moonlight.api.client.gui.QuickPictureInPicture;
import net.mehvahdjukaar.supplementaries.client.renderers.tiles.DoormatBlockTileRenderer;
import net.mehvahdjukaar.supplementaries.common.block.blocks.DoormatBlock;
import net.mehvahdjukaar.supplementaries.common.block.tiles.DoormatBlockTile;
import net.minecraft.util.CommonColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

public class DoormatScreen extends TextHolderEditScreen<DoormatBlockTile> {

    private final BlockState state;

    private DoormatScreen(DoormatBlockTile tile) {
        super(tile, Component.translatable("gui.supplementaries.doormat.edit"));
        this.state = this.tile.getBlockState().getBlock().defaultBlockState().setValue(DoormatBlock.FACING, Direction.EAST);
    }

    public static void open(DoormatBlockTile tile) {
        Minecraft.getInstance().setScreen(new DoormatScreen(tile));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {

        super.extractRenderState(graphics, mouseX, mouseY, partialTicks);

        graphics.centeredText(this.font, this.title, this.width / 2, 40, CommonColors.WHITE);

        int cx = width / 2;
        int cy = 117;
        float scale = 93.75F;

        // renders sign
        QuickPictureInPicture.submit(graphics, cx - 94, cy - 94, cx + 94, cy + 94, scale, Lighting.Entry.ITEMS_FLAT,
                (poseStack, collector) -> {
                    poseStack.mulPose(RotHlpr.Y90);
                    poseStack.translate(0, -0.5, -0.5);
                    poseStack.mulPose(RotHlpr.Z90);

                    RenderUtil.submitBlockModel(poseStack, collector, RenderUtil.getBlockModel(state), null, null, state,
                            RandomSource.create(), true, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
                });


        //renders text
        boolean blink = this.updateCounter / 6 % 2 == 0;

        var pose = graphics.pose();
        pose.pushMatrix();
        pose.translate(cx, cy - scale * (0.0625f - 2 * 0.010416667F));
        pose.scale(scale * 0.010416667f);

        TextUtil.renderGuiText(this.tile.textHolder.getGUIRenderTextProperties(),
                this.messages[textHolderIndex], this.font, graphics,
                this.textInputUtil.getCursorPos(), this.textInputUtil.getSelectionPos(),
                this.lineIndex, blink, DoormatBlockTileRenderer.LINE_SEPARATION);

        pose.popMatrix();
    }
}
