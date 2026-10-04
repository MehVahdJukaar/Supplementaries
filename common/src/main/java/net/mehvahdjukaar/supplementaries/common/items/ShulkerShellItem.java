package net.mehvahdjukaar.supplementaries.common.items;

import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;

import java.util.Map;

//forge only. don't bother for fabric
public class ShulkerShellItem extends Item {

    private static final ArmorMaterial MATERIAL = new ArmorMaterial(0,
            Map.of(ArmorType.HELMET, 0), 0,
            BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.SHULKER_CLOSE),
            0, 0.2f, ItemTags.REPAIRS_TURTLE_HELMET, //filler
            ResourceKey.create(EquipmentAssets.ROOT_ID, Supplementaries.res("shulker_shell")));

    public ShulkerShellItem(Properties properties) {
        // super(TURTLE_MATERIAL, Type.HELMET, properties);
        super(properties.humanoidArmor(MATERIAL, ArmorType.HELMET));
    }
}
