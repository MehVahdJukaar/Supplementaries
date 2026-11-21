package net.mehvahdjukaar.supplementaries.client.screens;

import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.minecraft.util.CommonColors;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import org.jetbrains.annotations.Nullable;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

// Credits to Twilight Forest, used as inspirtaion for this class
public class WelcomeMessageScreen extends Screen {
    private static final Component OF_TEXT = Component.translatable("gui.supplementaries.optifine.message");
    private static final Component OF_URL = Component.translatable("gui.supplementaries.optifine.suggestions")
            .withStyle(Style.EMPTY.withColor(ChatFormatting.GOLD).applyFormat(ChatFormatting.UNDERLINE)
                    .withClickEvent(new ClickEvent.OpenUrl(URI.create("https://optifine.alternatives.lambdaurora.dev/"))));
    private static final Component OF_TITLE = Component.translatable("gui.supplementaries.optifine.title")
            .withStyle(ChatFormatting.RED).withStyle(ChatFormatting.BOLD);
    private static final Component AM_TEXT = Component.translatable("gui.supplementaries.amendments.message");
    private static final Component AM_URL = Component.translatable("gui.supplementaries.amendments.suggestions")
            .withStyle(Style.EMPTY.withColor(ChatFormatting.GREEN).applyFormat(ChatFormatting.UNDERLINE)
                    .withClickEvent(new ClickEvent.OpenUrl(URI.create("https://legacy.curseforge.com/minecraft/mc-mods/amendments"))));
    private static final Component IM_TITLE = Component.translatable("gui.supplementaries.incompatible_mods.title")
            .withStyle(ChatFormatting.GOLD).withStyle(ChatFormatting.BOLD);

    //leave accessible
    public static final ArrayList<String> MODS_WITH_KNOWN_ISSUES =
            new ArrayList<>(PlatHelper.getPlatform().isFabric() ?
                    List.of("particular") : List.of());

    private static final String IM_LIST_TEXT = MODS_WITH_KNOWN_ISSUES.stream()
            .filter(PlatHelper::isModLoaded)
            .collect(Collectors.joining(", "));

    private final Screen lastScreen;
    private final Component text;
    @Nullable
    private final Component url;
    private final Runnable onTurnOff;
    private int ticksUntilEnable;
    private MultiLineLabel message;
    private MultiLineLabel suggestions;
    private Button exitButton;
    private Button disaleButton;

    public WelcomeMessageScreen(Screen screen, int ticksUntilEnable,
                                Component title, Component text, @Nullable Component url,
                                Runnable onTurnOff) {
        super(title);
        this.message = MultiLineLabel.EMPTY;
        this.suggestions = MultiLineLabel.EMPTY;
        this.lastScreen = screen;
        this.ticksUntilEnable = ticksUntilEnable;
        this.text = text;
        this.url = url;
        this.onTurnOff = onTurnOff;
    }


    // static stuff

    public static WelcomeMessageScreen createOptifine(Screen screen) {
        return new WelcomeMessageScreen(screen, 200, OF_TITLE, OF_TEXT,
                OF_URL, ClientConfigs::disableOfWarn);
    }

    public static WelcomeMessageScreen createIncompatibleMods(Screen screen) {
        return new WelcomeMessageScreen(screen, 60, IM_TITLE,
                Component.translatable("gui.supplementaries.incompatible_mods.message",
                        Component.literal(IM_LIST_TEXT).withStyle(ChatFormatting.RED)),
                null, ClientConfigs::disableIncompatWarn);
    }

    public static boolean hasIncompat() {
        for (String s : MODS_WITH_KNOWN_ISSUES) {
            if (PlatHelper.isModLoaded(s)) return true;
        }
        return false;
    }

    @Override
    public Component getNarrationMessage() {
        return CommonComponents.joinForNarration(super.getNarrationMessage(), text);
    }

    @Override
    protected void init() {
        super.init();
        this.exitButton = this.addRenderableWidget(Button.builder(CommonComponents.GUI_PROCEED, (pressed) -> {
            Minecraft.getInstance().setScreen(this.lastScreen);
        }).bounds(this.width / 2 + 5, this.height * 5 / 6, 150, 20).build());
        this.exitButton.active = false;

        this.disaleButton = this.addRenderableWidget(Button.builder(
                Component.translatable("gui.supplementaries.welcome_screen.turn_off"), (pressed) -> {
                    Minecraft.getInstance().setScreen(this.lastScreen);
                    onTurnOff.run();
                }).bounds(this.width / 2 - 155, this.height * 5 / 6, 150, 20).build());
        this.disaleButton.active = false;

        this.message = MultiLineLabel.create(this.font, text, this.width - 50);
        this.suggestions = url == null ? MultiLineLabel.EMPTY :
                MultiLineLabel.create(this.font, url, this.width - 50);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTicks);
        graphics.centeredText(this.font, this.title, this.width / 2, 30, CommonColors.WHITE);
        this.message.renderCentered(graphics, this.width / 2, 55);
        this.suggestions.renderCentered(graphics, this.width / 2, 180);
    }

    @Override
    public void tick() {
        super.tick();
        if (--this.ticksUntilEnable <= 0) {
            this.exitButton.active = true;
            this.disaleButton.active = true;
        }
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return this.ticksUntilEnable <= 0;
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(this.lastScreen);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.y() > 180.0 && event.y() < 190.0 && this.url != null) {
            Style style = this.getClickedComponentStyleAt((int) event.x());
            if (url != null && style != null && style.getClickEvent() instanceof ClickEvent.OpenUrl) {
                this.handleComponentClicked(style);
                return false;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private @Nullable Style getClickedComponentStyleAt(int xPos) {
        int wid = Minecraft.getInstance().font.width(url);
        int left = this.width / 2 - wid / 2;
        int right = this.width / 2 + wid / 2;
        return xPos >= left && xPos <= right ? Minecraft.getInstance().font.getSplitter().componentStyleAtWidth(url, xPos - left) : null;
    }

}
