package net.mehvahdjukaar.supplementaries.client.renderers.items;

import net.mehvahdjukaar.moonlight.api.client.gui.IItemDecoratorRenderer;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class ProjectileWeaponOverlayRenderer implements IItemDecoratorRenderer {

    private ItemStack clientCurrentAmmo = ItemStack.EMPTY;

    public static void renderAmmo(GuiGraphicsExtractor graphics, int x, int y, ItemStack ammo) {
        if (!ammo.isEmpty()) {
            var pose = graphics.pose();
            pose.pushMatrix();
            float xOff = 22;
            float yOff = 8;
            pose.translate(16f * -0.25f + (xOff + x) * (1 - 0.4f),
                    16f * (0.25f + 0.025f) + (yOff + y) * (1 - 0.4f));
            pose.scale(0.4f, 0.4f);

            //0.4 scale
            graphics.nextStratum();
            graphics.fakeItem(ammo, x, y);

            pose.popMatrix();
        }
    }

    //unneded optimization
    public ItemStack getAmmoForPreview(ItemStack cannon, @Nullable Level world, Player player) {
        if (world != null) {
            if (world.getGameTime() % 10 == 0) {
                clientCurrentAmmo = ItemStack.EMPTY;

                ItemStack findAmmo = player.getProjectile(cannon);
                if (findAmmo.getItem() != net.minecraft.world.item.Items.ARROW) {
                    clientCurrentAmmo = findAmmo;
                }
            }
        }
        return clientCurrentAmmo;
    }

    @Override
    public boolean render(GuiGraphicsExtractor graphics, Font font, ItemStack stack, int x, int y) {
        if (stack.is(ModTags.WEAPON_PROJECTILE_OVERLAY_BLACKLIST)) return false;
        LocalPlayer player = Minecraft.getInstance().player;

        if (player != null && (player.getMainHandItem() == stack || player.getOffhandItem() == stack)) {

            ItemStack ammo = getAmmoForPreview(stack, Minecraft.getInstance().level, player);

            renderAmmo(graphics, x, y, ammo);
        }
        return true;
    }

}
