package net.mehvahdjukaar.supplementaries.common.block.tiles;

import com.mojang.math.Axis;
import net.mehvahdjukaar.candlelight.api.VirtualOverride;
import net.mehvahdjukaar.moonlight.api.block.IOneUserInteractable;
import net.mehvahdjukaar.moonlight.api.block.OpenableContainerBlockTile;
import net.mehvahdjukaar.moonlight.api.misc.OrientationRig;
import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.moonlight.api.util.math.EntityAngles;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.block.blocks.CannonBlock;
import net.mehvahdjukaar.supplementaries.common.block.cannon.*;
import net.mehvahdjukaar.supplementaries.common.block.fire_behaviors.BallisticData;
import net.mehvahdjukaar.supplementaries.common.block.fire_behaviors.FireBehaviorsManager;
import net.mehvahdjukaar.supplementaries.common.block.fire_behaviors.IBallisticBehavior;
import net.mehvahdjukaar.supplementaries.common.block.fire_behaviors.IFireItemBehavior;
import net.mehvahdjukaar.supplementaries.common.entities.CannonFlight;
import net.mehvahdjukaar.supplementaries.common.entities.ICannonRider;
import net.mehvahdjukaar.supplementaries.common.inventories.CannonContainerMenu;
import net.mehvahdjukaar.supplementaries.common.items.CannonBallItem;
import net.mehvahdjukaar.supplementaries.common.items.components.CannonballWhitelist;
import net.mehvahdjukaar.supplementaries.common.network.ClientBoundCannonAnimationPacket;
import net.mehvahdjukaar.supplementaries.common.network.ClientBoundLaunchCannonRiderPacket;
import net.mehvahdjukaar.supplementaries.common.network.ServerBoundRequestOpenCannonGuiMessage;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.moonlight.api.integration.SableCompat;
import net.mehvahdjukaar.supplementaries.reg.ModComponents;
import net.mehvahdjukaar.supplementaries.reg.ModParticles;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModSounds;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Optional;
import java.util.UUID;

public class CannonBlockTile extends OpenableContainerBlockTile implements IOneUserInteractable {

    public static final int MAX_POWER_LEVEL = 4;
    public static final double BARREL_LENGTH = 6.501 / 16;
    private static final double BARREL_HEIGHT = 1 / 16f;
    private static final double SEAT_DISTASNCE_SLACK = 0.05;
    private static final int MAX_FLIGHT_TICKS = 300; //TODO: remove
    private final OrientationRig orientation = new OrientationRig();
    @Nullable
    public Object ccPeripheral = null;
    @Nullable
    private CannonballWhitelist breakWhitelist = null;
    // both from 0 to config value. in tick
    private int cooldownTimer = 0;
    private int fuseTimer = 0;
    private byte powerLevel = 1;
    //lazy sync. cant use on change trick as would break manouvering
    private boolean lastSyncedLoaded = false;

    private BallisticData trajectoryData = BallisticData.LINE;
    private Item trajectoryFor = Items.AIR;

    @Nullable
    private UUID entityWhoIgnitedId = null;
    @Nullable
    private UUID riderId = null;

    //not saved
    @Nullable
    private UUID controllingEntity = null;

    //delegate all position and rotation logic to this object which is basically a transform object
    private ReferenceFrame referenceFrame = new WorldReferenceFrame(this);
    private YawPitchRestraint restraint = YawPitchRestraint.UNBOUND;

    public CannonBlockTile(BlockPos pos, BlockState blockState) {
        super(ModRegistry.CANNON_TILE.get(), pos, blockState, 2);
        this.setRestraint(new YawPitchRestraint(-360f, 360f, -360, 40));
    }

    public void setRestraint(YawPitchRestraint restraint) {
        //this.restraint = restraint;
        //TODO: this is bugged. Restraints dont work properly. Disabled for now.
    }

