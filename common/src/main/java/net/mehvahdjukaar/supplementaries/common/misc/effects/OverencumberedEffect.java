package net.mehvahdjukaar.supplementaries.common.misc.effects;

import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.jetbrains.annotations.Nullable;

public class OverencumberedEffect extends MobEffect {

    public OverencumberedEffect() {
        super(MobEffectCategory.HARMFUL, 0x6C451F);
        this.addAttributeModifier(Attributes.MOVEMENT_SPEED, Supplementaries.res("overencumbered_speed_debuff"),
                -0.15F, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    @Override
    public boolean isInstantenous() {
        return false;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity livingEntity, int amplifier) {
        return false;
    }

    @Override
    public void applyInstantenousEffect(ServerLevel level, @Nullable Entity pSource, @Nullable Entity pIndirectSource, LivingEntity pLivingEntity, int pAmplifier, double pHealth) {
    }

    @Override
    public void addAttributeModifiers(AttributeMap attributeMap, int amplifier) {
        if (amplifier > 1) {
            super.addAttributeModifiers(attributeMap, amplifier - 2);
        }
    }
}
