package net.mehvahdjukaar.supplementaries.client.renderers.tiles;

import com.mojang.blaze3d.vertex.PoseStack;
import net.mehvahdjukaar.moonlight.api.client.util.LOD;
import net.mehvahdjukaar.moonlight.api.client.util.RotHlpr;
import net.mehvahdjukaar.moonlight.api.client.util.TextUtil;
import net.mehvahdjukaar.moonlight.api.client.util.VertexUtil;
import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.mehvahdjukaar.moonlight.api.util.math.ColorUtils;
import net.mehvahdjukaar.supplementaries.client.TextUtils;
import net.mehvahdjukaar.supplementaries.common.block.tiles.NoticeBoardBlockTile;
import net.mehvahdjukaar.supplementaries.common.network.ServerBoundRequestMapDataPacket;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.ExposureCompatClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MapRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.server.network.Filterable;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;


public class NoticeBoardBlockTileRenderer implements BlockEntityRenderer<NoticeBoardBlockTile, NoticeBoardBlockTileRenderer.State> {
    private static final float PAPER_X_MARGIN = 0.1875f;
    private static final float PAPER_Y_MARGIN = 0.125f;
    private final ItemModelResolver itemModelResolver;
    private final MapRenderer mapRenderer;
    private final Font font;

    public NoticeBoardBlockTileRenderer(BlockEntityRendererProvider.Context context) {
        Minecraft minecraft = Minecraft.getInstance();
        itemModelResolver = context.itemModelResolver();
        mapRenderer = minecraft.getMapRenderer();
        font = context.font();
    }

    public enum Special {

        NONE, BEE_MOVIE, CREDITS
    }

    public static class State extends BlockEntityRenderState {
        public boolean visible;
        public int yaw;
        public int frontLight;
        public Direction dir = Direction.NORTH;

        public final MapRenderState map = new MapRenderState();
        public boolean hasMap;
        @Nullable
        public Identifier picture;
        public Special special = Special.NONE;
        @Nullable
        public List<FormattedCharSequence> lines;
        public float fontScale;
        public boolean missingno;
        @Nullable
        public TextUtil.RenderProperties textProperties;
        @Nullable
        public SpriteId pattern;
        public int patternColor;
        public final ItemStackRenderState item = new ItemStackRenderState();
    }

    public static void extractNoticeBoardContent(State state, MapRenderer mapRenderer, Font font, ItemModelResolver itemModelResolver,
                                                 NoticeBoardBlockTile tile, int frontLight, ItemStack stack, Direction dir,
                                                 LOD lod) {
        state.hasMap = false;
        state.picture = null;
        state.special = Special.NONE;
        state.lines = null;
        state.pattern = null;
        state.item.clear();
        state.dir = dir;

        if (tile.isGlowing()) frontLight = LightCoordsUtil.FULL_BRIGHT;
        state.frontLight = frontLight;

        //render map
        if (stack.has(DataComponents.MAP_ID)) {
            extractMap(mapRenderer, tile, state, stack);
            return;
        }
        if (CompatHandler.EXPOSURE) {
            Identifier text = ExposureCompatClient.getPictureTextureForRenderer(stack, tile.getPageIndex());
            if (text != null) {
                state.picture = text;
                return;
            }
        }

        //render book
        Filterable<String> text = tile.getText();
        if (text != null) {
            if (!lod.isNearMed()) {
                return;
            }
            //state.lines = tile.getCachedLines();
            extractText(font, tile, state, frontLight, dir, lod, text);
            return;
        }
        SpriteId pattern = tile.getCachedPattern();
        if (pattern != null) {
            state.pattern = pattern;
            state.patternColor = tile.getDyeColor().getTextColor();
        } else if (!tile.isNormalItem()) {
            itemModelResolver.updateForTopItem(state.item, stack, ItemDisplayContext.FIXED, tile.getLevel(), null, 0);
        }
    }

