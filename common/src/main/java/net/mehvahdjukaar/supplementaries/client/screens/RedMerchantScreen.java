package net.mehvahdjukaar.supplementaries.client.screens;

import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.mehvahdjukaar.supplementaries.common.inventories.RedMerchantMenu;
import net.mehvahdjukaar.supplementaries.common.network.ServerBoundSelectMerchantTradePacket;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.util.CommonColors;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

import java.util.Iterator;


public class RedMerchantScreen extends AbstractContainerScreen<RedMerchantMenu> {

    private static final Identifier TEXTURE = ModTextures.RED_MERCHANT_GUI_TEXTURE;
    private static final MutableComponent TRADE_OFFER = Component.translatable("gui.supplementaries.orange_trader.trade");
    private static final MutableComponent I_RECEIVE = Component.translatable("gui.supplementaries.orange_trader.get");
    private static final MutableComponent YOU_RECEIVE = Component.translatable("gui.supplementaries.orange_trader.receive");
    private static final Component TRADES_LABEL = Component.translatable("merchant.trades");

    private static final Component LEVEL_SEPARATOR = Component.literal(" - ");
    private static final Component DEPRECATED_TOOLTIP = Component.translatable("merchant.deprecated");
    private final TradeOfferButton[] tradeOfferButtons = new TradeOfferButton[7];
    int scrollOff;
    /**
     * The integer value corresponding to the currently selected merchant recipe.
     */
    private int shopItem;
    private boolean isDragging;

    public RedMerchantScreen(RedMerchantMenu merchantMenu, Inventory inventory, Component component) {
        super(merchantMenu, inventory, component, 276, 166);
        this.inventoryLabelX = 107;
    }

    private void postButtonClick() {
        (this.menu).setSelectionHint(this.shopItem);
        (this.menu).tryMoveItems(this.shopItem);
        NetworkHelper.sendToServer(new ServerBoundSelectMerchantTradePacket(this.shopItem));
    }

    @Override
    protected void init() {
        super.init();
        int i = (this.width - this.imageWidth) / 2;
        int j = (this.height - this.imageHeight) / 2;
        int k = j + 16 + 2;

        for (int l = 0; l < 7; ++l) {
            this.tradeOfferButtons[l] = this.addRenderableWidget(new TradeOfferButton(i + 5, k, l, (button) -> {
                if (button instanceof TradeOfferButton b) {
                    this.shopItem = (b).getIndex() + this.scrollOff;
                    this.postButtonClick();
                }

            }));
            k += 20;
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int i, int j, float f) {
        super.extractBackground(guiGraphics, i, j, f);
        int k = (this.width - this.imageWidth) / 2;
        int l = (this.height - this.imageHeight) / 2;
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, k, l, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 512, 256);
        MerchantOffers merchantOffers = this.menu.getOffers();
        if (!merchantOffers.isEmpty()) {
            int m = this.shopItem;
            if (m < 0 || m >= merchantOffers.size()) {
                return;
            }

            MerchantOffer merchantOffer = merchantOffers.get(m);
            if (merchantOffer.isOutOfStock()) {
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.leftPos + 83 + 99, this.topPos + 35, 311.0F, 0.0F, 28, 21, 512, 256);
            }
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int i = (this.menu).getTraderLevel();
        if (i > 0 && i <= 5 && (this.menu).showProgressBar()) {
            Component component = this.title.copy().append(LEVEL_SEPARATOR).append(Component.translatable("merchant.level." + i));
            int j = this.font.width(component);
            int k = 49 + this.imageWidth / 2 - j / 2;
            graphics.text(font, component, k, 6, CommonColors.DARK_GRAY);
        } else {
            //  this.font.draw(graphics, this.title, (49 + this.imageWidth / 2f - this.font.width(this.title) / 2f), 6.0F, CommonColors.DARK_GRAY);
        }

        graphics.text(font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, CommonColors.DARK_GRAY, false);
        int l = this.font.width(TRADES_LABEL);
        graphics.text(font, TRADES_LABEL, (int) (5 - l / 2f + 48), 6, CommonColors.DARK_GRAY, false);


        //extra stuff here

        MutableComponent tradeOffer = TRADE_OFFER
                .withStyle(ChatFormatting.WHITE)
                .withStyle(ChatFormatting.BOLD);
        graphics.text(font, tradeOffer, (int) (49 + this.imageWidth / 2f - this.font.width(tradeOffer) / 2f), 10, CommonColors.DARK_GRAY);

        Component iReceive = I_RECEIVE
                .withStyle(ChatFormatting.WHITE);
        //graphics.text(font, iReceive, (int) (49 - 29 + this.imageWidth / 2f - this.font.width(iReceive) / 2f), 24, 4210752);
        graphics.text(font, iReceive, (int) (49 - 29 + this.imageWidth / 2f - this.font.width(iReceive) / 2f), 24, CommonColors.DARK_GRAY);

        Component uReceive = YOU_RECEIVE
                .withStyle(ChatFormatting.WHITE);
        graphics.text(font, uReceive, (int) (49 + 42 + this.imageWidth / 2f - this.font.width(uReceive) / 2f), 24, CommonColors.DARK_GRAY);

    }

