package net.mehvahdjukaar.supplementaries.client.renderers;

import com.mojang.blaze3d.platform.Lighting;
import net.mehvahdjukaar.moonlight.api.client.LoomItemRenderer;
import net.mehvahdjukaar.moonlight.api.client.gui.QuickPictureInPicture;
import net.mehvahdjukaar.moonlight.api.client.util.RotHlpr;
import net.mehvahdjukaar.supplementaries.client.ModMaterials;
import net.mehvahdjukaar.supplementaries.client.renderers.tiles.FlagBlockTileRenderer;
import net.mehvahdjukaar.supplementaries.common.items.FlagItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.Holder;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import org.jetbrains.annotations.Nullable;

public class FlagLoomRenderer implements LoomItemRenderer {

    public static final FlagLoomRenderer INSTANCE = new FlagLoomRenderer();

    private static final int FACE_WIDTH = 24;
    private static final int FACE_HEIGHT = 16;

    private static final int ICON_X = 1;
    private static final int ICON_Y = 3;
    private static final int ICON_WIDTH = 12;
    private static final int ICON_HEIGHT = 8;

    @Override
    public boolean render(GuiGraphicsExtractor graphics, ItemStack bannerSlotStack, ItemStack result,
                          @Nullable BannerPatternLayers patterns, int leftPos, int topPos, float partialTicks) {
        if (patterns == null || !(bannerSlotStack.getItem() instanceof FlagItem flag)) return true;

        var sprites = Minecraft.getInstance().getAtlasManager();
        int cx = leftPos + 139 + 12;
        int cy = topPos + 52 - 12;
        QuickPictureInPicture.submit(graphics, cx - 24, cy - 24, cx + 24, cy + 24, 24, Lighting.Entry.ITEMS_FLAT,
                (pose, collector) -> {
                    pose.translate(0, 0, 0.5D);
                    pose.mulPose(RotHlpr.Y90);
                    pose.mulPose(RotHlpr.X90);
                    pose.scale(1.125f, 1.125F, 1.125F);
                    pose.translate(-1, -0.5, -1.1875);

                    FlagBlockTileRenderer.submitPatterns(sprites, pose, collector, patterns, LightCoordsUtil.FULL_BRIGHT, flag.getColor());
                });
        return true;
    }

    @Override
    public boolean renderPatternIcon(GuiGraphicsExtractor graphics, ItemStack bannerSlotStack,
                                     Holder<BannerPattern> pattern, int x, int y) {
        var pose = graphics.pose();
        pose.pushMatrix();
        float cx = x + ICON_X + ICON_WIDTH / 2f;
        float cy = y + ICON_Y + ICON_HEIGHT / 2f;
        pose.translate(cx, cy);
        pose.rotate(Mth.HALF_PI);
        pose.translate(-cx, -cy);
        blitFace(graphics, ModMaterials.FLAG_BASE_MATERIAL, DyeColor.GRAY, x, y);
        blitFace(graphics, ModMaterials.FLAG_MATERIALS.apply(pattern.value()), DyeColor.WHITE, x, y);
        pose.popMatrix();
        return true;
    }

    private static void blitFace(GuiGraphicsExtractor graphics, SpriteId material, DyeColor color, int x, int y) {
        TextureAtlasSprite sprite = Minecraft.getInstance().getAtlasManager().get(material);
        //same as RenderUtil.blitSpriteSection but tinted
        var c = sprite.contents();
        int width = (int) (c.width() / (sprite.getU1() - sprite.getU0()));
        int height = (int) (c.height() / (sprite.getV1() - sprite.getV0()));
        graphics.blit(RenderPipelines.GUI_TEXTURED, sprite.atlasLocation(), x + ICON_X, y + ICON_Y,
                sprite.getU(0) * width, sprite.getV(0) * height, ICON_WIDTH, ICON_HEIGHT, FACE_WIDTH, FACE_HEIGHT,
                width, height, color.getTextureDiffuseColor());
    }
}