    public static void submitNoticeBoardContent(State state, MapRenderer mapRenderer, Font font, PoseStack poseStack,
                                                SubmitNodeCollector collector, int overlay) {
        int frontLight = state.frontLight;
        if (state.hasMap) {
            poseStack.pushPose();
            poseStack.translate(0, 0, 0.008);
            //poseStack.mulPose(RotHlpr.Z180);
            //poseStack.scale(0.0078125F, 0.0078125F, -0.0078125F);
            poseStack.scale(0.0078125F, -0.0078125F, -0.0078125F);
            poseStack.translate(-64.0D, -64.0D, 0.0D);
            mapRenderer.render(state.map, poseStack, collector, true, frontLight);
            poseStack.popPose();
        } else if (state.picture != null) {
            submitPicture(poseStack, collector, frontLight, state.picture);
        } else if (state.special != Special.NONE) {
            poseStack.pushPose();
            poseStack.translate(0, 0.5, 0.008);

            float d0 = ColorUtils.getShading(state.dir.step());
            if (state.special == Special.BEE_MOVIE) {
                TextUtils.submitBeeMovie(poseStack, collector, frontLight, font, d0);
            } else {
                TextUtils.submitCredits(poseStack, collector, frontLight, font, d0);
            }
            poseStack.popPose();
        } else if (state.lines != null) {
            submitText(font, state, poseStack, collector);
        } else if (state.pattern != null) {
            submitBannerPattern(state.patternColor, poseStack, collector, frontLight, state.pattern);
        } else if (!state.item.isEmpty()) {
            poseStack.translate(0, 0, 0.015625 + 0.00005);
            poseStack.scale(-0.5f, 0.5f, -0.5f);
            state.item.submit(poseStack, collector, frontLight, overlay, 0);
        }
    }

    private static void submitPicture(PoseStack poseStack, SubmitNodeCollector collector, int frontLight, Identifier text) {
        int lu = VertexUtil.lightU(frontLight);
        int lv = VertexUtil.lightV(frontLight);
        poseStack.pushPose();
        poseStack.translate(0, 0, 0.008f);
        collector.submitCustomGeometry(poseStack, RenderTypes.text(text), (pose, builder) -> {
            PoseStack ps = new PoseStack();
            ps.last().set(pose);
            VertexUtil.addQuad(builder, ps, -0.5f, -0.5f, 0.5f, 0.5f,
                    1, 0, 0, 1, 255, 255, 255, 255, lu, lv);
        });
        poseStack.popPose();
    }

    private static void submitBannerPattern(int i, PoseStack poseStack, SubmitNodeCollector collector, int frontLight, SpriteId pattern) {
        // var atlas = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(pattern.atlasLocation());
        // TextureAtlasSprite s = atlas.getSprite(pattern.texture());
        // if (s == null) return;
        TextureAtlasSprite sprite = Minecraft.getInstance().getAtlasManager().get(pattern);
        float scale = 0.5f;//so its more similar to text. idk why its needed
        int b = (int) (scale * (ARGB.blue(i)));
        int g = (int) (scale * (ARGB.green(i)));
        int r = (int) (scale * (ARGB.red(i)));
        int lu = VertexUtil.lightU(frontLight);
        int lv = VertexUtil.lightV(frontLight);
        poseStack.pushPose();
        poseStack.translate(0, 0, 0.008f);
        collector.submitCustomGeometry(poseStack, RenderTypes.bannerPattern(sprite.atlasLocation()), (pose, buffer) -> {
            PoseStack ps = new PoseStack();
            ps.last().set(pose);
            VertexUtil.addQuad(sprite.wrap(buffer), ps, -0.4375F, -0.4375F, 0.4375F, 0.4375F,
                    0.15625f, 0.0625f, 0.5f + 0.09375f, 1 - 0.0625f, r, g, b, 255, lu, lv);
        });
        poseStack.popPose();
    }

    private static void extractText(Font font, NoticeBoardBlockTile tile, State state, int frontLight, Direction dir, LOD lod, Filterable<String> text) {
        if (MiscUtils.getFestivity().isAprilsFool()) {
            state.special = Special.BEE_MOVIE;
            return;
        }

        String bookName = tile.getItem(0).getHoverName().getString().toLowerCase(Locale.ROOT);
        if (bookName.equals("credits")) {
            state.special = Special.CREDITS;
            return;
        }
        String page = text.get(Minecraft.getInstance().isTextFilteringEnabled());
        var textProperties = tile.getTextHolder()
                .computeRenderProperties(frontLight, dir.step(), lod::isVeryNear);

        if (tile.needsVisualUpdate()) {
            updateAndCacheLines(font, tile, page, textProperties);
        }
        state.lines = tile.getCachedLines();
        state.textProperties = textProperties;
        state.fontScale = tile.getFontScale();
        state.missingno = bookName.equals("missingno");
    }

