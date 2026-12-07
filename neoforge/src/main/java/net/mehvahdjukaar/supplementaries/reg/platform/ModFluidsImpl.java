package net.mehvahdjukaar.supplementaries.reg.platform;

import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.items.platform.LumiseneBucketItem;
import net.mehvahdjukaar.supplementaries.reg.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

import static net.mehvahdjukaar.supplementaries.reg.ModFluids.LUMISENE_FAKE_LIGHT_EMISSION;
import static net.mehvahdjukaar.supplementaries.reg.ModFluids.LUMISENE_MAX_LAYERS;

public class ModFluidsImpl {

    public static final Supplier<FluidType> LUMISENE_FLUID_TYPE = registerFluidType("lumisene", () -> new FluidType(FluidType.Properties.create()
            .descriptionId("block.supplementaries.lumisene")
            .fallDistanceModifier(1)
            .canExtinguish(false)
            .motionScale(0)
            .lightLevel(LUMISENE_FAKE_LIGHT_EMISSION)
            .supportsBoating(true)
            .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
            .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)
            .sound(SoundActions.FLUID_VAPORIZE, SoundEvents.FIRE_EXTINGUISH)
            .density(500)
            .viscosity(100)) {

        public @Nullable PathType getBlockPathType(FluidState state, BlockGetter level, BlockPos pos, @Nullable Mob mob, boolean canFluidLog) {
            return canFluidLog ? super.getBlockPathType(state, level, pos, mob, true) : null;
        }

        //copy of LivingEntity.travelInLava + jumpOutOfFluid. neo does nothing for fluids that are not water like
        @Override
        public boolean move(LivingEntity entity, Vec3 input, double baseGravity) {
            boolean isFalling = entity.getDeltaMovement().y <= 0.0;
            double oldY = entity.getY();

            entity.moveRelative(0.02F, input);
            entity.move(MoverType.SELF, entity.getDeltaMovement());
            if (entity.getFluidTypeHeight(this) <= entity.getFluidJumpThreshold()) {
                entity.setDeltaMovement(entity.getDeltaMovement().multiply(0.5, 0.8F, 0.5));
                Vec3 movement = entity.getFluidFallingAdjustedMovement(baseGravity, isFalling, entity.getDeltaMovement());
                entity.setDeltaMovement(movement);
            } else {
                entity.setDeltaMovement(entity.getDeltaMovement().scale(0.5));
            }

            if (baseGravity != 0.0) {
                entity.setDeltaMovement(entity.getDeltaMovement().add(0.0, -baseGravity / 4.0, 0.0));
            }

            //from LivingEntity.jumpOutOfFluid
            Vec3 movement = entity.getDeltaMovement();
            if (entity.horizontalCollision && entity.isFree(movement.x, movement.y + 0.6F - entity.getY() + oldY, movement.z)) {
                entity.setDeltaMovement(movement.x, 0.3F, movement.z);
            }
            return true;
        }
    });

    public static BucketItem createLumiseneBucket(Item.Properties properties) {
        return new LumiseneBucketItem(ModFluids.LUMISENE_FLUID, properties, LUMISENE_MAX_LAYERS);
    }

    public static Supplier<FluidType> registerFluidType(String name, Supplier<FluidType> fluidSupplier) {
        return RegHelper.register(Supplementaries.res(name), fluidSupplier,
                NeoForgeRegistries.Keys.FLUID_TYPES);
    }

}