    @VisibleForDebug
    @ApiStatus.Internal
    public ReferenceFrame getReferenceFrame() {
        return this.referenceFrame;
    }

    public void setReferenceFrame(ReferenceFrame mount) {
        this.referenceFrame = mount;
    }

    @Override
    public BlockPos getBlockPos() {
        return isInWorld() ? super.getBlockPos() :
                BlockPos.containing(this.referenceFrame.position(1));
    }

    public void tick() {
        this.orientation.tick();
        this.tickRider();

        if (this.cooldownTimer > 0) {
            this.cooldownTimer -= 1;
        }
        if (this.fuseTimer > 0) {
            if (this.level != null && this.level.isClientSide) {
                this.spawnFuseSparks();
            }
            this.fuseTimer -= 1;
            if (this.fuseTimer <= 0) {
                this.fire();
                if (this.level != null && isInWorld()) {
                    this.level.blockEntityChanged(this.worldPosition);
                }
            }
        }
    }

    private void spawnFuseSparks() {
        if (this.fuseTimer % 3 != 0) return;
        RandomSource rand = this.level.random;
        Quaternionf rot = this.getWorldOrientation(1);
        Vec3 wick = this.getWickPosition(1);
        for (int i = 0; i < 2; i++) {
            Vector3f dir = new Vector3f(
                    (rand.nextFloat() - 0.5f) * 1.6f,
                    -0.15f - rand.nextFloat() * 0.85f,
                    -0.15f - rand.nextFloat()).normalize();
            rot.transform(dir);
            float speed = (0.7f + rand.nextFloat() * 0.7f) / 20f;
            this.level.addParticle(ModParticles.EMBER_SPARK_PARTICLE.get(),
                    wick.x, wick.y, wick.z, dir.x * speed, dir.y * speed, dir.z * speed);
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return referenceFrame.isStillValid(player);
    }

    private @NotNull Vec3 getCannonRecoil() {
        float power = -this.getFirePower();
        return new Vec3(this.getGlobalFacing(1))
                .multiply(power, 0, power);
    }

    private void fire() {
        if (!this.hasRequiredFuelAndProjectiles()) return;

        if (this.getLevel() instanceof ServerLevel sl) {
            //level.blockEvent(worldPosition, this.getBlockState().getBlock(), 1, 0);
            Entity entityWhoIgnited = this.getEntityWhoIgnited();
            boolean shot = this.hasRider() ? this.launchRider() : this.shootProjectile(sl, entityWhoIgnited);
            if (shot) {
                referenceFrame.applyRecoil(this.getCannonRecoil());

                if (!(entityWhoIgnited instanceof Player pl) || !pl.isCreative()) {
                    ItemStack fuel = this.getFuel();
                    fuel.shrink(this.powerLevel);
                    this.setFuel(fuel);
                    ItemStack projectile = this.getProjectile();
                    projectile.shrink(1);
                    this.setProjectile(projectile);
                    this.setChanged();
                    this.syncToClients(false);

                    level.gameEvent(entityWhoIgnited, GameEvent.EXPLODE, this.getGlobalPosition(1));
                }
                NetworkHelper.sendToAllClientPlayersInRange(sl,
                        BlockPos.containing(this.getGlobalPosition(1)), 128,
                        new ClientBoundCannonAnimationPacket(referenceFrame.makeNetworkTarget(), true));
            }
        } else if (this.hasRider()) {
            //we burn the same fuse, waiting for the server to say we got shot
            //means watching our own body leave from the cannon camera
            Player rider = this.getRider();
            if (rider != null && rider.isLocalPlayer()) {
                this.setRider(null);
                launchPlayer(rider, this.getRiderLaunchVelocity(rider));
            }
        }
        this.cooldownTimer = CommonConfigs.Functional.CANNON_COOLDOWN.get();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("cooldown", this.cooldownTimer);
        tag.putInt("fuse_timer", this.fuseTimer);
        tag.putByte("fire_power", this.powerLevel);
        var ops = registries.createSerializationContext(NbtOps.INSTANCE);
        if (entityWhoIgnitedId != null) {
            tag.putUUID("ignited_by", entityWhoIgnitedId);
        }
        if (breakWhitelist != null) {
            tag.put("break_whitelist", CannonballWhitelist.CODEC.encodeStart(ops, breakWhitelist).getOrThrow());
        }
        tag.put("orientation", ExtraCodecs.QUATERNIONF.encodeStart(ops, orientation.getRotation(1)).getOrThrow());
        tag.put("trajectory", BallisticData.CODEC.encodeStart(ops, trajectoryData).getOrThrow());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        // baseline for the render-state sync so a disk-loaded, already-loaded cannon syncs correctly on the next change
        this.lastSyncedLoaded = !this.getFuel().isEmpty();
        this.cooldownTimer = tag.getInt("cooldown");
        this.fuseTimer = Math.max(this.fuseTimer, tag.getInt("fuse_timer")); //don lose client animation
        this.setFirePower(tag.getByte("fire_power"));
        var ops = registries.createSerializationContext(NbtOps.INSTANCE);
        if (tag.contains("ignited_by")) {
            this.entityWhoIgnitedId = tag.getUUID("ignited_by");
        }
        this.riderId = tag.hasUUID("rider") ? tag.getUUID("rider") : null;
        if (tag.contains("break_whitelist")) {
            this.breakWhitelist = CannonballWhitelist.CODEC.parse(NbtOps.INSTANCE,
                            tag.get("break_whitelist")).resultOrPartial(Supplementaries.LOGGER::error)
                    .orElse(CannonballWhitelist.EMPTY);
        }
        Quaternionf quat;
        //backwards compat
        if (tag.contains("yaw")) {
            float yaw = 180 + tag.getFloat("yaw");
            float pitch = tag.getFloat("pitch");
            quat = EntityAngles.of(pitch, yaw).toQuaternion();
        } else {
            quat = ExtraCodecs.QUATERNIONF.parse(ops, tag.get("orientation"))
                    .resultOrPartial(Supplementaries.LOGGER::error).orElse(new Quaternionf());
        }
        this.orientation.orient(quat);
        this.snapToWantedRotationInstantly();
        if (tag.contains("trajectory")) {
            this.trajectoryData = BallisticData.CODEC.parse(NbtOps.INSTANCE, tag.get("trajectory"))
                    .resultOrPartial(Supplementaries.LOGGER::error)
                    .orElse(BallisticData.LINE);
        }
    }

    @Override
    public void setChanged() {
        //boat cannons sit at 0,0,0, nothing to mark there
        if (isInWorld()) super.setChanged();
        //recomputes it
        maybeRefreshTrajectoryData();
        // push a block update when the gunpowder-loaded state flips so the renderer can swap textures
        if (this.level instanceof ServerLevel sl) {
            boolean loaded = !this.getFuel().isEmpty();
            if (loaded != this.lastSyncedLoaded) {
                this.lastSyncedLoaded = loaded;
                BlockState s = this.getBlockState();
                sl.sendBlockUpdated(this.getBlockPos(), s, s, 3);
            }
        }
    }

    private void computeTrajectoryData() {
        ItemStack proj = this.getProjectile();
        var behavior = FireBehaviorsManager.getCannonBehavior(getProjectile().getItem());
        if (behavior instanceof IBallisticBehavior b) {
            this.trajectoryData = b.calculateBallisticData(proj, level);
        } else {
            this.trajectoryData = BallisticData.LINE;
        }
        if (trajectoryData == null) {
            Supplementaries.error();
        }
        trajectoryFor = proj.getItem();
    }

    public boolean readyToFire() {
        return !isOnCooldown() && fuseTimer == 0 && hasRequiredFuelAndProjectiles();
    }

    public boolean hasRequiredFuelAndProjectiles() {
        return (hasRider() || !getProjectile().isEmpty()) && !getFuel().isEmpty() &&
                getFuel().getCount() >= powerLevel;
    }

    public boolean hasSomeFuelAndProjectiles() {
        return !getProjectile().isEmpty() && !getFuel().isEmpty();
    }

    public boolean isFiring() {
        return fuseTimer > 0;
    }

    public float getFiringAnimation(float partialTicks) {
        if (fuseTimer <= 0) return 0;
        return (fuseTimer - partialTicks) / CommonConfigs.Functional.CANNON_FUSE_TIME.get();
    }

    public boolean isOnCooldown() {
        return cooldownTimer > 0;
    }

    public float getCooldownAnimation(float partialTicks) {
        if (cooldownTimer <= 0) return 0;
        return (cooldownTimer - partialTicks) / CommonConfigs.Functional.CANNON_COOLDOWN.get();
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = this.saveWithoutMetadata(registries);
        //rider is never persisted. a world reload leaves nobody in the cannon
        if (riderId != null) tag.putUUID("rider", riderId);
        return tag;
    }

    public ItemStack getProjectile() {
        return this.getItem(1);
    }

    public void setProjectile(ItemStack stack) {
        this.setItem(1, stack);
    }

    public ItemStack getFuel() {
        return this.getItem(0);
    }

    public void setFuel(ItemStack stack) {
        this.setItem(0, stack);
    }

    public BallisticData getBallisticData() {
        return trajectoryData;
    }

    private void maybeRefreshTrajectoryData() {
        if (level == null || level.isClientSide) return;
        //trajectory is server driven
        if (trajectoryFor != getProjectile().getItem()) {
            computeTrajectoryData();
        }
    }

    public byte getPowerLevel() {
        return powerLevel;
    }

    public void setFirePower(byte powerLevel) {
        this.powerLevel = (byte) Math.clamp(powerLevel, 1, MAX_POWER_LEVEL);
    }

    public float getFirePower() {
        return (float) (Math.pow(powerLevel, CommonConfigs.Functional.CANNON_FIRE_POWER.get()));
    }


    @Override
    protected void updateBlockState(BlockState state, boolean b) {
    }

    @Override
    protected void playOpenSound(BlockState state) {
    }

    @Override
    protected void playCloseSound(BlockState state) {
    }

    @Override
    public boolean canPlaceItem(int index, ItemStack stack) {
        if (index == 0) return stack.is(Items.GUNPOWDER);
        if (this.hasRider()) return false;
        return !stack.is(ModTags.CANNON_BLACKLIST);
    }

    @Override
    public boolean canPlaceItemThroughFace(int index, ItemStack itemStack, @Nullable Direction direction) {
        return canPlaceItem(direction == Direction.DOWN ? 0 : 1, itemStack);
    }

    @Override
    public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
        return true;
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return new int[]{side == Direction.DOWN ? 0 : 1};
    }