    private void renderProgressBar(GuiGraphicsExtractor guiGraphics, int i, int j, MerchantOffer merchantOffer) {
        int k = this.menu.getTraderLevel();
        int l = (this.menu).getTraderXp();
        if (k < 5) {
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, i + 136, j + 16, 0.0F, 186.0F, 102, 5, 512, 256);
            int m = VillagerData.getMinXpPerLevel(k);
            if (l >= m && VillagerData.canLevelUp(k)) {
                float f = 100.0F / (VillagerData.getMaxXpPerLevel(k) - m);
                int o = Math.min(Mth.floor(f * (l - m)), 100);
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, i + 136, j + 16, 0.0F, 191.0F, o + 1, 5, 512, 256);
                int p = (this.menu).getFutureTraderXp();
                if (p > 0) {
                    int q = Math.min(Mth.floor(p * f), 100 - o);
                    guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, i + 136 + o + 1, j + 16 + 1, 2.0F, 182.0F, q, 3, 512, 256);
                }

            }
        }
    }

    private void renderScroller(GuiGraphicsExtractor guiGraphics, int i, int j, MerchantOffers merchantOffers) {
        int k = merchantOffers.size() + 1 - 7;
        if (k > 1) {
            int l = 139 - (27 + (k - 1) * 139 / k);
            int m = 1 + l / k + 139 / k;
            int o = Math.min(113, this.scrollOff * m);
            if (this.scrollOff == k - 1) {
                o = 113;
            }
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, i + 94, j + 18 + o, 0.0F, 199.0F, 6, 27, 512, 256);
        } else {
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, i + 94, j + 18, 6.0F, 199.0F, 6, 27, 512, 256);
        }

    }

    @Override
    public void extractContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.extractContents(guiGraphics, mouseX, mouseY, partialTick);
        MerchantOffers merchantOffers = this.menu.getOffers();
        if (!merchantOffers.isEmpty()) {
            int k = this.leftPos;
            int l = this.topPos;
            int m = l + 16 + 1;
            int n = k + 5 + 5;
            this.renderScroller(guiGraphics, k, l, merchantOffers);
            int o = 0;
            Iterator<MerchantOffer> var11 = merchantOffers.iterator();

            MerchantOffer merchantOffer;
            while (var11.hasNext()) {
                merchantOffer = var11.next();
                if (!this.canScroll(merchantOffers.size()) || (o >= this.scrollOff && o < 7 + this.scrollOff)) {
                    ItemStack itemStack = merchantOffer.getBaseCostA();
                    ItemStack itemStack2 = merchantOffer.getCostA();
                    ItemStack itemStack3 = merchantOffer.getCostB();
                    ItemStack itemStack4 = merchantOffer.getResult();
                    int p = m + 2;
                    this.renderAndDecorateCostA(guiGraphics, itemStack2, itemStack, n, p);
                    if (!itemStack3.isEmpty()) {
                        guiGraphics.fakeItem(itemStack3, k + 5 + 35, p);
                        guiGraphics.itemDecorations(this.font, itemStack3, k + 5 + 35, p);
                    }

                    this.renderButtonArrows(guiGraphics, merchantOffer, k, p);
                    guiGraphics.fakeItem(itemStack4, k + 5 + 68, p);
                    guiGraphics.itemDecorations(this.font, itemStack4, k + 5 + 68, p);
                    m += 20;
                }
                ++o;
            }

            int q = this.shopItem;
            merchantOffer = merchantOffers.get(q);
            if ((this.menu).showProgressBar()) {
                this.renderProgressBar(guiGraphics, k, l, merchantOffer);
            }

            if (merchantOffer.isOutOfStock() && this.isHovering(186, 35, 22, 21, mouseX, mouseY) && this.menu.canRestock()) {
                guiGraphics.setTooltipForNextFrame(this.font, DEPRECATED_TOOLTIP, mouseX, mouseY);
            }

            for (TradeOfferButton tradeOfferButton : this.tradeOfferButtons) {
                if (tradeOfferButton.isHoveredOrFocused()) {
                    tradeOfferButton.renderToolTip(guiGraphics, mouseX, mouseY);
                }

                tradeOfferButton.visible = tradeOfferButton.index < this.menu.getOffers().size();
            }
        }
    }

    private void renderButtonArrows(GuiGraphicsExtractor guiGraphics, MerchantOffer merchantOffer, int i, int j) {
        if (merchantOffer.isOutOfStock()) {
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, i + 5 + 35 + 20, j + 3, 25.0F, 171.0F, 10, 9, 512, 256);
        } else {
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, i + 5 + 35 + 20, j + 3, 15.0F, 171.0F, 10, 9, 512, 256);
        }

    }

    private void renderAndDecorateCostA(GuiGraphicsExtractor guiGraphics, ItemStack itemStack, ItemStack itemStack2, int i, int j) {
        guiGraphics.fakeItem(itemStack, i, j);
        if (itemStack2.getCount() == itemStack.getCount()) {
            guiGraphics.itemDecorations(this.font, itemStack, i, j);
        } else {
            guiGraphics.itemDecorations(this.font, itemStack2, i, j, itemStack2.getCount() == 1 ? "1" : null);
            guiGraphics.itemDecorations(this.font, itemStack, i + 14, j, itemStack.getCount() == 1 ? "1" : null);
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, i + 7, j + 12, 0.0F, 176.0F, 9, 2, 512, 256);
        }

    }


    private boolean canScroll(int numOffers) {
        return numOffers > 7;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int i = (this.menu).getOffers().size();
        if (this.canScroll(i)) {
            int j = i - 7;
            this.scrollOff = Mth.clamp((int) (this.scrollOff - scrollY), 0, j);
        }

        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        int i = (this.menu).getOffers().size();
        if (this.isDragging) {
            int j = this.topPos + 18;
            int k = j + 139;
            int l = i - 7;
            float f = ((float) event.y() - j - 13.5F) / ((k - j) - 27.0F);
            f = f * l + 0.5F;
            this.scrollOff = Mth.clamp((int) f, 0, l);
            return true;
        } else {
            return super.mouseDragged(event, dragX, dragY);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        this.isDragging = false;
        int i = (this.width - this.imageWidth) / 2;
        int j = (this.height - this.imageHeight) / 2;
        if (this.canScroll((this.menu).getOffers().size()) && mouseX > (i + 94) && mouseX < (i + 94 + 6) && mouseY > (j + 18) && mouseY <= (j + 18 + 139 + 1)) {
            this.isDragging = true;
        }

        return super.mouseClicked(event, doubleClick);
    }

    class TradeOfferButton extends Button.Plain {
        final int index;

        public TradeOfferButton(int i, int j, int k, Button.OnPress onPress) {
            super(i, j, 88, 20, CommonComponents.EMPTY, onPress, DEFAULT_NARRATION);
            this.index = k;
            this.visible = false;
        }

        public int getIndex() {
            return this.index;
        }

        public void renderToolTip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
            if (this.isHovered && (RedMerchantScreen.this.menu).getOffers().size() > this.index + RedMerchantScreen.this.scrollOff) {
                ItemStack itemStack;
                if (mouseX < this.getX() + 20) {
                    itemStack = ((RedMerchantScreen.this.menu).getOffers().get(this.index + RedMerchantScreen.this.scrollOff)).getCostA();
                    graphics.setTooltipForNextFrame(RedMerchantScreen.this.font, itemStack, mouseX, mouseY);
                } else if (mouseX < this.getX() + 50 && mouseX > this.getX() + 30) {
                    itemStack = ((RedMerchantScreen.this.menu).getOffers().get(this.index + RedMerchantScreen.this.scrollOff)).getCostB();
                    if (!itemStack.isEmpty()) {
                        graphics.setTooltipForNextFrame(RedMerchantScreen.this.font, itemStack, mouseX, mouseY);
                    }
                } else if (mouseX > this.getX() + 65) {
                    itemStack = ((RedMerchantScreen.this.menu).getOffers().get(this.index + RedMerchantScreen.this.scrollOff)).getResult();
                    graphics.setTooltipForNextFrame(RedMerchantScreen.this.font, itemStack, mouseX, mouseY);
                }
            }

        }

    }

}

