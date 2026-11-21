package net.mehvahdjukaar.supplementaries.common.items;

import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.mehvahdjukaar.moonlight.api.client.util.RotHlpr;
import net.mehvahdjukaar.moonlight.api.item.IFirstPersonAnimationProvider;
import net.mehvahdjukaar.moonlight.api.item.IThirdPersonAnimationProvider;
import net.mehvahdjukaar.moonlight.api.item.IThirdPersonSpecialItemRenderer;
import net.mehvahdjukaar.moonlight.api.misc.EventCalled;
import net.mehvahdjukaar.moonlight.api.util.math.MthUtils;
import net.mehvahdjukaar.supplementaries.common.items.components.FluteTargets;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModComponents;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public class FluteItem extends SongInstrumentItem implements IThirdPersonAnimationProvider,
        IThirdPersonSpecialItemRenderer, IFirstPersonAnimationProvider {

    public FluteItem(Properties properties) {
        super(properties);
    }

    //now called from forge event
    @EventCalled
    public static boolean interactWithPet(ItemStack stack, Player player, Entity target, InteractionHand hand) {
        if (!(target instanceof LivingEntity)) return false;

        if (target instanceof TamableAnimal animal && animal.isTame() && animal.isOwnedBy(player)
                || target.is(ModTags.FLUTE_PET)) {

            if (target instanceof AbstractHorse horse && !horse.isTamed()) return false;
            else if (target instanceof Fox fox && !fox.trusts(player)) return false;

            FluteTargets flutePets = stack.getOrDefault(ModComponents.FLUTE_PETS.get(),
                    FluteTargets.of(target));
            if (flutePets.size() > 5) {
                MiscUtils.displayClientMessage(player, Component.translatable("message.supplementaries.flute"), true);
            } else {
                flutePets = flutePets.andAdd(target);
                stack.set(ModComponents.FLUTE_PETS.get(), flutePets);
                player.setItemInHand(hand, stack);
                player.getCooldowns().addCooldown(stack, 20);
            }
            return true;
        }
        return false;
    }

    public static float getMaxHeadXRot(float xRot) {
        return Mth.clamp(xRot, (-(float) Math.PI / 2.5F), ((float) Math.PI / 2F));
    }

    /*
    @Override
    @PlatformOnly(PlatformOnly.FABRIC)
    public InteractionResult interactLivingEntity(ItemStack stack, Player playerIn, LivingEntity target, InteractionHand hand) {
        if (interactWithPet(stack, playerIn, target, hand)) {
            return InteractionResult.SUCCESS;
        }
        return super.interactLivingEntity(stack, playerIn, target, hand);
    }


    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        if (entity instanceof LivingEntity livingEntity) {
            return interactWithPet(stack, player, livingEntity, player.getUsedItemHand());
        }
        return false;
    }*/

    @Override
    public boolean isFoil(ItemStack pStack) {
        FluteTargets flutePet = pStack.get(ModComponents.FLUTE_PETS.get());
        return flutePet != null || super.isFoil(pStack);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand handIn) {
        super.use(level, player, handIn);
        ItemStack stack = player.getItemInHand(handIn);
        if (level instanceof ServerLevel serverLevel) {

            double x = player.getX();
            double y = player.getY();
            double z = player.getZ();
            int r = CommonConfigs.Tools.FLUTE_RADIUS.get();
            FluteTargets fluteTargets = stack.get(ModComponents.FLUTE_PETS.get());
            if (fluteTargets != null) {
                for (Entity entity : fluteTargets.getEntities(serverLevel)) {
                    int maxDist = CommonConfigs.Tools.FLUTE_DISTANCE.get() * CommonConfigs.Tools.FLUTE_DISTANCE.get();
                    if (entity instanceof LivingEntity pet) {
                        if (pet.level() == player.level() && pet.distanceToSqr(player) < maxDist) {
                            if (pet.randomTeleport(x, y, z, false)) {
                                pet.stopSleeping();
                            }
                        }
                    }
                }
                player.getCooldowns().addCooldown(stack, 20);

            } else if (CommonConfigs.Tools.FLUTE_UNBOUND.get()) {
                //disabled. dont like
                AABB bb = new AABB(x - r, y - r, z - r, x + r, y + r, z + r);
                List<Entity> entities = level.getEntities(player, bb, TamableAnimal.class::isInstance);
                for (Entity e : entities) {
                    TamableAnimal pet = ((TamableAnimal) e);
                    if (pet.isTame() && !pet.isOrderedToSit() && pet.isOwnedBy(player)) {
                        pet.randomTeleport(x, y, z, false);
                    }
                }
                player.getCooldowns().addCooldown(stack, 20);
            }
        }
        //consumes on both so doesn't swing hand
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level pLevel, LivingEntity entity, int pTimeCharged) {
        stack.hurtAndBreak(1, entity, entity.getUsedItemHand());
        return super.releaseUsing(stack, pLevel, entity, pTimeCharged);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        FluteTargets flutePet = stack.get(ModComponents.FLUTE_PETS.get());
        if (flutePet != null) {
            flutePet.addToTooltip(context, tooltipComponents, tooltipFlag, stack);
        }
    }

    @Override
    public void spawnNoteParticle(Level level, LivingEntity entity, int note) {
        if (!ClientConfigs.Items.FLUTE_PARTICLES.get()) return;
        //default base
        Vec3 bx = new Vec3(1, 0, 0);
        Vec3 by = new Vec3(0, 1, 0);
        Vec3 bz = new Vec3(0, 0, 1);

        float xRot = -entity.getXRot() * Mth.DEG_TO_RAD;
        float yRot = -Mth.wrapDegrees(entity.yHeadRot) * Mth.DEG_TO_RAD;
        //apply rotation matrix
        bx = bx.xRot(xRot).yRot(yRot);
        by = by.xRot(xRot).yRot(yRot);
        bz = bz.xRot(xRot).yRot(yRot);

        //rotate a vector on y-axis
        Vec3 armVec = new Vec3(0, 0, 0.28 + level.getRandom().nextFloat() * 0.5);

        int mirror = entity.getMainArm() == HumanoidArm.RIGHT ^ entity.getUsedItemHand() == InteractionHand.MAIN_HAND ? -1 : 1;

        armVec = armVec.yRot((float) (-Math.PI / 2f * mirror)).add(0, 0.15, 0.1);

        //new vector is rotated on y axis relative to the rotated base
        Vec3 newV = bx.scale(armVec.x)
                .add(by.scale(armVec.y))
                .add(bz.scale(armVec.z));

        double x = entity.getX() + newV.x;
        double y = entity.getEyeY() + newV.y;
        double z = entity.getZ() + newV.z;

        SimpleParticleType particle = entity.isUnderWater() ? ParticleTypes.BUBBLE : ParticleTypes.NOTE;

        level.addParticle(particle, x, y, z, level.getRandom().nextInt(24) / 24.0D, 0.0D, 0.0D);
    }

    @Override
    public void animateItemFirstPerson(Player player, ItemStack stack, InteractionHand hand, HumanoidArm arm,
                                       PoseStack poseStack, float partialTicks, float pitch, float attackAnim, float handHeight) {

        //is using item
        if (player.isUsingItem() && player.getUseItemRemainingTicks() > 0 && player.getUsedItemHand() == hand) {
            //bow anim
            int mirror = player.getMainArm() == HumanoidArm.RIGHT ^ hand == InteractionHand.MAIN_HAND ? -1 : 1;

            poseStack.translate(-0.4 * mirror, 0.2, 0);

            float timeLeft = stack.getUseDuration(player) - (player.getUseItemRemainingTicks() - partialTicks + 1.0F);

            float sin = Mth.sin((timeLeft - 0.1F) * 1.3F);

            poseStack.translate(0, sin * 0.0038F, 0);
            poseStack.mulPose(Axis.ZN.rotationDegrees(90));

            poseStack.scale(1.0F * mirror, -1.0F * mirror, -1.0F);
        }
    }

    @Override
    public Result poseArm(ItemStack stack, HumanoidModel<?> model, HumanoidRenderState state, HumanoidArm arm) {
        if (!state.isUsingItem || stack.getItem() != this) return Result.PASS;
        this.animateHands(model, state, arm == HumanoidArm.LEFT);
        return Result.HANDLED_BOTH_ARMS;
    }

    private void animateHands(HumanoidModel<?> model, HumanoidRenderState state, boolean leftHand) {

        ModelPart mainHand = leftHand ? model.leftArm : model.rightArm;
        ModelPart offHand = leftHand ? model.rightArm : model.leftArm;

        Vec3 bx = new Vec3(1, 0, 0);
        Vec3 by = new Vec3(0, 1, 0);
        Vec3 bz = new Vec3(0, 0, 1);

        float headXRot = MthUtils.wrapRad(model.head.xRot);
        float headYRot = MthUtils.wrapRad(model.head.yRot);

        //head rot + hand offset from flute
        float downFacingRot = Mth.clamp(headXRot, 0f, 0.8f);

        float xRot = getMaxHeadXRot(headXRot) - (state.isCrouching ? 1F : 0.0F)
                - 0.3f + downFacingRot * 0.5f;

        bx = bx.xRot(xRot);
        by = by.xRot(xRot);
        bz = bz.xRot(xRot);

        Vec3 armVec = new Vec3(0, 0, 1);

        float mirror = leftHand ? -1 : 1;

        //Rotate hand vector on y axis
        armVec = armVec.yRot(-0.99f * mirror);

        //change hand vector onto direction vector basis
        Vec3 newV = bx.scale(armVec.x).add(by.scale(armVec.y)).add(bz.scale(armVec.z));


        float yaw = (float) Math.atan2(-newV.x, newV.z);
        float len = (float) newV.length();

        float pitch = (float) Math.asin(newV.y / len);

        mainHand.yRot = (yaw + headYRot * 1.4f - 0.1f * mirror) - 0.5f * downFacingRot * mirror;
        mainHand.xRot = (float) (pitch - Math.PI / 2f);


        offHand.yRot = (float) Mth.clamp((MthUtils.wrapRad(mainHand.yRot) - 1 * mirror) * 0.2, -0.15, 0.15) + 1.1f * mirror;
        offHand.xRot = MthUtils.wrapRad(mainHand.xRot - 0.06f);


        //shoulder joint hackery
        float offset = leftHand ? -Mth.clamp(headYRot, -1, 0) :
                Mth.clamp(headYRot, 0, 1);

        // model.rightArm.x = -5.0F + offset * 2f;
        mainHand.z = -offset * 0.95f;

        // model.leftArm.x = -model.rightArm.x;
        // model.leftArm.z = -model.rightArm.z;

        //hax. unbobs left arm
        AnimationUtils.bobModelPart(model.leftArm, state.ageInTicks, 1.0F);
        AnimationUtils.bobModelPart(model.rightArm, state.ageInTicks, -1.0F);
    }

    @Override
    public void renderThirdPersonItem(HumanoidModel<AvatarRenderState> parentModel, AvatarRenderState state, ItemStack stack,
                                      HumanoidArm humanoidArm, PoseStack poseStack, SubmitNodeCollector collector, int light) {

        if (!stack.isEmpty()) {

            poseStack.pushPose();

            boolean leftHand = humanoidArm == HumanoidArm.LEFT;
            ItemStackRenderState itemState;
            // entity.swingTime == 0
            if (state.getUseItemStackForArm(humanoidArm) == stack) {
                parentModel.root().translateAndRotate(poseStack);
                ModelPart head = parentModel.getHead();

                //hax
                float oldRot = head.xRot;
                head.xRot = getMaxHeadXRot(MthUtils.wrapRad(oldRot));
                head.translateAndRotate(poseStack);
                head.xRot = oldRot;

                CustomHeadLayer.translateToHead(poseStack, CustomHeadLayer.Transforms.DEFAULT);

                poseStack.translate(0, -4.25 / 16f, -8.5 / 16f);
                if (leftHand) poseStack.mulPose(RotHlpr.XN90);

                Minecraft mc = Minecraft.getInstance();
                itemState = new ItemStackRenderState();
                mc.getItemModelResolver().updateForTopItem(itemState, stack, ItemDisplayContext.HEAD, mc.level, null, 0);
            } else {
                //default rendering
                parentModel.translateToHand(state, humanoidArm, poseStack);
                poseStack.mulPose(RotHlpr.XN90);
                poseStack.mulPose(RotHlpr.Y180);

                poseStack.translate((leftHand ? -1 : 1) / 16.0F, 0.125D, -0.625D);

                itemState = leftHand ? state.leftHandItemState : state.rightHandItemState;
            }

            //let the model handle it
            //poseStack.translate(0, -0.0625D, 0.0D);
            //poseStack.mulPose(Axis.XP.rotationDegrees(-30));
            itemState.submit(poseStack, collector, light, OverlayTexture.NO_OVERLAY, state.outlineColor);

            poseStack.popPose();
        }
    }

    //TODO: fix animation when shifting

}
