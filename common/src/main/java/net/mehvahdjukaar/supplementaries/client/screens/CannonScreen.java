package net.mehvahdjukaar.supplementaries.client.screens;


import net.mehvahdjukaar.moonlight.api.util.math.EntityAngles;
import net.mehvahdjukaar.supplementaries.client.cannon.CannonController;
import net.mehvahdjukaar.supplementaries.common.block.blocks.CannonBlock;
import net.mehvahdjukaar.supplementaries.common.block.tiles.CannonBlockTile;
import net.mehvahdjukaar.supplementaries.common.inventories.CannonContainerMenu;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.util.CommonColors;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;

public class CannonScreen extends AbstractContainerScreen<CannonContainerMenu> implements ContainerListener {


    private NumberEditBox pitchSelector;
    private NumberEditBox yawSelector;
    private PowerSelectorWidget powerSelector;

    public CannonScreen(CannonContainerMenu menu, Inventory inventory, Component text) {
        super(menu, inventory, text, 176, 166);
    }

    @Override
    public void init() {
        super.init();

        this.titleLabelX = 8;
        int i = this.leftPos;
        int j = this.topPos;
        CannonBlockTile cannon = this.menu.cannon;
        boolean manActive = cannon.canManeuverFromGUI(Minecraft.getInstance().player);
        ManeuverButton maneuver = new ManeuverButton(i + 154, j + 10 + 6, manActive);
        this.addRenderableWidget(maneuver);
        Quaternionf rot = cannon.getLocalOrientation(1);
        EntityAngles eulerAngles = EntityAngles.fromQuaternion(rot);
        this.yawSelector = this.addRenderableWidget(new NumberEditBox(this.font, i + 144, j + 49 + 6, 18, 10));
        this.yawSelector.setNumber(eulerAngles.yaw());
        this.pitchSelector = this.addRenderableWidget(new NumberEditBox(this.font, i + 144, j + 29 + 6, 18, 10));
        this.pitchSelector.setNumber(eulerAngles.pitch());

        this.powerSelector = this.addRenderableWidget(new PowerSelectorWidget(i + 18, j + 24, CannonBlock.MAX_POWER_LEVELS));
        this.powerSelector.power = cannon.getPowerLevel();
        this.menu.addSlotListener(this);
    }

    private void onManeuverPressed(Button button) {
        if (button.active) {
            CannonController.startControlling(this.menu.cannon);
            //dont sync cannon and dont clear owner
            this.onClose();
        }
    }

    @Override
    public void onClose() {
        super.onClose();
        float yaw = this.yawSelector.getNumber();
        float pitch = this.pitchSelector.getNumber();
        byte power = this.powerSelector.getPower();
        //update client immediately too
        Quaternionf wantedQuat = EntityAngles.of(pitch, yaw).toQuaternion();
        this.menu.cannon.setTrustedInternalAttributes(wantedQuat, power, false, minecraft.player, null);
        this.menu.cannon.syncToServer(false, !CannonController.isActive(), minecraft.player);
    }

    private int getActualPower() {
        return Math.min(this.powerSelector.getPower(), this.menu.cannon.getFuel().getCount());
    }

    @Override
    public void slotChanged(AbstractContainerMenu container, int slot, ItemStack stack) {
    }

