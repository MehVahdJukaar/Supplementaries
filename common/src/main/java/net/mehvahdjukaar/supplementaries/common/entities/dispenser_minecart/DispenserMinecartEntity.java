package net.mehvahdjukaar.supplementaries.common.entities.dispenser_minecart;

import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.misc.IMovingBlockSource;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.mixins.IDispenserAccessor;
import net.mehvahdjukaar.supplementaries.reg.ModEntities;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.vehicle.minecart.Minecart;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

//this is a mess and should extend AbstractMinecartContainer
public class DispenserMinecartEntity extends Minecart implements Container, MenuProvider {

    private static final BlockState BLOCK_STATE = Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.UP);

    private final MovingDispenserBlockEntity dispenser;

    private boolean onActivator = false;
    private boolean powered = false;

    public DispenserMinecartEntity(Level level, double x, double y, double z) {
        this(ModEntities.DISPENSER_MINECART.get(), level);
        this.setPos(x, y, z);
        this.xo = x;
        this.yo = y;
        this.zo = z;
    }

    public DispenserMinecartEntity(EntityType<DispenserMinecartEntity> entityType, Level level) {
        super(entityType, level);
        this.dispenser = new MovingDispenserBlockEntity(BlockEntityType.DISPENSER, BlockPos.ZERO, BLOCK_STATE, this);
    }

    private static void adjustMovementRelativeToRail(Projectile projectile, RailShape railShape) {
        var movement = projectile.getDeltaMovement();
        switch (railShape) {
            case ASCENDING_EAST -> {
                movement = movement.zRot(-Mth.HALF_PI / 2);
            }
            case ASCENDING_WEST -> {
                movement = movement.zRot(Mth.HALF_PI / 2);
            }
            case ASCENDING_SOUTH -> {
                movement = movement.xRot(Mth.HALF_PI / 2);
            }
            case ASCENDING_NORTH -> {
                movement = movement.xRot(-Mth.HALF_PI / 2);
            }
        }
        projectile.setDeltaMovement(movement);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        this.dispenser.saveCustomOnly(output.child("Dispenser"));
        output.putBoolean("Powered", this.powered);
        output.putBoolean("OnActivator", this.onActivator);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        //this.dispenser.loadWithComponents(pCompound.getCompound("Dispenser"), level().registryAccess());
        input.child("Dispenser").ifPresent(this.dispenser::loadWithComponents);
        this.powered = input.getBooleanOr("Powered", false);
        this.onActivator = input.getBooleanOr("OnActivator", false);
    }

    @Override
    public ItemStack getPickResult() {
        return ModRegistry.DISPENSER_MINECART_ITEM.get().getDefaultInstance();
    }

    @Override
    protected Item getDropItem() {
        return ModRegistry.DISPENSER_MINECART_ITEM.get();
    }

    @Override
    public Type getMinecartType() {
        return Type.CHEST;
    }

    @Override
    public BlockState getDefaultDisplayBlockState() {
        return BLOCK_STATE;
    }

    //-------container stuff-------

    @Override
    public InteractionResult interact(Player pPlayer, InteractionHand pHand) {
        InteractionResult ret = InteractionResult.PASS;
        if (ret.consumesAction()) return ret;
        pPlayer.openMenu(this);
        if (!pPlayer.level().isClientSide()) {
            this.gameEvent(GameEvent.CONTAINER_OPEN, pPlayer);
            PiglinAi.angerNearbyPiglins(pPlayer, true);
            return InteractionResult.CONSUME;
        } else {
            return InteractionResult.SUCCESS;
        }
    }

    /**
     * Returns the number of slots in the inventory.
     */
    @Override
    public int getContainerSize() {
        return this.dispenser.getContainerSize();
    }

    @Override
    public boolean isEmpty() {
        return this.dispenser.isEmpty();
    }

    @Override
    public ItemStack getItem(int pIndex) {
        return this.dispenser.getItem(pIndex);
    }

    @Override
    public ItemStack removeItem(int pIndex, int pCount) {
        return this.dispenser.removeItem(pIndex, pCount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int pIndex) {
        return this.dispenser.removeItemNoUpdate(pIndex);
    }

    @Override
    public void setItem(int pIndex, ItemStack pStack) {
        this.dispenser.setItem(pIndex, pStack);
    }

    @Override
    public void setChanged() {
    }

    @Override
    public boolean stillValid(Player pPlayer) {
        if (this.isRemoved()) {
            return false;
        } else {
            return pPlayer.distanceToSqr(this) <= 64.0D;
        }
    }

    @Override
    public void clearContent() {
        this.dispenser.clearContent();
    }


    //------end-container-stuff------

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int pContainerId, Inventory pInventory, Player pPlayer) {
        return this.dispenser.createMenu(pContainerId, pInventory, pPlayer);
    }

    //------abstract-container-minecart-stuff-----
    @Override
    public void remove(Entity.RemovalReason reason) {
        if (!this.level().isClientSide() && reason.shouldDestroy()) {
            Containers.dropContents(this.level(), this, this);
        }

        super.remove(reason);
    }


    //-------end------

    @Override
    protected void applyNaturalSlowdown() {
        float f = 0.98F;
        int i = 15 - AbstractContainerMenu.getRedstoneSignalFromContainer(this);
        f += i * 0.001F;

        if (this.isInWater()) {
            f *= 0.95F;
        }
        this.setDeltaMovement(this.getDeltaMovement().multiply(f, 0.0, f));
    }

    @Override
    public SlotAccess getSlot(final int pSlot) {
        return pSlot >= 0 && pSlot < this.getContainerSize() ? new SlotAccess() {
            public ItemStack get() {
                return dispenser.getItem(pSlot);
            }

            public boolean set(ItemStack carried) {
                dispenser.setItem(pSlot, carried);
                return true;
            }
        } : super.getSlot(pSlot);
    }

    /**
     * Called every tick the minecart is on an activator rail.
     */
    @Override
    public void activateMinecart(int pX, int pY, int pZ, boolean pReceivingPower) {
        this.onActivator = true;
        if (!this.powered && pReceivingPower) {
            if (this.level() instanceof ServerLevel serverLevel) {
                this.dispenseFrom(serverLevel, this.blockPosition());
            }
        }
        this.powered = pReceivingPower;
    }

    /**
     * Called to update the entity's position/logic.
     */
    @Override
    public void tick() {
        super.tick();
        this.dispenser.setLevel(this.level());
        if (!this.level().isClientSide() && this.isAlive() && this.powered) {
            if (!this.onActivator) this.powered = false;
            this.onActivator = false;
        }
    }

    @Override
    public void teleportTo(double pX, double pY, double pZ) {
        super.teleportTo(pX, pY, pZ);
        level().broadcastEntityEvent(this, (byte) 46);
    }

    protected void dispenseFrom(ServerLevel level, BlockPos pPos) {

        ((ILevelEventRedirect) level).supp$setRedirected(true, this.position());

        int i = this.dispenser.getRandomSlot(level.getRandom());

        if (i < 0) {
            //replace with client side animation
            level.levelEvent(LevelEvent.SOUND_DISPENSER_FAIL, pPos, 0);
            level.gameEvent(this, GameEvent.BLOCK_ACTIVATE, pPos);
        } else {
            ItemStack itemstack = this.dispenser.getItem(i);
            try {
                DispenseItemBehavior dispenseitembehavior =
                        ((IDispenserAccessor) Blocks.DISPENSER)
                                .invokeGetDispenseMethod(level, itemstack);
                if (dispenseitembehavior != DispenseItemBehavior.NOOP) {
                    BlockSource blockSource = IMovingBlockSource.create(level, this, dispenser);
                    // sub optimal. Just works for projectiles. we cant use fake level as block source uses ServerLevel...
                    ItemStack dispensed;
                    if (CommonConfigs.Redstone.DISPENSER_MINECART_ANGLE.get() && itemstack.getItem() instanceof ProjectileItem pb) {
                        dispensed = executeAbstractProjectileBehavior(pb, blockSource, itemstack);
                    } else {
                        dispensed = dispenseitembehavior.dispense(blockSource, itemstack);
                    }

                    this.dispenser.setItem(i, dispensed);
                }
            } catch (Exception e) {
                Supplementaries.LOGGER.warn("Failed to execute Dispenser Minecart behavior for item {}", itemstack.getItem());
            }
        }
        ((ILevelEventRedirect) level).supp$setRedirected(false, Vec3.ZERO);

    }

    private ItemStack executeAbstractProjectileBehavior(ProjectileItem ap, BlockSource source, ItemStack stack) {
        Level level = source.level();

        var config = ap.createDispenseConfig();
        Position position = config.positionFunction().getDispensePosition(source, Direction.UP);

        Projectile projectile = ap.asProjectile(level, position, stack, Direction.UP);

        Direction direction = source.state().getValue(DispenserBlock.FACING);
        projectile.shoot(direction.getStepX(), ((float) direction.getStepY() + 0.1F), direction.getStepZ(),
                config.power(), config.uncertainty());

        //shit code incoming. server doenst sync xRot. TODO: change in 1.21
        BlockState rail = level.getBlockState(this.blockPosition());
        if (rail.getBlock() instanceof BaseRailBlock br) {
            RailShape railShape = rail.getValue(br.getShapeProperty());
            boolean ascending = railShape.isAscending();
            if (ascending) {
                adjustMovementRelativeToRail(projectile, railShape);
            }
        }
        Vec3 mySpeed = this.getDeltaMovement().scale(0.25f); // too much otherwise
        projectile.setDeltaMovement(projectile.getDeltaMovement().add(mySpeed.x, this.onGround() ? 0.0 : mySpeed.y, mySpeed.z));


        level.addFreshEntity(projectile);
        stack.shrink(1);

        source.level().levelEvent(config.overrideDispenseEvent().orElse(1002), source.pos(), 0);
        //animation
        source.level().levelEvent(2000, source.pos(), direction.get3DDataValue());
        return stack;
    }

}