    public void ignite(@Nullable Entity entityWhoIgnited) {
        //do nothing if its already ignited
        if (this.fuseTimer > 0) return;
        if (this.level != null && !this.level.isClientSide && !this.hasRequiredFuelAndProjectiles()) return;
        this.fuseTimer = CommonConfigs.Functional.CANNON_FUSE_TIME.get();
        this.entityWhoIgnitedId = entityWhoIgnited != null ? entityWhoIgnited.getUUID() : null;
        //particles
        if (this.level instanceof ServerLevel serverLevel) {
            NetworkHelper.sendToAllClientPlayersInDefaultRange(serverLevel,
                    BlockPos.containing(this.getGlobalPosition(1)),
                    new ClientBoundCannonAnimationPacket(referenceFrame.makeNetworkTarget(), false));

            this.setChanged();
            //update other clients
            this.syncToClients(true);
        }

    }


    protected boolean shootProjectile(ServerLevel serverLevel, Entity entityWhoFired) {
        Vec3 facing = new Vec3(this.getGlobalFacing(1));
        ItemStack projectile = this.getProjectile().copy();

        if (projectile.getItem() instanceof CannonBallItem && breakWhitelist != null) {
            //hack for cannonballs
            projectile.set(ModComponents.CANNONBALL_WHITELIST.get(), breakWhitelist);
        }

        IFireItemBehavior behavior = FireBehaviorsManager.getCannonBehavior(getProjectile().getItem());

        float firePower = getFirePower();

        return behavior.fire(projectile.copy(), serverLevel, this.getGlobalPosition(1), 0.5f,
                facing, firePower, 0, entityWhoFired);
    }

