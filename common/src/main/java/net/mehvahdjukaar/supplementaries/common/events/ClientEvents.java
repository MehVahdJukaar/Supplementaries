package net.mehvahdjukaar.supplementaries.common.events;

import com.mojang.blaze3d.platform.NativeImage;
import net.mehvahdjukaar.moonlight.api.client.texture_renderer.DynamicTextureRenderer;
import net.mehvahdjukaar.moonlight.api.client.texture_renderer.RenderableDynamicTexture;
import net.mehvahdjukaar.moonlight.api.item.additional_placements.AdditionalItemPlacementsAPI;
import net.mehvahdjukaar.moonlight.api.misc.EventCalled;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.mehvahdjukaar.supplementaries.client.MobHeadShadersManager;
import net.mehvahdjukaar.supplementaries.client.cannon.CannonController;
import net.mehvahdjukaar.supplementaries.common.block.tiles.CannonBlockTile;
import net.mehvahdjukaar.supplementaries.client.hud.SelectableContainerItemHud;
import net.mehvahdjukaar.supplementaries.client.renderers.entities.funny.PickleData;
import net.mehvahdjukaar.supplementaries.client.renderers.CapturedMobCache;
import net.mehvahdjukaar.supplementaries.client.screens.ConfigButton;
import net.mehvahdjukaar.supplementaries.client.screens.WelcomeMessageScreen;
import net.mehvahdjukaar.supplementaries.common.block.blocks.AbstractRopeBlock;
import net.mehvahdjukaar.supplementaries.common.entities.IPartyCreeper;
import net.mehvahdjukaar.supplementaries.common.entities.IQuiverEntity;
import net.mehvahdjukaar.supplementaries.common.events.overrides.InteractEventsHandler;
import net.mehvahdjukaar.supplementaries.common.events.overrides.SuppAdditionalPlacement;
import net.mehvahdjukaar.supplementaries.common.misc.map_data.MapTintColorsClient;
import net.mehvahdjukaar.supplementaries.common.misc.map_data.MapTintColorsHandler;
import net.mehvahdjukaar.supplementaries.common.network.SyncEquippedQuiverPacket;
import net.mehvahdjukaar.supplementaries.common.network.SyncPartyCreeperPacket;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.minecraft.ChatFormatting;
import com.mojang.blaze3d.platform.Lighting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Random;
import java.util.function.Consumer;


public class ClientEvents {

    protected static final MutableComponent PLACEABLE_TOOLTIP = Component.translatable("message.supplementaries.placeable")
            .withStyle(ChatFormatting.DARK_GRAY).withStyle(ChatFormatting.ITALIC);
    private static boolean isOnRope;
    private static double wobble; // from 0 to 1
    private static boolean preventShiftTillNextKeyUp = false;

    @EventCalled
    public static void onItemTooltip(ItemStack itemStack, Item.TooltipContext tooltipContext, TooltipFlag tooltipFlag, List<Component> components) {
        if (ClientConfigs.General.TOOLTIP_HINTS.get()) {
            InteractEventsHandler.addOverrideTooltips(itemStack, tooltipFlag, components);
        }

        if (ClientConfigs.General.PLACEABLE_TOOLTIP.get()) {
            if (AdditionalItemPlacementsAPI.getBehavior(itemStack.getItem()) instanceof SuppAdditionalPlacement) {
                components.add(PLACEABLE_TOOLTIP);
            }
        }

    }

    @EventCalled
    public static void addConfigButton(Screen screen, List<? extends GuiEventListener> listeners,
                                       Consumer<AbstractWidget> adder, Consumer<AbstractWidget> remover) {
        if (ClientConfigs.General.CONFIG_BUTTON.get()) {
            ConfigButton.setupConfigButton(screen, listeners, adder, remover);
        }
    }

    @EventCalled
    public static void onFirstScreen(Screen screen) {
        Screen newScreen = screen;
        //fires on first draw screen. config will be set after that
        if (CompatHandler.OPTIFINE) {
            boolean disabled = ClientConfigs.General.NO_OPTIFINE_WARN.get();
            if (new Random().nextFloat() < 0.05f) { //screw OF users :P
                //ClientConfigs.disableOfWarn(false);
                disabled = !disabled;
            }
            if (!disabled) newScreen = WelcomeMessageScreen.createOptifine(newScreen);
        }
        newScreen = WelcomeMessageScreen.setup(newScreen);
        if (!ClientConfigs.General.NO_INCOMPATIBLE_MODS.get() && WelcomeMessageScreen.hasIncompat() && !PlatHelper.isDev()) {
            newScreen = WelcomeMessageScreen.createIncompatibleMods(newScreen);
        }
        if (newScreen != screen) Minecraft.getInstance().setScreen(newScreen);

    }