    @Override
    public void dataChanged(AbstractContainerMenu container, int dataSlotIndex, int value) {
        this.slotChanged(container, 0, container.getSlot(0).getItem());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int x, int y, float partialTicks) {
        super.extractBackground(graphics, x, y, partialTicks);
        graphics.blit(RenderPipelines.GUI_TEXTURED, ModTextures.CANNON_GUI_TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int x, int y) {
        super.extractLabels(graphics, x, y);
    //  int color = 0x404040;
        int color = CommonColors.DARK_GRAY;
        int wantedPower = this.powerSelector.getPower();
        if (wantedPower > this.getActualPower()) {
            color = ChatFormatting.GRAY.getColor();
        }
        graphics.text(this.font, wantedPower + "x", 37, 25, color, false);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        return super.keyPressed(event);
    }

    @Override
    public void removed() {
        super.removed();
        this.menu.removeSlotListener(this);
    }

    private static class NumberEditBox extends EditBox {
        public NumberEditBox(Font font, int x, int y, int width, int height) {
            super(font, x, y, width, height, Component.empty());
            this.setMaxLength(4);
            this.setBordered(false);
        }

        @Override
        public void insertText(String input) {
            String old = this.getValue();
            super.insertText(input);
            if (!isValidAngle(this.getValue())) {
                this.setValue(old);
            }
        }

        private boolean isValidAngle(String str) {
            try {
                if (str.isEmpty() || str.equals("+") || str.equals("-")) return true;
                double d = Double.parseDouble(str);
                // chck if it contains characters
                if (str.contains("[a-zA-Z]+")) return false;
                return d <= 360 && d >= -360;
            } catch (NumberFormatException e) {
                return false;
            }
        }

        public float getNumber() {
            try {
                return Float.parseFloat(this.getValue());
            } catch (NumberFormatException e) {
                return 0;
            }
        }

        public void setNumber(float value) {
            if (Math.abs(value - Math.round(value)) < 1e-3) {
                this.setValue(String.valueOf(Math.round(value)));
            } else {
                this.setValue(String.valueOf(value));
            }
        }
    }

    private final class ManeuverButton extends Button {

        public ManeuverButton(int x, int y, boolean active) {
            super(x, y, 10, 10, Component.empty(), CannonScreen.this::onManeuverPressed, Button.DEFAULT_NARRATION);
            if (active) this.setTooltip(Tooltip.create(Component.translatable("gui.supplementaries.cannon.maneuver")));
            this.active = active;
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float f) {
            var texture = this.isHovered() ? ModTextures.CANNON_MANEUVER_HOVERED_SPRITE : ModTextures.CANNON_MANEUVER_SPRITE;
            texture = active ? texture : ModTextures.CANNON_MANEUVER_DISABLED_SPRITE;
            guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, texture, this.getX(), this.getY(), this.width, this.height);
        }
    }

    private class PowerSelectorWidget extends AbstractWidget {
        private final byte levels;
        private byte power = 2;

        public PowerSelectorWidget(int x, int y, int levels) {
            super(x, y, 12, 36, Component.empty());
            this.levels = (byte) levels;
        }

        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float f) {
            int hoveredLevel = 0;
            int levelH = this.height / levels;

            if (this.isHovered) {
                hoveredLevel = getSelectedHoveredLevel(mouseY);
            }
            int actualPower = CannonScreen.this.getActualPower();
            for (int p = 1; p <= levels; p++) {
                int selectedH = levelH * p;

                int y = this.height - selectedH;
                Identifier texture;
                boolean hovered = p == hoveredLevel;
                if (p > power) {
                    texture = hovered ? ModTextures.CANNON_EMPTY_HOVERED_SPRITE : ModTextures.CANNON_EMPTY_SPRITE;
                } else if (p > actualPower) {
                    texture = hovered ? ModTextures.CANNON_DEPLETED_HOVERED_SPRITE : ModTextures.CANNON_DEPLETED_SPRITE;
                } else {
                    texture = hovered ? ModTextures.CANNON_POWER_HOVERED_SPRITE : ModTextures.CANNON_POWER_SPRITE;
                }
                guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, texture,
                        this.width, this.height, 0, y,
                        this.getX(), this.getY() + y,
                        this.width, levelH);
            }
        }

        @Override
        public void onClick(MouseButtonEvent event, boolean doubleClick) {
            this.power = getSelectedHoveredLevel(event.y());
        }

        private byte getSelectedHoveredLevel(double mouseY) {
            float levelH = (float) this.height / levels;
            return (byte) (levels - Math.floor((mouseY - this.getY()) / levelH));
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {

        }

        public byte getPower() {
            return this.power;
        }
    }

}