    private boolean launchRider() {
        Player rider = this.getRider();
        if (rider != null) {
            this.setRider(null);
            Vec3 velocity = this.getRiderLaunchVelocity(rider);
            launchPlayer(rider, velocity);
            if (rider instanceof ServerPlayer serverPlayer) {
                Utils.awardAdvancement(serverPlayer, Supplementaries.res("adventure/cannon"));
            }
            NetworkHelper.sendToAllClientPlayersTrackingEntityAndSelf(rider,
                    new ClientBoundLaunchCannonRiderPacket(rider.getId(), velocity));
            return true;
        }
        return false;
    }

    private Vec3 getRiderLaunchVelocity(Player rider) {
        Vec3 facing = SableCompat.subLevelsBetween(this, rider)
                .directionToEntitySpace(new Vec3(this.getGlobalFacing(1)));
        //half a tick of gravity back, players move before it gets applied
        return facing.scale(this.getFirePower() * BallisticData.PLAYER.initialSpeed())
                .subtract(0, 0.5 * BallisticData.PLAYER.gravity(), 0);
    }

    public static void launchPlayer(Player player, Vec3 velocity) {
        CannonFlight flight = ((ICannonRider) player).supplementaries$getCannonFlight();
        if (flight.isFlying()) return;
        releaseRider(player);
        flight.start(velocity, MAX_FLIGHT_TICKS);
    }