    @EventCalled()
    public static boolean onMouseScrolled(double dy) {
        if (SelectableContainerItemHud.getInstance().onMouseScrolled(dy)) {
            return true;
        }
        if (CannonController.onMouseScrolled(dy)) {
            return true;
        }

        return false;
    }

    public static RenderableDynamicTexture requestFlatItemTexture(Identifier id, Item item, int size, @Nullable Consumer<NativeImage> postProcessing, boolean updateEachFrame) {
        return DynamicTextureRenderer.requestTexture(id, size, (t) -> {
            DynamicTextureRenderer.drawAsInGUI(t, (pose, collector) -> {
                Minecraft mc = Minecraft.getInstance();
                ItemStackRenderState itemState = new ItemStackRenderState();
                mc.getItemModelResolver().updateForTopItem(itemState, item.getDefaultInstance(), ItemDisplayContext.GUI, mc.level, mc.player, 0);
                mc.gameRenderer.getLighting().setupFor(itemState.usesBlockLight() ? Lighting.Entry.ITEMS_3D : Lighting.Entry.ITEMS_FLAT);
                pose.translate(8, 8, 0);
                pose.scale(16 / 18f, 16 / 18f, 1);
                pose.scale(16, -16, 16);
                itemState.submit(pose, collector, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
            });
            if (postProcessing != null) {
                t.download();
                NativeImage img = t.getPixels();
                postProcessing.accept(img);
                t.upload();
            }

        }, updateEachFrame);
    }

    @EventCalled
    public static void onClientTick(Minecraft minecraft) {
        if (minecraft.isPaused() || minecraft.level == null) return;

        CapturedMobCache.tickCrystal();

        Player p = minecraft.player;
        if (p == null) return;

        checkIfOnRope(p);
        MobHeadShadersManager.INSTANCE.applyMobHeadShaders(p, minecraft);
        CannonController.onClientTick(minecraft);
    }

    @EventCalled
    public static void onDisconnect() {
        PickleData.onPlayerLogOff();
        CapturedMobCache.clear();
        MapTintColorsClient.clearColorCache();
        MapTintColorsHandler.clearIdCache();
    }

    public static double getRopeWobble(double partialTicks) {
        Player p = Minecraft.getInstance().player;
        if (p != null && !Minecraft.getInstance().isPaused() && !p.isSpectator()) {
            if (isOnRope || wobble != 0) {
                double period = ClientConfigs.Blocks.ROPE_WOBBLE_PERIOD.get();
                double newWobble = (((p.tickCount + partialTicks) / period) % 1);
                if (!isOnRope && newWobble < wobble) {
                    wobble = 0;
                } else {
                    wobble = newWobble;
                }
                return Mth.sin((float) (wobble * 2 * Math.PI)) * ClientConfigs.Blocks.ROPE_WOBBLE_AMPLITUDE.get();
            }
        }
        return 0;
    }

    //TODO: this isnt ideal. Improve

    private static void checkIfOnRope(Player p) {
        BlockState state = p.getBlockStateOn();
        isOnRope = (p.getX() != p.xOld || p.getZ() != p.zOld) && state.getBlock() instanceof AbstractRopeBlock rb && !rb.hasConnection(Direction.UP, state) &&
                (p.getY() + 500) % 1 >= AbstractRopeBlock.COLLISION_SHAPE.max(Direction.Axis.Y);
    }

    public static void onEntityLoad(Entity entity, Level clientLevel) {
        if (entity instanceof AbstractSkeleton && entity instanceof IQuiverEntity q) {
            //ask server to send quiver data
            NetworkHelper.sendToServer(new SyncEquippedQuiverPacket(entity, q));
        }
        if (entity instanceof IPartyCreeper && entity instanceof Creeper c) {
            NetworkHelper.sendToServer(new SyncPartyCreeperPacket(c));
        }
    }

    public static boolean cancelKeyPress(int key, int scancode, int action, int modifiers) {
        if (Minecraft.getInstance().level == null) return false;
        return SelectableContainerItemHud.getInstance().onKeyPressed(key, action, modifiers) ||
                CannonController.onEarlyKeyPress(key, scancode, action, modifiers);
    }

    public static void modifyInputUpdate(ClientInput instance, LocalPlayer player) {
        if (CannonController.isActive()) {
            CannonController.onInputUpdate(instance);
            preventShiftTillNextKeyUp = true;
        } else if (CannonBlockTile.riddenBy(player) != null) {
            Input keys = instance.keyPresses;
            instance.keyPresses = new Input(false, false, false, false, false, false, keys.sprint());
            instance.moveVector = Vec2.ZERO;
            preventShiftTillNextKeyUp = true;
        } else if (preventShiftTillNextKeyUp) {
            Input keys = instance.keyPresses;

            if (!keys.shift()) {
                preventShiftTillNextKeyUp = false;
            } else {
                instance.keyPresses = new Input(keys.forward(), keys.backward(), keys.left(), keys.right(),
                        keys.jump(), false, keys.sprint());
            }
        }
    }


}
