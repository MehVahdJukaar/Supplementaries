package net.mehvahdjukaar.supplementaries.common.block.blocks;

import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.mehvahdjukaar.supplementaries.common.network.ClientBoundParticlePacket;
import net.mehvahdjukaar.supplementaries.reg.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.*;

import java.util.TreeMap;

import net.minecraft.world.entity.InsideBlockEffectApplier;

public class FeatherBlock extends Block {

    protected static final VoxelShape COLLISION_SHAPE = Block.box(0, 0, 0, 16, 11, 16);

    private static final TreeMap<Float, VoxelShape> COLLISIONS;

    private static final double WALK_KICK_RISE = 0.015;

    static {
        COLLISIONS = new TreeMap<>();
        float y = (float) COLLISION_SHAPE.max(Direction.Axis.Y);

        float i = 0.0015f;
        //adds an extra lower one for lower key access
        COLLISIONS.put(y - i, Shapes.box(0, 0, 0, 1, y, 1));

        while (y < 1) {
            COLLISIONS.put(y, Shapes.box(0, 0, 0, 1, y, 1));
            i *= 1.131f;
            y += i;
        }
        COLLISIONS.put(1f, Shapes.block());
        COLLISIONS.put(0f, Shapes.block());
    }

    private final VoxelShape COLLISION_CHECK_SHAPE = Block.box(0, 0, 0, 16, 16.1, 16);

    public FeatherBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void fallOn(Level world, BlockState state, BlockPos pos, Entity entity, double height) {
        if (!world.isClientSide()) {
            if (height > 2) {
                world.playSound(null, pos, SoundEvents.WOOL_FALL, SoundSource.BLOCKS, 1F, 0.9F);
            }
            double amount = Math.min(6, height * 0.8);
            NetworkHelper.sendToAllClientPlayersInDefaultRange((ServerLevel) world, pos,
                    new ClientBoundParticlePacket(entity.position(), ClientBoundParticlePacket.Kind.FEATHER,
                            new Vec3(0, height, 0), (int) amount));
        }
    }

    @Override
    public void updateEntityMovementAfterFallOn(BlockGetter reader, Entity entity) {
        entity.setDeltaMovement(entity.getDeltaMovement().multiply(1.0D, 0.4D, 1.0D));
    }

    private boolean isColliding(Entity e, BlockPos pos) {
        if (e == null) return false;
        VoxelShape voxelshape = COLLISION_CHECK_SHAPE.move(pos.getX(), pos.getY(), pos.getZ());
        return Shapes.joinIsNotEmpty(voxelshape, Shapes.create(e.getBoundingBox()), BooleanOp.AND);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos blockPos, Entity entity, InsideBlockEffectApplier effectApplier, boolean isPrecise) {
        //client side only, no point networking a kicked up feather
        if (level.isClientSide()) {
            if (!(entity instanceof LivingEntity) || entity.getBlockStateOn().is(this)) {

                RandomSource random = level.getRandom();
                boolean isMoving = entity.xOld != entity.getX() || entity.zOld != entity.getZ();
                if (isMoving && random.nextInt(10) == 0) {
                    Vec3 p = entity.position();
                    level.addParticle(ModParticles.FEATHER_PARTICLE.get(),
                            p.x + random.nextGaussian() * 0.35,
                            p.y,
                            p.z + random.nextGaussian() * 0.35,
                            random.nextGaussian() * 0.007,
                            WALK_KICK_RISE,
                            random.nextGaussian() * 0.007);
                }
            }
        }
    }


    @Override
    public VoxelShape getCollisionShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext) {
        if (collisionContext instanceof EntityCollisionContext entityCollisionContext) {
            Entity e = entityCollisionContext.getEntity();
            if (e instanceof LivingEntity entity) {

                float dy = (float) (entity.getY() - blockPos.getY());

                if (dy > 0) {
                    Float key = COLLISIONS.lowerKey(dy);
                    if (key != null) {
                        return COLLISIONS.getOrDefault(key, COLLISION_SHAPE);
                    }
                }
            }
        }
        return Shapes.block();
    }

    @Override
    protected void spawnDestroyParticles(Level level, Player player, BlockPos pos, BlockState state) {
        SoundType soundtype = state.getSoundType();
        level.playSound(null, pos, soundtype.getBreakSound(), SoundSource.BLOCKS, (soundtype.getVolume() + 1.0F) / 2.0F, soundtype.getPitch() * 0.8F);

        if (level.isClientSide()) {
            RandomSource r = level.getRandom();
            for (int i = 0; i < 10; i++) {
                level.addParticle(ModParticles.FEATHER_PARTICLE.get(), pos.getX() + r.nextFloat(),
                        pos.getY() + r.nextFloat(), pos.getZ() + r.nextFloat(),
                        (0.5 - r.nextFloat()) * 0.02, (0.5 - r.nextFloat()) * 0.02, (0.5 - r.nextFloat()) * 0.02);
            }
        }
    }


}