    private static void submitText(Font font, State state, PoseStack poseStack, SubmitNodeCollector collector) {
        poseStack.pushPose();
        poseStack.translate(0, 0.5, 0.008);

        List<FormattedCharSequence> rendererLines = state.lines;
        TextUtil.RenderProperties textProperties = state.textProperties;


        float scale = state.fontScale;
        poseStack.scale(scale, -scale, scale);
        int numberOfLines = rendererLines.size();
        boolean centered = ClientConfigs.Blocks.NOTICE_BOARD_CENTERED_TEXT.get();

        //maybe use texture renderer for this so we can use shading (not just block shade)

        for (int lin = 0; lin < numberOfLines; ++lin) {
            FormattedCharSequence str = rendererLines.get(lin);
            //border offsets. always add 0.5 to center properly
            float dx = centered ? (-font.width(str) / 2f) + 0.5f : -(0.5f - PAPER_X_MARGIN) / scale;
            float dy = (((1f / scale) - (8 * numberOfLines)) / 2f) + 0.5f;
            if (state.missingno) {
                collector.submitText(poseStack, dx, dy + 8 * lin, FormattedCharSequence.forward("\u00a7ka", Style.EMPTY),
                        false, Font.DisplayMode.NORMAL, state.frontLight, textProperties.textColor(), 0, 0);
            } else {
                if (textProperties.outline()) {
                    collector.submitText(poseStack, dx, dy + 8 * lin, str, false, Font.DisplayMode.NORMAL,
                            textProperties.light(), textProperties.textColor(), 0, textProperties.darkenedColor());
                } else {
                    collector.submitText(poseStack, dx, dy + 8 * lin, str, false, Font.DisplayMode.NORMAL,
                            textProperties.light(), textProperties.darkenedColor(), 0, 0);
                }
            }
        }
        //cant use because aligned to left & missingno thing
        //TextUtil.renderAllLines(rendererLines.toArray(FormattedCharSequence[]::new),8, font,
        //        poseStack, buffer, textProperties);

        poseStack.popPose();
    }

    private static void extractMap(MapRenderer mapRenderer, NoticeBoardBlockTile tile, State state, ItemStack stack) {
        MapId mapId = stack.get(DataComponents.MAP_ID);
        MapItemSavedData mapData = MapItem.getSavedData(mapId, tile.getLevel());
        if (mapData != null) {
            mapRenderer.extractRenderState(mapId, mapData, state.map);
            state.hasMap = true;
        } else {
            //request map data from server
            Player player = Minecraft.getInstance().player;
            NetworkHelper.sendToServer(new ServerBoundRequestMapDataPacket(tile.getBlockPos(), player.getUUID()));
        }
    }

    private static void updateAndCacheLines(Font font, NoticeBoardBlockTile tile, String page, TextUtil.RenderProperties textProperties) {
        float paperWidth = 1 - (2 * PAPER_X_MARGIN);
        float paperHeight = 1 - (2 * PAPER_Y_MARGIN);
        FormattedText text = TextUtil.parseText(page, tile.getLevel().registryAccess());
        if (text instanceof MutableComponent mc) {
            text = mc.setStyle(textProperties.style());
        } else {
            text = Component.literal(page).setStyle(textProperties.style());
        }
        var p = TextUtil.fitLinesToBox(font,
                text, paperWidth, paperHeight);
        tile.setFontScale(p.getSecond());
        tile.setCachedPageLines(p.getFirst());
    }

    public int getFrontLight(Level world, BlockPos pos, Direction dir) {
        return LevelRenderer.getLightCoords((BlockAndTintGetter) world, pos.relative(dir));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(NoticeBoardBlockTile tile, State state, float partialTicks, Vec3 cameraPos,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTicks, cameraPos, breakProgress);
        state.visible = false;
        if (tile.shouldSkipTileRenderer()) return;

        Level level = tile.getLevel();
        if (level == null) return;

        ItemStack stack = tile.getDisplayedItem();
        if (stack.isEmpty()) return;

        Direction dir = tile.getDirection();
        LOD lod = LOD.at(tile);
        if (lod.isPlaneCulled(dir, 0, 0)) return;

        state.visible = true;
        state.yaw = (int) -dir.toYRot();
        int frontLight = this.getFrontLight(level, tile.getBlockPos(), dir);

        extractNoticeBoardContent(state, mapRenderer, font, itemModelResolver, tile, frontLight, stack, dir, lod);
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.visible) return;

        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);
        poseStack.mulPose(RotHlpr.rot(state.yaw));
        poseStack.translate(0, 0, 0.5);


        submitNoticeBoardContent(state, mapRenderer, font, poseStack, collector, OverlayTexture.NO_OVERLAY);


        poseStack.popPose();
    }

}