    @Nullable
    protected Entity getEntityWhoIgnited() {
        UUID uuid = this.controllingEntity;
        if (uuid == null && entityWhoIgnitedId != null) {
            uuid = entityWhoIgnitedId;
        }
        if (uuid == null) return null;
        //mobs shoot these too. with no owner the ball just hits the boat it came from
        if (level instanceof ServerLevel sl) return sl.getEntity(uuid);
        return level.getPlayerByUUID(uuid);
    }

    @Nullable
    @Override
    public UUID getCurrentUser() {
        return controllingEntity;
    }

    @Override
    public void setCurrentUser(@Nullable UUID uuid) {
        this.controllingEntity = uuid;
    }

    @VirtualOverride("neoforge")
    public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
        //Unused. PlatHelper.openCUstomMenu writes more data ontop of that. only problem is spectator...
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv) {
        //thanks mojank
        if (inv.player.isSpectator()) return null;
        return new CannonContainerMenu(id, inv, this);
    }

    @Override
    public void unpackLootTable(@Nullable Player player) {
        ResourceKey<LootTable> resourceKey = this.getLootTable();
        if (resourceKey != null) super.unpackLootTable(player);
        //fix loot table shit. it doesn't even check if stuff can go in a slot. thanks mojank
        if (resourceKey != getLootTable()) {
            //if it has just unpacked
            ItemStack currentAmmo = this.getProjectile();
            ItemStack currentFuel = this.getFuel();
            //consolidate
            if (currentAmmo.is(currentFuel.getItem())) {
                currentFuel.setCount(currentFuel.getCount() + currentAmmo.getCount());
                currentAmmo = ItemStack.EMPTY;
            }
            if (this.canPlaceItem(0, currentFuel) && canPlaceItem(1, currentFuel)) {
            } else if (this.canPlaceItem(0, currentAmmo) && canPlaceItem(1, currentFuel)) {
                //swap
                var temp = currentAmmo;
                currentAmmo = currentFuel;
                currentFuel = temp;
            } else {
                currentFuel = ItemStack.EMPTY;
                currentAmmo = ItemStack.EMPTY;
            }
            this.setFuel(currentFuel);
            this.setProjectile(currentAmmo);
        }
    }


    private void tickRider() {
        if (riderId == null || level == null) return;
        Player rider = level.getPlayerByUUID(riderId);
        if (rider == null || rider.isRemoved() || rider.isSpectator()) {
            if (!level.isClientSide) dismount();
        } else {
            ICannonRider cannonRider = (ICannonRider) rider;
            if (!cannonRider.supplementaries$getCannonFlight().isFlying()) {
                //a just launched rider is still listed here on the client until the shot syncs
                cannonRider.supplementaries$setCannonPos(this.getBlockPos());
            }
        }
    }

    public boolean hasRider() {
        return riderId != null;
    }

    @Nullable
    public Player getRider() {
        return riderId == null || level == null ? null : level.getPlayerByUUID(riderId);
    }

    public boolean isRider(Player player) {
        return player.getUUID().equals(riderId);
    }

    public boolean canMount(Player player) {
        return riderId == null && !player.isPassenger() && !this.isFiring()
                && this.getProjectile().isEmpty();
    }

    public void mount(Player player) {
        this.setRider(player.getUUID());
        ((ICannonRider) player).supplementaries$getCannonFlight().stop();
        ((ICannonRider) player).supplementaries$setCannonPos(this.getBlockPos());
        player.setDeltaMovement(Vec3.ZERO);
        player.fallDistance = 0;
        this.keepRiderSeated(player);
        level.playSound(null, this.getBlockPos(), ModSounds.CANNON_ENTER.get(), SoundSource.BLOCKS, 1, 1);
    }

    public void keepRiderSeated(Player player) {
        Vec3 seat = this.getSeatPosition(1);
        if (player.distanceToSqr(seat) > SEAT_DISTASNCE_SLACK) {
            positionRider(player, seat);
        }
    }

    private static void positionRider(Player player, Vec3 pos) {
        if (player instanceof ServerPlayer sp) {
            sp.connection.teleport(pos.x, pos.y, pos.z, sp.getYRot(), sp.getXRot());
        } else {
            player.setPos(pos);
        }
    }

    public void dismount() {
        if (riderId == null) return;
        Player rider = this.getRider();
        this.setRider(null);
        if (rider == null) return;
        releaseRider(rider);
        if (level == null || level.isClientSide) return;
        Vec3 spot = findDismountSpot(rider);
        if (spot != null) positionRider(rider, SableCompat.projectOutOfSubLevel(level, spot));
    }

    @Nullable
    private Vec3 findDismountSpot(Player rider) {
        BlockPos pos = this.getBlockPos();
        Vector3f facing = this.getGlobalFacing(1);
        Direction dir = Direction.getNearest(facing.x, 0, facing.z);
        for (int[] offset : DismountHelper.offsetsForDirection(dir)) {
            Vec3 spot = DismountHelper.findSafeDismountLocation(rider.getType(), level,
                    pos.offset(offset[0], 0, offset[1]), false);
            if (spot != null) return spot;
        }
        return DismountHelper.findSafeDismountLocation(rider.getType(), level, pos.above(), false);
    }

    private void setRider(@Nullable UUID uuid) {
        this.riderId = uuid;
        this.setChanged();
        if (this.level instanceof ServerLevel sl) {
            BlockState s = this.getBlockState();
            sl.sendBlockUpdated(this.getBlockPos(), s, s, 3);
        }
    }

    public static void releaseRider(Player player) {
        ((ICannonRider) player).supplementaries$setCannonPos(null);
        player.fallDistance = 0;
    }

    @Nullable
    public static CannonBlockTile riddenBy(Player player) {
        BlockPos pos = ((ICannonRider) player).supplementaries$getCannonPos();
        if (pos == null) return null;
        if (player.level().getBlockEntity(pos) instanceof CannonBlockTile tile
                && player.getUUID().equals(tile.riderId)) {
            return tile;
        }
        releaseRider(player);
        return null;
    }

    //players never live inside a sublevel plot. we cant teleteport them there. careful
    public Vec3 getSeatPosition(float partialTicks) {
        return SableCompat.projectOutOfSubLevel(level, this.getGlobalPosition(partialTicks).subtract(0, 0.3, 0));
    }

    private Vec3 getPointAlongBarrel(float partialTicks, double distanceFromCenter) {
        Vector3f offset = this.getWorldOrientation(partialTicks)
                .transform(new Vector3f(0, 0, (float) distanceFromCenter));
        return this.getGlobalPosition(partialTicks).add(offset.x, BARREL_HEIGHT + offset.y, offset.z);
    }

    public Vec3 getMuzzlePosition(float partialTicks) {
        return this.getPointAlongBarrel(partialTicks, BARREL_LENGTH);
    }

    public Vec3 getWickPosition(float partialTicks) {
        return this.getPointAlongBarrel(partialTicks, -BARREL_LENGTH);
    }

    public boolean isOnMuzzle(Vec3 point) {
        double muzzleHitboxRadius = 0.35;
        return point.distanceToSqr(this.getMuzzlePosition(1)) <
                muzzleHitboxRadius * muzzleHitboxRadius;
    }

    @Override
    public void setRemoved() {
        this.dismount();
        super.setRemoved();
    }

    //new stuff

    public void snapToWantedRotationInstantly() {
        this.orientation.tick();
        this.orientation.tick();
    }

    public void setLocalOrientation(Quaternionf localRot) {
        Quaternionf cannonRot = removeStructureTransform(this.getBlockState(), localRot);
        //clamp
        this.orientation.orient(this.restraint.clamp(cannonRot));
    }

    public void setWorldOrientation(Quaternionf worldRot) {
        Quaternionf referenceRot = referenceFrame.getRotation(1);
        Quaternionf inverseReferenceRot = referenceRot.invert(new Quaternionf());
        Quaternionf localRot = inverseReferenceRot.mul(worldRot, new Quaternionf());
        setLocalOrientation(localRot);
    }

    public Quaternionf getLocalOrientation(float partialTicks) {
        return addStructureTransform(this.getBlockState(), orientation.getRotation(partialTicks));
    }

    public Quaternionf getWorldOrientation(float partialTicks) {
        Quaternionf localRot = getLocalOrientation(partialTicks);
        Quaternionf referenceRot = referenceFrame.getRotation(partialTicks);
        //frame rot goes on the outside, like the pose stack does when rendering
        return referenceRot.mul(localRot);
    }

    private Quaternionf getWantedLocalRotation() {
        return addStructureTransform(this.getBlockState(), orientation.getWantedRotation());
    }

    public void setTrustedInternalAttributes(Quaternionf localRotation, byte firePower,
                                             boolean fire, Entity controllingEntity,
                                             @Nullable BallisticData ballisticData) {
        if (ballisticData != null) {
            this.trajectoryData = ballisticData;
        }
        this.setLocalOrientation(localRotation);
        this.setFirePower(firePower);
        if (fire) this.ignite(controllingEntity);
    }

    private static Quaternionf getStructureAdditionalRotation(BlockState state) {
        return Axis.YP.rotationDegrees(-state.getValue(CannonBlock.ROTATE_TILE).ordinal() * 90);
    }

    private static Quaternionf addStructureTransform(BlockState state, Quaternionf rot) {
        Quaternionf q;
        if (state.getValue(CannonBlock.MIRROR_TILE)) {
            q = mirrorX(rot);
        } else {
            q = new Quaternionf(rot);
        }
        return q.premul(getStructureAdditionalRotation(state));
    }

    private static Quaternionf removeStructureTransform(BlockState state, Quaternionf rot) {
        Quaternionf q = rot.premul(getStructureAdditionalRotation(state).invert(), new Quaternionf());
        if (state.getValue(CannonBlock.MIRROR_TILE)) {
            return mirrorX(q);
        } else {
            return q;
        }
    }

    private static Quaternionf mirrorX(Quaternionf q) {
        return new Quaternionf(q.x, -q.y, -q.z, q.w);
    }

    public Vector3f getGlobalFacing(float partialTicks) {
        Quaternionf rot = getWorldOrientation(partialTicks);
        Vector3f forward = new Vector3f(0, 0, 1);
        rot.transform(forward);
        return forward;
    }

    private Vector3f getLocalFacing(float partialTicks) {
        Quaternionf rot = getLocalOrientation(partialTicks);
        Vector3f forward = new Vector3f(0, 0, 1);
        rot.transform(forward);
        return forward;
    }

    public Vec3 getGlobalPosition(float partialTicks) {
        return referenceFrame.position(partialTicks);
    }

    public Vec3 getGlobalVelocity() {
        return referenceFrame.velocity();
    }

    public YawPitchRestraint getOrientationRestraints() {
        BlockState state = this.getBlockState();
        Direction dir = state.getValue(CannonBlock.FACING).getOpposite();
        return restraint.rotated(dir);
    }

    public void syncToServer(boolean ignite, boolean removeOwner, Player playerWhoChangedIt) {
        referenceFrame.syncToServer(this, this.getWantedLocalRotation(), this.getPowerLevel(),
                ignite, removeOwner, playerWhoChangedIt);
    }

    public void syncToClients(boolean ignite) {
        referenceFrame.syncToClients(this, this.getWantedLocalRotation(), this.getPowerLevel(), ignite,
                Optional.of(this.trajectoryData));
    }

    public void sendOpenGuiRequest() {
        NetworkHelper.sendToServer(new ServerBoundRequestOpenCannonGuiMessage(referenceFrame.makeNetworkTarget()));
    }

    public boolean shouldRotatePlayerFaceWhenManeuvering() {
        return referenceFrame.shouldRotatePlayerFaceWhenManeuvering();
    }

    public boolean impedePlayerMovementWhenManeuvering() {
        return referenceFrame.impedePlayerMovementWhenManeuvering();
    }

    public boolean canManeuverFromGUI(Player player) {
        return referenceFrame.canManeuverFromGUI(player);
    }

    public boolean isInWorld() {
        return referenceFrame instanceof WorldReferenceFrame;
    }

    //needed to persist aim into create contraptions
    public static CompoundTag saveAimInNBT(CompoundTag base, BlockState state, Quaternionf localRot, byte firePower) {
        Quaternionf rig = removeStructureTransform(state, localRot);
        base.put("orientation", ExtraCodecs.QUATERNIONF.encodeStart(NbtOps.INSTANCE, rig).getOrThrow());
        base.putByte("fire_power", firePower);
        return base;
    }


    public void setRotationToMatchTrajectory(BallisticTrajectory3D trajectory3D, float partialTick) {
        BallisticTrajectory trajectory = trajectory3D.trajectory();
        float followSpeed = 1;
        Quaternionf rot = this.getWorldOrientation(partialTick);
        EntityAngles eulerAngles = EntityAngles.fromQuaternion(rot);

        //we used some flipped coordinates in trajectory calculation. we got to adjust them here.
        float newPitch = Mth.rotLerp(followSpeed, eulerAngles.pitch(),
                trajectory.pitch() * Mth.RAD_TO_DEG);
        // targetYawDeg = Mth.rotLerp(followSpeed, this.getYaw(0), targetYawDeg);
        float newYaw = trajectory3D.yaw() * Mth.RAD_TO_DEG;
        this.setWorldOrientation(EntityAngles.of(newPitch, newYaw).toQuaternion());
    }

}
