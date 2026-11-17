package net.mehvahdjukaar.supplementaries.client.screens.widgets;

import com.mojang.authlib.GameProfile;
import net.minecraft.util.CommonColors;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.*;

public class PlayerSuggestionBoxWidget extends MultiLineEditBoxWidget {

    private static final Map<UUID, String> USERNAME_CACHE = new HashMap<>();
    private static final Component EMPTY_SEARCH = (Component.translatable("gui.supplementaries.present.send"))
            .withStyle(ChatFormatting.GRAY).withStyle(ChatFormatting.ITALIC);
    private final List<SimplePlayerEntry> allPlayers = new ArrayList<>();
    private final List<SimplePlayerEntry> filtered = new ArrayList<>();
    private SimplePlayerEntry selectedPlayer = null;
    //missing lines
    @Nullable
    private String suggestion;
    //basically value + suggestion but formatted
    private String fullSuggestion = "";
    public PlayerSuggestionBoxWidget(Minecraft mc, int x, int y, int width, int height) {
        super(mc, x, y, width, height);

        Collection<UUID> onlinePlayers = mc.player.connection.getOnlinePlayerIds();

        for (UUID uuid : onlinePlayers) {
            PlayerInfo playerinfo = mc.player.connection.getPlayerInfo(uuid);
            if (playerinfo != null) {
                this.allPlayers.add(new SimplePlayerEntry(playerinfo));
            }
        }

        //offline players
        for (var entry : USERNAME_CACHE.entrySet()) {
            if (!onlinePlayers.contains(entry.getKey())) {
                this.allPlayers.add(new SimplePlayerEntry(entry.getKey(), entry.getValue()));
            }
        }

        this.filtered.addAll(allPlayers);
    }

    public static void setUsernameCache(Map<UUID, String> usernameCache) {
        USERNAME_CACHE.clear();
        USERNAME_CACHE.putAll(usernameCache);
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        super.extractWidgetRenderState(graphics, mouseX, mouseY, partialTicks);

        if (this.canConsumeInput() && this.suggestion != null) {
            int x = this.getX();
            var cache = this.getDisplayCache();
            if (cache.lines.length > 0) {
                x += this.font.width(cache.lines[0].contents);
            }

            graphics.text(font, this.suggestion, x, this.getY(), CommonColors.GRAY, false);
        }

        if (this.getText().isEmpty()) {
            graphics.text(font, EMPTY_SEARCH, this.getX(), this.getY(), CommonColors.BLACK, false);
        } else {
            if (this.selectedPlayer != null) {
                this.selectedPlayer.render(graphics, this.getX(), this.getY(), this.width, this.height, partialTicks);
            }
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        //disallow whitespaces
        if (key == GLFW.GLFW_KEY_SPACE) return true;

        //fill in a suggestion
        if (key == GLFW.GLFW_KEY_TAB && this.canConsumeInput()) {
            if (!this.fullSuggestion.isEmpty()) {
                this.setText(this.fullSuggestion);
                this.moveCursorToEnd();
                this.clearDisplayCache();
            }
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onValueChanged() {
        this.updateFilteredEntries();
        String newValue = this.getText();
        this.selectedPlayer = null;
        String suggestion = "";
        this.fullSuggestion = "";
        if (!newValue.isEmpty()) {
            for (var entry : this.filtered) {
                String name = entry.getName();
                if (fullSuggestion.isEmpty()) {
                    //sets new suggestion
                    this.fullSuggestion = name;
                    suggestion = name.substring(newValue.length());
                }
                if (name.equalsIgnoreCase(newValue)) {
                    this.selectedPlayer = entry;
                    break;
                }
            }
        }
        this.setSuggestion(suggestion);
    }

    private void setSuggestion(@Nullable String suggestion) {
        this.suggestion = suggestion;
    }

    //editble/ non editable
    @Override
    public void setState(boolean hasItem, boolean packed) {
        super.setState(hasItem, packed);

        this.filtered.clear();
        if (!packed && hasItem) {
            this.setFocused(true);
            this.filtered.addAll(this.allPlayers);
        }
    }

    private void updateFilteredEntries() {
        String filter = this.getText();
        if (filter == null) filter = "";
        else filter = filter.toLowerCase(Locale.ROOT);
        this.filtered.clear();
        String finalFilter = filter;
        this.filtered.addAll(this.allPlayers.stream().filter(s -> s.getName().toLowerCase(Locale.ROOT).startsWith(finalFilter)).toList());
    }

    public void addPlayer(PlayerInfo info) {
        this.allPlayers.removeIf(simplePlayerEntry -> simplePlayerEntry.getId().equals(info.getProfile().id()));
        this.allPlayers.add(new SimplePlayerEntry(info));
        this.updateFilteredEntries();
        this.onValueChanged();
    }

    public void removePlayer(UUID id) {
        for (SimplePlayerEntry simplePlayerEntry : this.allPlayers) {
            if (simplePlayerEntry.getId().equals(id)) {
                simplePlayerEntry.setOnline(false);
                //this.allPlayers.remove(simplePlayerEntry);
                //this.updateFilteredEntries();
                //this.onValueChanged();
                return;
            }
        }

    }

    public static class SimplePlayerEntry {
        private static final int SKIN_SIZE = 8;

        private final GameProfile profile;
        private boolean isOnline;

        public SimplePlayerEntry(PlayerInfo playerInfo) {
            this.profile = playerInfo.getProfile();
            //uses online player info
            this.isOnline = true;
        }

        //offline?
        public SimplePlayerEntry(UUID id, String lastName) {
            this.profile = new GameProfile(id, lastName);
            this.isOnline = false;
        }

        public void setOnline(boolean online) {
            this.isOnline = online;
        }

        public UUID getId() {
            return this.profile.id();
        }

        public String getName() {
            return this.profile.name();
        }

        public void render(GuiGraphicsExtractor graphics, int x, int y, int width, int height, float pPartialTicks) {

            int i = x + width - SKIN_SIZE / 2;

            float c = this.isOnline ? 1 : 0.5f;
            PlayerSkin s = Minecraft.getInstance().getSkinManager().createLookup(this.profile, false).get();
            //face and overlay
            PlayerFaceExtractor.extractRenderState(graphics, s, i, y, SKIN_SIZE, ARGB.colorFromFloat(1, 1, c, c));
        }
    }
}

