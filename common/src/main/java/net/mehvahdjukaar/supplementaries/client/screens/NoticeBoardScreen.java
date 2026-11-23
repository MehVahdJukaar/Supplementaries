package net.mehvahdjukaar.supplementaries.client.screens;

import com.mojang.blaze3d.platform.Lighting;
import net.mehvahdjukaar.moonlight.api.client.util.LOD;
import net.mehvahdjukaar.moonlight.api.client.gui.QuickPictureInPicture;
import net.mehvahdjukaar.supplementaries.client.renderers.tiles.NoticeBoardBlockTileRenderer;
import net.mehvahdjukaar.supplementaries.common.block.tiles.NoticeBoardBlockTile;
import net.mehvahdjukaar.supplementaries.common.inventories.NoticeBoardContainerMenu;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CyclingSlotBackground;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.MapRenderer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.player.Inventory;


public class NoticeBoardScreen extends AbstractContainerScreen<NoticeBoardContainerMenu> {

    private final NoticeBoardBlockTile tile;
    private final CyclingSlotBackground slotBG = new CyclingSlotBackground(0);
    private final NoticeBoardBlockTileRenderer.State content = new NoticeBoardBlockTileRenderer.State();

    public NoticeBoardScreen(NoticeBoardContainerMenu container, Inventory inventory, Component text) {
        super(container, inventory, text, 176, 166);
        this.tile = container.getContainer();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int x, int y, float partialTicks) {
        super.extractBackground(graphics, x, y, partialTicks);
        graphics.blit(RenderPipelines.GUI_TEXTURED, ModTextures.NOTICE_BOARD_GUI_TEXTURE, leftPos, this.topPos, 0, 0,
                this.imageWidth, this.imageHeight, 256, 256);
        this.slotBG.extractRenderState(this.menu, graphics, partialTicks, this.leftPos, this.topPos);
        var stack = tile.getDisplayedItem();
        if (!stack.isEmpty()) {

            graphics.blit(RenderPipelines.GUI_TEXTURED, ModTextures.NOTICE_BOARD_GUI_TEXTURE, this.leftPos + 88, this.topPos + 13,
                    this.imageWidth, 0, 48, 56, 256, 256);

            MapRenderer mr = this.minecraft.getMapRenderer();
            NoticeBoardBlockTileRenderer.extractNoticeBoardContent(content, mr, font, minecraft.getItemModelResolver(),
                    tile, LightCoordsUtil.FULL_BRIGHT, stack, Direction.UP, LOD.MAX);

            int cx = this.leftPos + 112;
            int cy = this.topPos + 41;
            float scale = 64;
            if (stack.has(DataComponents.MAP_ID)) {
                scale *= 15 / 16F;
            }
            QuickPictureInPicture.submit(graphics, cx - 32, cy - 32, cx + 32, cy + 32, scale, Lighting.Entry.ITEMS_FLAT,
                    (poseStack, collector) -> {
                        //todo: verify ingame. z gets flipped and squashed
                        poseStack.scale(1, 1, -1 / 64f);
                        NoticeBoardBlockTileRenderer.submitNoticeBoardContent(content, mr, font, poseStack, collector,
                                OverlayTexture.NO_OVERLAY);
                    });
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.isEscape()) {
            this.minecraft.player.closeContainer();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        this.slotBG.tick(ModTextures.NOTICE_BOARD_SLOT_ICONS);
    }

}