package net.mehvahdjukaar.supplementaries.common.items;

import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;

import java.util.Map;

//forge only. don't bother for fabric
public class ShulkerShellItem extends Item {

    private static final ArmorMaterial MATERIAL = new ArmorMaterial(0,
            Map.of(ArmorType.HELMET, 0), 0,
            BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.SHULKER_CLOSE),
            0, 0.2f, ItemTags.REPAIRS_TURTLE_HELMET, //filler
            ResourceKey.create(EquipmentAssets.ROOT_ID, Supplementaries.res("shulker_shell")));

    public ShulkerShellItem(Properties properties) {
        //not humanoidArmor, that makes it enchantable and damageable
        super(properties.attributes(MATERIAL.createAttributes(ArmorType.HELMET))
                .component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD)
                        .setEquipSound(MATERIAL.equipSound()).setAsset(MATERIAL.assetId()).build()));
    }
}
